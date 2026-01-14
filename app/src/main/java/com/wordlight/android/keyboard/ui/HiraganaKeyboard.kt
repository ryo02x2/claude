package com.wordlight.android.keyboard.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wordlight.android.data.model.InputMode

/**
 * Japanese Hiragana keyboard with QWERTY-style romaji input
 * Users type romaji and it converts to hiragana automatically
 */
@Composable
fun HiraganaKeyboard(
    onKeyPressed: (String) -> Unit,
    onModeChange: (InputMode) -> Unit,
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
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").forEach { key ->
                KeyButton(
                    text = key,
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
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").forEach { key ->
                KeyButton(
                    text = key,
                    onClick = { onKeyPressed(key) },
                    isDarkTheme = isDarkTheme,
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        // Row 3: Z X C V B N M + Delete
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Mode switch to katakana
            KeyButton(
                text = "カナ",
                onClick = { onModeChange(InputMode.KATAKANA) },
                isSpecial = true,
                isDarkTheme = isDarkTheme,
                fontSize = 12.sp,
                modifier = Modifier.height(48.dp),
                weight = 1.5f
            )

            listOf("z", "x", "c", "v", "b", "n", "m").forEach { key ->
                KeyButton(
                    text = key,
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
            // Switch to numbers
            KeyButton(
                text = "123",
                onClick = { onModeChange(InputMode.NUMBER) },
                isSpecial = true,
                isDarkTheme = isDarkTheme,
                fontSize = 14.sp,
                modifier = Modifier.height(48.dp),
                weight = 1.2f
            )

            // Switch to alphabet
            KeyButton(
                text = "ABC",
                onClick = { onModeChange(InputMode.ALPHABET) },
                isSpecial = true,
                isDarkTheme = isDarkTheme,
                fontSize = 14.sp,
                modifier = Modifier.height(48.dp),
                weight = 1.2f
            )

            // Comma
            KeyButton(
                text = "、",
                onClick = { onKeyPressed(",") },
                isDarkTheme = isDarkTheme,
                modifier = Modifier.height(48.dp)
            )

            // Space
            SpaceKey(
                onClick = { onKeyPressed("SPACE") },
                isDarkTheme = isDarkTheme,
                modifier = Modifier.height(48.dp)
            )

            // Period
            KeyButton(
                text = "。",
                onClick = { onKeyPressed(".") },
                isDarkTheme = isDarkTheme,
                modifier = Modifier.height(48.dp)
            )

            // Enter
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

/**
 * Katakana keyboard - same layout as Hiragana but converts to katakana
 */
@Composable
fun KatakanaKeyboard(
    onKeyPressed: (String) -> Unit,
    onModeChange: (InputMode) -> Unit,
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
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p").forEach { key ->
                KeyButton(
                    text = key,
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
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").forEach { key ->
                KeyButton(
                    text = key,
                    onClick = { onKeyPressed(key) },
                    isDarkTheme = isDarkTheme,
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        // Row 3: Z X C V B N M + Delete
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Mode switch to hiragana
            KeyButton(
                text = "かな",
                onClick = { onModeChange(InputMode.HIRAGANA) },
                isSpecial = true,
                isDarkTheme = isDarkTheme,
                fontSize = 12.sp,
                modifier = Modifier.height(48.dp),
                weight = 1.5f
            )

            listOf("z", "x", "c", "v", "b", "n", "m").forEach { key ->
                KeyButton(
                    text = key,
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
                text = "ABC",
                onClick = { onModeChange(InputMode.ALPHABET) },
                isSpecial = true,
                isDarkTheme = isDarkTheme,
                fontSize = 14.sp,
                modifier = Modifier.height(48.dp),
                weight = 1.2f
            )

            KeyButton(
                text = "、",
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
                text = "。",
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
