package com.wordlight.android.keyboard

import android.content.Context
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.wordlight.android.data.model.InputMode
import com.wordlight.android.data.model.KeyboardSettings
import com.wordlight.android.data.model.KeyboardTheme
import com.wordlight.android.data.repository.NoteRepository
import com.wordlight.android.data.repository.SettingsRepository
import com.wordlight.android.keyboard.ui.KeyboardView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class WordLightInputMethodService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var noteRepository: NoteRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _settings = MutableStateFlow(KeyboardSettings())
    val settings = _settings.asStateFlow()

    private val _inputMode = MutableStateFlow(InputMode.HIRAGANA)
    val inputMode = _inputMode.asStateFlow()

    private val _isShiftEnabled = MutableStateFlow(false)
    val isShiftEnabled = _isShiftEnabled.asStateFlow()

    private val _showBrowser = MutableStateFlow(false)
    val showBrowser = _showBrowser.asStateFlow()

    private val _showNotepad = MutableStateFlow(false)
    val showNotepad = _showNotepad.asStateFlow()

    private val _composingText = MutableStateFlow("")
    val composingText = _composingText.asStateFlow()

    // Lifecycle components
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val viewModelStoreOwner = object : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = viewModelStoreOwner.viewModelStore

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED

        // Load settings
        serviceScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                _settings.value = settings
            }
        }
    }

    override fun onCreateInputView(): View {
        lifecycleRegistry.currentState = Lifecycle.State.STARTED

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@WordLightInputMethodService)
            setViewTreeViewModelStoreOwner(this@WordLightInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@WordLightInputMethodService)

            setContent {
                KeyboardView(
                    settings = settings,
                    inputMode = inputMode,
                    isShiftEnabled = isShiftEnabled,
                    showBrowser = showBrowser,
                    showNotepad = showNotepad,
                    composingText = composingText,
                    onKeyPressed = ::handleKeyPress,
                    onModeChange = ::handleModeChange,
                    onShiftToggle = ::toggleShift,
                    onBrowserToggle = ::toggleBrowser,
                    onNotepadToggle = ::toggleNotepad,
                    onSearchWeb = ::searchWeb,
                    onPasteFromNotepad = ::pasteFromNotepad
                )
            }
        }

        return composeView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED

        // Reset composing text
        _composingText.value = ""
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
    }

    override fun onDestroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun handleKeyPress(key: String) {
        vibrate()

        when (key) {
            "DELETE" -> handleDelete()
            "ENTER" -> handleEnter()
            "SPACE" -> handleSpace()
            else -> handleCharacterInput(key)
        }
    }

    private fun handleCharacterInput(char: String) {
        val ic = currentInputConnection ?: return

        when (_inputMode.value) {
            InputMode.HIRAGANA, InputMode.KATAKANA -> {
                // Add to composing text for Japanese input
                val newComposing = _composingText.value + char.lowercase()
                _composingText.value = newComposing

                // Convert romaji to hiragana
                val result = com.wordlight.android.utils.JapaneseConverter.romajiToHiragana(newComposing)

                val displayText = if (_inputMode.value == InputMode.KATAKANA) {
                    com.wordlight.android.utils.JapaneseConverter.hiraganaToKatakana(result.converted)
                } else {
                    result.converted
                }

                if (result.isComplete) {
                    // Commit the converted text
                    ic.commitText(displayText, 1)
                    _composingText.value = ""
                } else {
                    // Show composing text
                    ic.setComposingText(displayText + result.remaining, 1)
                    _composingText.value = result.remaining
                }
            }
            InputMode.ALPHABET -> {
                val text = if (_isShiftEnabled.value) char.uppercase() else char.lowercase()
                ic.commitText(text, 1)
                if (_isShiftEnabled.value && !isCapsLock()) {
                    _isShiftEnabled.value = false
                }
            }
            InputMode.NUMBER -> {
                ic.commitText(char, 1)
            }
            InputMode.ROMAJI -> {
                val text = if (_isShiftEnabled.value) char.uppercase() else char.lowercase()
                ic.commitText(text, 1)
                if (_isShiftEnabled.value && !isCapsLock()) {
                    _isShiftEnabled.value = false
                }
            }
        }
    }

    private fun handleDelete() {
        val ic = currentInputConnection ?: return

        if (_composingText.value.isNotEmpty()) {
            // Delete from composing text
            _composingText.value = _composingText.value.dropLast(1)
            if (_composingText.value.isEmpty()) {
                ic.setComposingText("", 0)
            } else {
                val result = com.wordlight.android.utils.JapaneseConverter.romajiToHiragana(_composingText.value)
                val displayText = if (_inputMode.value == InputMode.KATAKANA) {
                    com.wordlight.android.utils.JapaneseConverter.hiraganaToKatakana(result.converted)
                } else {
                    result.converted
                }
                ic.setComposingText(displayText + result.remaining, 1)
            }
        } else {
            // Delete committed text
            ic.deleteSurroundingText(1, 0)
        }
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return

        // Commit any composing text first
        commitComposingText()

        // Send enter key
        ic.commitText("\n", 1)
    }

    private fun handleSpace() {
        val ic = currentInputConnection ?: return

        // Commit any composing text first
        commitComposingText()

        // Add space
        ic.commitText(" ", 1)
    }

    private fun commitComposingText() {
        val ic = currentInputConnection ?: return

        if (_composingText.value.isNotEmpty()) {
            val result = com.wordlight.android.utils.JapaneseConverter.romajiToHiragana(_composingText.value)
            val displayText = if (_inputMode.value == InputMode.KATAKANA) {
                com.wordlight.android.utils.JapaneseConverter.hiraganaToKatakana(result.converted)
            } else {
                result.converted
            }
            ic.commitText(displayText + result.remaining, 1)
            _composingText.value = ""
        }
    }

    private fun handleModeChange(mode: InputMode) {
        // Commit any composing text before changing mode
        commitComposingText()
        _inputMode.value = mode
    }

    private fun toggleShift() {
        _isShiftEnabled.value = !_isShiftEnabled.value
    }

    private fun isCapsLock(): Boolean {
        // Double-tap shift for caps lock could be implemented here
        return false
    }

    private fun toggleBrowser() {
        _showBrowser.value = !_showBrowser.value
        if (_showBrowser.value) {
            _showNotepad.value = false
        }
    }

    private fun toggleNotepad() {
        _showNotepad.value = !_showNotepad.value
        if (_showNotepad.value) {
            _showBrowser.value = false
        }
    }

    private fun searchWeb(query: String) {
        // Insert search result or URL into input
        val ic = currentInputConnection ?: return
        ic.commitText(query, 1)
    }

    private fun pasteFromNotepad(text: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(text, 1)
    }

    private fun vibrate() {
        serviceScope.launch {
            val settings = _settings.value
            if (!settings.vibrationEnabled) return@launch

            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(20)
            }
        }
    }
}
