package com.wordlight.android.keyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NotepadPanel(
    onPaste: (String) -> Unit,
    onClose: () -> Unit,
    isDarkTheme: Boolean
) {
    var noteContent by remember { mutableStateOf("") }

    val backgroundColor = if (isDarkTheme) Color(0xFF37474F) else Color(0xFFF5F5F5)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF212121)
    val noteAreaBg = if (isDarkTheme) Color(0xFF455A64) else Color.White
    val buttonBg = if (isDarkTheme) Color(0xFF546E7A) else Color(0xFFE0E0E0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(backgroundColor)
    ) {
        // Header with action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Notepad",
                color = textColor,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 8.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Paste to input button
                ActionChip(
                    icon = Icons.Default.ContentPaste,
                    text = "Paste",
                    onClick = {
                        if (noteContent.isNotEmpty()) {
                            onPaste(noteContent)
                        }
                    },
                    isDarkTheme = isDarkTheme
                )

                // Clear button
                ActionChip(
                    icon = Icons.Default.Delete,
                    text = "Clear",
                    onClick = { noteContent = "" },
                    isDarkTheme = isDarkTheme
                )

                // Close button
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = textColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Note text area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(noteAreaBg)
                .padding(12.dp)
        ) {
            BasicTextField(
                value = noteContent,
                onValueChange = { noteContent = it },
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                textStyle = TextStyle(
                    color = textColor,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(Color(0xFF1976D2)),
                decorationBox = { innerTextField ->
                    Box {
                        if (noteContent.isEmpty()) {
                            Text(
                                text = "Write your notes here...",
                                color = textColor.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        // Character count
        Text(
            text = "${noteContent.length} characters",
            color = textColor.copy(alpha = 0.5f),
            fontSize = 10.sp,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .align(Alignment.End)
        )
    }
}

@Composable
private fun ActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit,
    isDarkTheme: Boolean
) {
    val chipBg = if (isDarkTheme) Color(0xFF546E7A) else Color(0xFFE0E0E0)
    val contentColor = if (isDarkTheme) Color.White else Color(0xFF212121)

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(chipBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            color = contentColor,
            fontSize = 11.sp
        )
    }
}
