package com.wordlight.android.keyboard.ui

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.net.URLEncoder

@Composable
fun BrowserPanel(
    onSearchWeb: (String) -> Unit,
    onClose: () -> Unit,
    isDarkTheme: Boolean
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var currentUrl by remember { mutableStateOf("") }
    var webView by remember { mutableStateOf<WebView?>(null) }

    val backgroundColor = if (isDarkTheme) Color(0xFF37474F) else Color(0xFFF5F5F5)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF212121)
    val searchBarBg = if (isDarkTheme) Color(0xFF455A64) else Color.White

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(backgroundColor)
    ) {
        // Search bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            IconButton(
                onClick = { webView?.goBack() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = textColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Forward button
            IconButton(
                onClick = { webView?.goForward() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Forward",
                    tint = textColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Search input
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(searchBarBg)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = textColor.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(
                            color = textColor,
                            fontSize = 14.sp
                        ),
                        singleLine = true,
                        decorationBox = { innerTextField ->
                            Box {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search or enter URL",
                                        color = textColor.copy(alpha = 0.5f),
                                        fontSize = 14.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }

            // Search/Go button
            IconButton(
                onClick = {
                    if (searchQuery.isNotEmpty()) {
                        val url = if (searchQuery.startsWith("http://") || searchQuery.startsWith("https://")) {
                            searchQuery
                        } else {
                            "https://www.google.com/search?q=${URLEncoder.encode(searchQuery, "UTF-8")}"
                        }
                        currentUrl = url
                        webView?.loadUrl(url)
                    }
                },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Go",
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(20.dp)
                )
            }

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

        // Quick search buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SearchChip(
                text = "Google",
                onClick = {
                    if (searchQuery.isNotEmpty()) {
                        val url = "https://www.google.com/search?q=${URLEncoder.encode(searchQuery, "UTF-8")}"
                        currentUrl = url
                        webView?.loadUrl(url)
                    }
                },
                isDarkTheme = isDarkTheme
            )
            SearchChip(
                text = "Wikipedia",
                onClick = {
                    if (searchQuery.isNotEmpty()) {
                        val url = "https://ja.wikipedia.org/wiki/${URLEncoder.encode(searchQuery, "UTF-8")}"
                        currentUrl = url
                        webView?.loadUrl(url)
                    }
                },
                isDarkTheme = isDarkTheme
            )
            SearchChip(
                text = "Paste",
                onClick = {
                    if (searchQuery.isNotEmpty()) {
                        onSearchWeb(searchQuery)
                    }
                },
                isDarkTheme = isDarkTheme
            )
        }

        // WebView
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webView = this
                    if (currentUrl.isNotEmpty()) {
                        loadUrl(currentUrl)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun SearchChip(
    text: String,
    onClick: () -> Unit,
    isDarkTheme: Boolean
) {
    val chipBg = if (isDarkTheme) Color(0xFF546E7A) else Color(0xFFE0E0E0)
    val textColor = if (isDarkTheme) Color.White else Color(0xFF212121)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(chipBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp
        )
    }
}
