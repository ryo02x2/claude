package com.wordlight.android.keyboard.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wordlight.android.data.model.InputMode

@Composable
fun NumberKeyboard(
    onKeyPressed: (String) -> Unit,
    onModeChange: (InputMode) -> Unit,
    isDarkTheme: Boolean
) {
    var showSymbols by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp)
    ) {
        if (!showSymbols) {
            // Numbers and basic symbols
            // Row 1: 1 2 3 4 5 6 7 8 9 0
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").forEach { key ->
                    KeyButton(
                        text = key,
                        onClick = { onKeyPressed(key) },
                        isDarkTheme = isDarkTheme,
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Row 2: - / : ; ( ) $ & @ "
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "\"").forEach { key ->
                    KeyButton(
                        text = key,
                        onClick = { onKeyPressed(key) },
                        isDarkTheme = isDarkTheme,
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Row 3: #+=  . , ? ! ' + Delete
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                KeyButton(
                    text = "#+=",
                    onClick = { showSymbols = true },
                    isSpecial = true,
                    isDarkTheme = isDarkTheme,
                    fontSize = 12.sp,
                    modifier = Modifier.height(48.dp),
                    weight = 1.5f
                )

                listOf(".", ",", "?", "!", "'").forEach { key ->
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
        } else {
            // More symbols
            // Row 1: [ ] { } # % ^ * + =
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                listOf("[", "]", "{", "}", "#", "%", "^", "*", "+", "=").forEach { key ->
                    KeyButton(
                        text = key,
                        onClick = { onKeyPressed(key) },
                        isDarkTheme = isDarkTheme,
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Row 2: _ \ | ~ < > € £ ¥ •
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                listOf("_", "\\", "|", "~", "<", ">", "€", "£", "¥", "•").forEach { key ->
                    KeyButton(
                        text = key,
                        onClick = { onKeyPressed(key) },
                        isDarkTheme = isDarkTheme,
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Row 3: 123 . , ? ! ' + Delete
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                KeyButton(
                    text = "123",
                    onClick = { showSymbols = false },
                    isSpecial = true,
                    isDarkTheme = isDarkTheme,
                    fontSize = 12.sp,
                    modifier = Modifier.height(48.dp),
                    weight = 1.5f
                )

                listOf(".", ",", "?", "!", "'").forEach { key ->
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
        }

        // Row 4: Mode switches + Space + Enter
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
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
