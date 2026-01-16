package com.example.citypulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.citypulse.ui.theme.Black
import com.example.citypulse.ui.theme.TextSecondary
import com.example.citypulse.ui.theme.White

@Composable
fun AppScaffold(
    title: String,
    subtitle: String,
    bottomBar: @Composable () -> Unit,
    floatingActionButton: @Composable (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = bottomBar,
        floatingActionButton = { floatingActionButton?.invoke() },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Black)
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Text(
                    text = title,
                    color = White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(text = subtitle, color = TextSecondary)
            }
        }
    ) { innerPadding ->
        // ✅ Konten HARUS pakai innerPadding supaya tidak ketabrak bottomBar / navbar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            content(PaddingValues(8.dp)) // konten kamu cukup pakai padding internalnya sendiri
        }
    }
}
