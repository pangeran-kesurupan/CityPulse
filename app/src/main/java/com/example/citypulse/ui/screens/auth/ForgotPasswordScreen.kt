package com.example.citypulse.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.citypulse.ui.components.AppTextField
import com.example.citypulse.ui.theme.Bg
import com.example.citypulse.ui.theme.TextSecondary

@Composable
fun ResetPasswordScreen(
    onBack: () -> Unit,
    onSendResetLink: (email: String) -> Unit,
    isLoading: Boolean = false,
    error: String? = null,
    message: String? = null, // misal: "Reset link sent..."
    onClearMessage: (() -> Unit)? = null,
    onClearError: (() -> Unit)? = null
) {
    var email by remember { mutableStateOf("") }
    val emailTrim = email.trim()
    val emailOk = emailTrim.contains("@") && emailTrim.contains(".")
    val canSubmit = emailOk && !isLoading

    val headerHeight = 260.dp
    val cardTopOffset = headerHeight - 86.dp

    val headerBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.onSurface,
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f),
        )
    )

    // Dialog sukses / error (optional)
    if (message != null) {
        AlertDialog(
            onDismissRequest = { onClearMessage?.invoke() },
            confirmButton = {
                TextButton(onClick = { onClearMessage?.invoke() }) { Text("OK") }
            },
            title = { Text("Success") },
            text = { Text(message) }
        )
    }

    if (error != null) {
        AlertDialog(
            onDismissRequest = { onClearError?.invoke() },
            confirmButton = {
                TextButton(onClick = { onClearError?.invoke() }) { Text("OK") }
            },
            title = { Text("Error") },
            text = { Text(error) }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
    ) {
        // ===== Header =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
                .background(headerBrush)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.surface
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 40.dp)
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.MarkEmailUnread,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Reset Password",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.surface
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "We’ll email you a reset link",
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                )
            }
        }

        // ===== Content =====
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = cardTopOffset)
                .padding(bottom = 24.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Email",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    AppTextField(
                        label = "Email Address",
                        value = email,
                        placeholder = "your.email@example.com",
                        onValueChange = { email = it }
                    )

                    if (email.isNotBlank() && !emailOk) {
                        Text(
                            text = "Email is not valid",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (isLoading) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }

                    Button(
                        onClick = { onSendResetLink(emailTrim) },
                        enabled = canSubmit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onSurface,
                            contentColor = MaterialTheme.colorScheme.surface,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                            disabledContentColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                        )
                    ) {
                        Text(
                            text = if (isLoading) "Sending..." else "Send Reset Link",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = "If your email exists in our system, you’ll receive a reset link in a few minutes.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            TextButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Back to Sign in", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
