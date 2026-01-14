package com.wordlight.android.keyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.wordlight.android.data.model.InputMode
import com.wordlight.android.data.model.KeyboardSettings
import com.wordlight.android.data.model.KeyboardTheme
import com.wordlight.android.ui.theme.WordLightTheme
import kotlinx.coroutines.flow.StateFlow

@Composable
fun KeyboardView(
    settings: StateFlow<KeyboardSettings>,
    inputMode: StateFlow<InputMode>,
    isShiftEnabled: StateFlow<Boolean>,
    showBrowser: StateFlow<Boolean>,
    showNotepad: StateFlow<Boolean>,
    composingText: StateFlow<String>,
    onKeyPressed: (String) -> Unit,
    onModeChange: (InputMode) -> Unit,
    onShiftToggle: () -> Unit,
    onBrowserToggle: () -> Unit,
    onNotepadToggle: () -> Unit,
    onSearchWeb: (String) -> Unit,
    onPasteFromNotepad: (String) -> Unit
) {
    val settingsState by settings.collectAsState()
    val inputModeState by inputMode.collectAsState()
    val isShiftState by isShiftEnabled.collectAsState()
    val showBrowserState by showBrowser.collectAsState()
    val showNotepadState by showNotepad.collectAsState()
    val composingTextState by composingText.collectAsState()

    val isDarkTheme = when (settingsState.theme) {
        KeyboardTheme.LIGHT -> false
        KeyboardTheme.DARK -> true
        KeyboardTheme.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
    }

    // Calculate keyboard height from mm to dp
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenHeightDp = configuration.screenHeightDp.dp
    val keyboardHeightDp = with(density) {
        // Approximate conversion: 1mm ≈ 3.78dp at mdpi
        // Adjust based on settings
        (settingsState.keyboardHeightMm * 4.5f).dp
    }

    WordLightTheme(darkTheme = isDarkTheme) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDarkTheme) Color(0xFF263238) else Color(0xFFECEFF1))
        ) {
            // Toolbar
            KeyboardToolbar(
                showBrowser = showBrowserState,
                showNotepad = showNotepadState,
                onBrowserToggle = onBrowserToggle,
                onNotepadToggle = onNotepadToggle,
                isDarkTheme = isDarkTheme
            )

            // Browser Panel
            if (showBrowserState) {
                BrowserPanel(
                    onSearchWeb = onSearchWeb,
                    onClose = onBrowserToggle,
                    isDarkTheme = isDarkTheme
                )
            }

            // Notepad Panel
            if (showNotepadState) {
                NotepadPanel(
                    onPaste = onPasteFromNotepad,
                    onClose = onNotepadToggle,
                    isDarkTheme = isDarkTheme
                )
            }

            // Composing text display
            if (composingTextState.isNotEmpty()) {
                ComposingTextBar(
                    text = composingTextState,
                    isDarkTheme = isDarkTheme
                )
            }

            // Keyboard layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(keyboardHeightDp)
            ) {
                when (inputModeState) {
                    InputMode.HIRAGANA -> HiraganaKeyboard(
                        onKeyPressed = onKeyPressed,
                        onModeChange = onModeChange,
                        isDarkTheme = isDarkTheme
                    )
                    InputMode.KATAKANA -> KatakanaKeyboard(
                        onKeyPressed = onKeyPressed,
                        onModeChange = onModeChange,
                        isDarkTheme = isDarkTheme
                    )
                    InputMode.ALPHABET -> AlphabetKeyboard(
                        onKeyPressed = onKeyPressed,
                        onModeChange = onModeChange,
                        onShiftToggle = onShiftToggle,
                        isShiftEnabled = isShiftState,
                        isDarkTheme = isDarkTheme
                    )
                    InputMode.NUMBER -> NumberKeyboard(
                        onKeyPressed = onKeyPressed,
                        onModeChange = onModeChange,
                        isDarkTheme = isDarkTheme
                    )
                    InputMode.ROMAJI -> RomajiKeyboard(
                        onKeyPressed = onKeyPressed,
                        onModeChange = onModeChange,
                        onShiftToggle = onShiftToggle,
                        isShiftEnabled = isShiftState,
                        isDarkTheme = isDarkTheme
                    )
                }
            }
        }
    }
}
