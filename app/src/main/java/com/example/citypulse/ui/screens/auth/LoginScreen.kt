package com.example.citypulse.ui.screens.auth

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.citypulse.R
import com.example.citypulse.ui.components.AppTextField
import com.example.citypulse.ui.theme.Bg
import com.example.citypulse.ui.theme.TextSecondary
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@Composable
fun LoginScreen(
    onSignIn: (email: String, password: String) -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    onGoogleIdToken: (String) -> Unit,
    onAppleClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    val canSignIn = email.isNotBlank() && pass.isNotBlank()

    val headerHeight = 300.dp
    val context = LocalContext.current
    val activity = remember(context) { context as? Activity } // ✅ aman (tidak crash)

    /**
     * ✅ Card naik masuk ke lengkung header, tapi aman subtitle
     */
    val overlapIntoHeader = 46.dp
    val desiredTop = headerHeight - overlapIntoHeader

    // batas aman setelah icon+judul+subtitle
    val safeAfterSubtitle = 210.dp
    val cardTopOffset = if (desiredTop < safeAfterSubtitle) safeAfterSubtitle else desiredTop

    val headerBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.onSurface,
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        )
    )

    // ✅ Google launcher
    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data: Intent? = result.data
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (!idToken.isNullOrBlank()) onGoogleIdToken(idToken)
        } catch (_: Exception) {
            // Optional: tampilkan error dari luar via state/snackbar
        }
    }

    // ✅ Google client (dibuat hanya kalau activity ada)
    val googleClient = remember(activity) {
        if (activity == null) return@remember null
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .build()
        GoogleSignIn.getClient(activity, gso)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
    ) {
        // ✅ Header gelap + aman status bar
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
                    .padding(top = 46.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ✅ Logo dari drawable
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(14.dp, RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_city),
                        contentDescription = "City logo",
                        modifier = Modifier.size(34.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "CityPulse",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.surface
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Track public service satisfaction",
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                )
            }
        }

        // ✅ Konten scroll + card naik ke header (tanpa nutup subtitle)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = cardTopOffset)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(26.dp)),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Welcome Back",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Enter your details below",
                        color = TextSecondary
                    )

                    Spacer(Modifier.height(6.dp))

                    AppTextField(
                        label = "Email Address",
                        value = email,
                        placeholder = "your.email@example.com",
                        onValueChange = { email = it }
                    )

                    AppTextField(
                        label = "Password",
                        value = pass,
                        placeholder = "Enter your password",
                        onValueChange = { pass = it },
                        isPassword = true
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onForgotPassword) {
                            Text("Forgot your password?")
                        }
                    }

                    Button(
                        onClick = { onSignIn(email.trim(), pass) },
                        enabled = canSignIn,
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
                        Text("Sign in", fontWeight = FontWeight.SemiBold)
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
                            text = "  or  ",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Divider(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                    }

                    // ✅ Social buttons pakai icon drawable (jangan ditint)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val intent = googleClient?.signInIntent
                                if (intent != null) googleLauncher.launch(intent)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            enabled = googleClient != null // ✅ disable kalau tidak ada Activity
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_google),
                                contentDescription = "Google",
                                modifier = Modifier.size(18.dp),
                                tint = Color.Unspecified // ✅ penting
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Google", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = onAppleClick,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_apple),
                                contentDescription = "Apple",
                                modifier = Modifier.size(18.dp),
                                tint = Color.Unspecified // ✅ penting biar logo apple benar
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Apple", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Don't have an account? ", color = TextSecondary)
                TextButton(onClick = onRegister, contentPadding = PaddingValues(0.dp)) {
                    Text("Register", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
