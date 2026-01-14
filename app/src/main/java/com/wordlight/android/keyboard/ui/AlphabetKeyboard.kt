package com.wordlight.android.keyboard.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wordlight.android.data.model.InputMode

@Composable
fun AlphabetKeyboard(
    onKeyPressed: (String) -> Unit,
    onModeChange: (InputMode) -> Unit,
    onShiftToggle: () -> Unit,
    isShiftEnabled: Boolean,
    isDarkTheme: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp)
    ) {
        // Row 1: Q W E R T Y U I O P
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P").forEach { key ->
                val displayKey = if (isShiftEnabled) key else key.lowercase()
                KeyButton(
                    text = displayKey,
                    onClick = { onKeyPressed(key) },
                    isDarkTheme = isDarkTheme,
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        // Row 2: A S D F G H J K L
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            listOf("A", "S", "D", "F", "G", "H", "J", "K", "L").forEach { key ->
                val displayKey = if (isShiftEnabled) key else key.lowercase()
                KeyButton(
                    text = displayKey,
                    onClick = { onKeyPressed(key) },
                    isDarkTheme = isDarkTheme,
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        // Row 3: Shift + Z X C V B N M + Delete
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            ShiftKey(
                onClick = onShiftToggle,
                isEnabled = isShiftEnabled,
                isDarkTheme = isDarkTheme,
                modifier = Modifier.height(48.dp)
            )

            listOf("Z", "X", "C", "V", "B", "N", "M").forEach { key ->
                val displayKey = if (isShiftEnabled) key else key.lowercase()
                KeyButton(
                    text = displayKey,
                    onClick = { onKeyPressed(key) },
                    isDarkTheme = isDarkTheme,
                    modifier = Modifier.height(48.dp)
                )
            }

            DeleteKey(
                onClick = { onKeyPressed("DELETE") },
                isDarkTheme = isDarkTheme,
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp)
            )
        }

        // Row 4: Mode switches + Space + Enter
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            KeyButton(
                text = "123",
                onClick = { onModeChange(InputMode.NUMBER) },
                isSpecial = true,
                isDarkTheme = isDarkTheme,
                fontSize = 14.sp,
                modifier = Modifier.height(48.dp),
                weight = 1.2f
            )

            KeyButton(
                text = "あ",
                onClick = { onModeChange(InputMode.HIRAGANA) },
                isSpecial = true,
                isDarkTheme = isDarkTheme,
                fontSize = 14.sp,
                modifier = Modifier.height(48.dp),
                weight = 1.2f
            )

            KeyButton(
                text = ",",
                onClick = { onKeyPressed(",") },
                isDarkTheme = isDarkTheme,
                modifier = Modifier.height(48.dp)
            )

            SpaceKey(
                onClick = { onKeyPressed("SPACE") },
                isDarkTheme = isDarkTheme,
                modifier = Modifier.height(48.dp)
            )

            KeyButton(
                text = ".",
                onClick = { onKeyPressed(".") },
                isDarkTheme = isDarkTheme,
                modifier = Modifier.height(48.dp)
            )

            EnterKey(
                onClick = { onKeyPressed("ENTER") },
                isDarkTheme = isDarkTheme,
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp)
            )
        }
    }
}

@Composable
fun RomajiKeyboard(
    onKeyPressed: (String) -> Unit,
    onModeChange: (InputMode) -> Unit,
    onShiftToggle: () -> Unit,
    isShiftEnabled: Boolean,
    isDarkTheme: Boolean
) {
    // Romaji keyboard is the same as Alphabet keyboard
    AlphabetKeyboard(
        onKeyPressed = onKeyPressed,
        onModeChange = onModeChange,
        onShiftToggle = onShiftToggle,
        isShiftEnabled = isShiftEnabled,
        isDarkTheme = isDarkTheme
    )
}
