package com.example.citypulse.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.citypulse.R
import com.example.citypulse.ui.components.AppTextField
import com.example.citypulse.ui.theme.Bg
import com.example.citypulse.ui.theme.TextSecondary

@Composable
fun RegisterScreen(
    onCreateAccount: (fullName: String, email: String, password: String) -> Unit,
    onSignIn: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    val emailTrim = email.trim()
    val fullNameTrim = fullName.trim()
    val emailOk = emailTrim.contains("@") && emailTrim.contains(".")
    val passMatch = pass == confirm

    val strength = remember(pass) { passwordStrength(pass) }
    val canSubmit = fullNameTrim.isNotBlank() && emailOk && pass.length >= 6 && passMatch

    val headerHeight = 260.dp
    val cardTopOffset = headerHeight - 92.dp

    val headerBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.onSurface,
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f),
        )
    )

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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "CityPulse",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.surface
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
                        text = "Get started free.",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Create your account to get started",
                        color = TextSecondary
                    )

                    Spacer(Modifier.height(4.dp))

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

                    AppTextField(
                        label = "Your name",
                        value = fullName,
                        placeholder = "John Doe",
                        onValueChange = { fullName = it }
                    )

                    AppTextField(
                        label = "Password",
                        value = pass,
                        placeholder = "Create a password",
                        onValueChange = { pass = it },
                        isPassword = true
                    )

                    PasswordStrengthRow(strength = strength)

                    AppTextField(
                        label = "Confirm Password",
                        value = confirm,
                        placeholder = "Repeat your password",
                        onValueChange = { confirm = it },
                        isPassword = true
                    )
                    if (confirm.isNotBlank() && !passMatch) {
                        Text(
                            text = "Password does not match",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    Button(
                        onClick = { onCreateAccount(fullNameTrim, emailTrim, pass) },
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
                        Text("Sign up", fontWeight = FontWeight.SemiBold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Divider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                        Text(
                            text = "  Or sign up with  ",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Divider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    }

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SocialOutlinedButton(
                            modifier = Modifier.weight(1f),
                            iconRes = R.drawable.ic_google,
                            label = "Google",
                            onClick = { /* TODO: Google Sign-In */ }
                        )
                        SocialOutlinedButton(
                            modifier = Modifier.weight(1f),
                            iconRes = R.drawable.ic_apple,
                            label = "Apple",
                            onClick = { /* TODO: Apple Sign-In */ }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Already have an account? ", color = TextSecondary)
                TextButton(onClick = onSignIn, contentPadding = PaddingValues(0.dp)) {
                    Text("Sign In", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SocialOutlinedButton(
    modifier: Modifier = Modifier,
    iconRes: Int,
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 14.dp),
        border = ButtonDefaults.outlinedButtonBorder
    ) {
        // bubble icon biar rapi & tidak crop
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        ) {
            Box(
                modifier = Modifier.size(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color.Unspecified // ✅ biar warna asli dari vector drawable
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

private enum class Strength { WEAK, OK, STRONG }

private fun passwordStrength(p: String): Strength {
    if (p.length < 6) return Strength.WEAK
    val hasDigit = p.any { it.isDigit() }
    val hasUpper = p.any { it.isUpperCase() }
    val hasSymbol = p.any { !it.isLetterOrDigit() }
    val score = listOf(hasDigit, hasUpper, hasSymbol).count { it } + if (p.length >= 10) 1 else 0
    return when {
        score >= 3 -> Strength.STRONG
        score >= 1 -> Strength.OK
        else -> Strength.WEAK
    }
}

@Composable
private fun PasswordStrengthRow(strength: Strength) {
    val (bars, label) = when (strength) {
        Strength.WEAK -> 1 to "Weak"
        Strength.OK -> 2 to "Okay"
        Strength.STRONG -> 3 to "Strong"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { i ->
            val active = i < bars
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (active) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                    )
            )
            if (i != 2) Spacer(Modifier.width(8.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            fontWeight = FontWeight.SemiBold
        )
    }
}
