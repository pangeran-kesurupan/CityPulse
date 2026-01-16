package com.example.citypulse.ui.screens.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.citypulse.data.auth.UserSession
import com.example.citypulse.ui.components.AppScaffold
import com.example.citypulse.ui.components.ListRowItem
import com.example.citypulse.viewmodel.ProfileStatsViewModel
import com.example.citypulse.viewmodel.ProfileViewModel
import com.example.citypulse.viewmodel.SettingsViewModel

@Composable
fun ProfileScreen(
    nav: NavHostController,
    session: UserSession?,
    onLogout: () -> Unit
) {
    // ✅ Dark mode GLOBAL (DataStore) - bukan state lokal lagi
    val settingsVm: SettingsViewModel = viewModel()
    val darkMode by settingsVm.darkMode.collectAsState()

    val uid = session?.uid.orEmpty()
    val statsVm = remember { ProfileStatsViewModel() }
    val statsState by statsVm.state.collectAsState()
    val vm = remember { ProfileViewModel() }
    val state by vm.state.collectAsState()

    LaunchedEffect(uid) { if (uid.isNotBlank()) statsVm.observe(uid) }
    LaunchedEffect(uid) { if (uid.isNotBlank()) vm.load(uid) }

    val name = state.profile?.fullName?.takeIf { it.isNotBlank() }
        ?: session?.name?.takeIf { it.isNotBlank() }
        ?: "User"

    val email = state.profile?.email?.takeIf { it.isNotBlank() }
        ?: session?.email?.takeIf { it.isNotBlank() }
        ?: "-"

    AppScaffold(
        title = "Profile",
        subtitle = "Manage your account",
        bottomBar = { MainBottomBar(nav) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 18.dp)
                .padding(top = 16.dp)
                .fillMaxSize()
        ) {
            if (state.loading) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
            }

            if (state.error != null) {
                Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(10.dp))
            }

            // =========================
            // Profile Card (Edit + Logout 2 kolom)
            // =========================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.PersonOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                name,
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Icon(
                            Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // ✅ 2 kolom button: Edit Profile | Logout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { /* step berikut: Edit Profile */ },
                            enabled = uid.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("Edit", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onLogout,
                            enabled = session != null,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.onSurface,
                                contentColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Icon(Icons.Outlined.PowerSettingsNew, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("Logout", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // =========================
            // Statistics (lebih compact & konsisten)
            // =========================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Your Statistics", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))

                    if (statsState.loading) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                    }

                    if (statsState.error != null) {
                        Text(statsState.error ?: "", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(10.dp))
                    }

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            value = "${statsState.stats.surveysCount}",
                            label = "Surveys"
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            value = "${statsState.stats.complaintsCount}",
                            label = "Complaints"
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            value = "${statsState.stats.resolvedPercent}%",
                            label = "Resolved"
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // =========================
            // Settings (divider halus)
            // =========================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    ListRowItem(
                        leading = {
                            Icon(
                                Icons.Outlined.DarkMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                        },
                        title = "Dark Mode",
                        trailing = {
                            Switch(
                                checked = darkMode,
                                onCheckedChange = { settingsVm.setDarkMode(it) }, // ✅ GLOBAL!
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.surface,
                                    checkedTrackColor = MaterialTheme.colorScheme.onSurface,
                                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    uncheckedTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                                )
                            )
                        }
                    )

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    ListRowItem(
                        leading = {
                            Icon(
                                Icons.Outlined.NotificationsNone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                        },
                        title = "Notifications",
                        trailing = {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                            ) {
                                Text(
                                    "3",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    )

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    ListRowItem(
                        leading = {
                            Icon(
                                Icons.Outlined.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                        },
                        title = "Language",
                        subtitle = "English",
                        trailing = {
                            Icon(
                                Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                            )
                        }
                    )

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    ListRowItem(
                        leading = {
                            Icon(
                                Icons.Outlined.HelpOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                        },
                        title = "Help & Support",
                        trailing = {
                            Icon(
                                Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(90.dp))
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier,
    value: String,
    label: String,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                ) { /* placeholder */ }

                Text(
                    value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}
