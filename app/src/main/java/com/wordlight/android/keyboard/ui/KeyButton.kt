package com.wordlight.android.keyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun KeyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    weight: Float = 1f,
    isSpecial: Boolean = false,
    isDarkTheme: Boolean = false,
    fontSize: TextUnit = 20.sp,
    subText: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val backgroundColor = when {
        isPressed -> if (isDarkTheme) Color(0xFF455A64) else Color(0xFFCFD8DC)
        isSpecial -> if (isDarkTheme) Color(0xFF546E7A) else Color(0xFFB0BEC5)
        else -> if (isDarkTheme) Color(0xFF37474F) else Color.White
    }

    val textColor = if (isDarkTheme) Color.White else Color(0xFF212121)

    Box(
        modifier = modifier
            .weight(weight)
            .padding(2.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = text,
                color = textColor,
                fontSize = fontSize,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
            if (subText != null) {
                Text(
                    text = subText,
                    color = textColor.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SpaceKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false
) {
    KeyButton(
        text = "space",
        onClick = onClick,
        modifier = modifier,
        weight = 5f,
        isDarkTheme = isDarkTheme,
        fontSize = 14.sp
    )
}

@Composable
fun DeleteKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false
) {
    KeyButton(
        text = "⌫",
        onClick = onClick,
        modifier = modifier,
        isSpecial = true,
        isDarkTheme = isDarkTheme
    )
}

@Composable
fun EnterKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false
) {
    KeyButton(
        text = "⏎",
        onClick = onClick,
        modifier = modifier,
        isSpecial = true,
        isDarkTheme = isDarkTheme
    )
}

@Composable
fun ShiftKey(
    onClick: () -> Unit,
    isEnabled: Boolean,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false
) {
    val backgroundColor = when {
        isEnabled -> if (isDarkTheme) Color(0xFF1976D2) else Color(0xFF1976D2)
        else -> if (isDarkTheme) Color(0xFF546E7A) else Color(0xFFB0BEC5)
    }

    Box(
        modifier = modifier
            .weight(1.5f)
            .padding(2.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "⇧",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Normal
        )
    }
}
