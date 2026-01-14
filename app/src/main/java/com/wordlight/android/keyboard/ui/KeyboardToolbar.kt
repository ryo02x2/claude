package com.wordlight.android.keyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun KeyboardToolbar(
    showBrowser: Boolean,
    showNotepad: Boolean,
    onBrowserToggle: () -> Unit,
    onNotepadToggle: () -> Unit,
    isDarkTheme: Boolean
) {
    val backgroundColor = if (isDarkTheme) Color(0xFF37474F) else Color(0xFFF5F5F5)
    val iconColor = if (isDarkTheme) Color(0xFFB0BEC5) else Color(0xFF757575)
    val activeIconColor = Color(0xFF1976D2)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(backgroundColor)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Browser button
        Icon(
            imageVector = Icons.Default.Language,
            contentDescription = "Browser",
            tint = if (showBrowser) activeIconColor else iconColor,
            modifier = Modifier
                .size(28.dp)
                .clickable { onBrowserToggle() }
        )

        Spacer(modifier = Modifier.weight(1f))

        // Notepad button
        Icon(
            imageVector = Icons.Default.Notes,
            contentDescription = "Notepad",
            tint = if (showNotepad) activeIconColor else iconColor,
            modifier = Modifier
                .size(28.dp)
                .clickable { onNotepadToggle() }
        )

        Spacer(modifier = Modifier.weight(1f))

        // Settings button (opens settings activity)
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Settings",
            tint = iconColor,
            modifier = Modifier
                .size(28.dp)
                .clickable { /* Open settings */ }
        )
    }
}

@Composable
fun ComposingTextBar(
    text: String,
    isDarkTheme: Boolean
) {
    val backgroundColor = if (isDarkTheme) Color(0xFF455A64) else Color(0xFFE0E0E0)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF212121)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .background(backgroundColor)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Text(
            text = text,
            color = textColor.copy(alpha = 0.7f),
            modifier = Modifier.weight(1f)
        )
    }
}
