package com.wordlight.android.data.model

data class KeyboardSettings(
    val keyboardHeightMm: Float = 50f,
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val theme: KeyboardTheme = KeyboardTheme.SYSTEM
)

enum class KeyboardTheme {
    LIGHT,
    DARK,
    SYSTEM
}

enum class InputMode {
    HIRAGANA,      // ひらがな入力
    KATAKANA,      // カタカナ入力
    ROMAJI,        // ローマ字入力
    ALPHABET,      // 英字入力
    NUMBER         // 数字入力
}

data class KeyboardState(
    val inputMode: InputMode = InputMode.HIRAGANA,
    val isShiftEnabled: Boolean = false,
    val isCapsLock: Boolean = false,
    val showBrowser: Boolean = false,
    val showNotepad: Boolean = false,
    val currentText: String = ""
)
