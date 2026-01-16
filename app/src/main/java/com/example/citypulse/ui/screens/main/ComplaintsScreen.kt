package com.example.citypulse.ui.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.citypulse.ui.components.AppScaffold
import com.example.citypulse.ui.components.EmptyStateCard
import com.example.citypulse.ui.components.StatusChip
import com.example.citypulse.ui.navigation.Routes
import com.example.citypulse.viewmodel.ComplaintsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------- Helpers untuk icon kategori + dialog status ----------

private fun categoryIcon(category: String): ImageVector {
    val c = category.trim().lowercase()
    return when {
        c.contains("infra") -> Icons.Outlined.Build
        c.contains("road") -> Icons.Outlined.Build
        c.contains("water") -> Icons.Outlined.WarningAmber
        c.contains("safety") -> Icons.Outlined.WarningAmber
        else -> Icons.Outlined.Build
    }
}

private data class StatusDialogVisual(
    val icon: ImageVector,
    val label: String,
    val softBg: Color
)

private fun statusDialogVisuals(status: String): StatusDialogVisual {
    return when (status.trim().lowercase()) {
        "open" -> StatusDialogVisual(
            icon = Icons.Outlined.Info,
            label = "Open",
            softBg = Color(0xFFEDEDED)
        )
        "in progress" -> StatusDialogVisual(
            icon = Icons.Outlined.HourglassBottom,
            label = "In Progress",
            softBg = Color(0xFFECE6FF)
        )
        "resolved" -> StatusDialogVisual(
            icon = Icons.Outlined.CheckCircle,
            label = "Resolved",
            softBg = Color(0xFFE3F7EA)
        )
        else -> StatusDialogVisual(
            icon = Icons.Outlined.Info,
            label = status,
            softBg = Color(0xFFEDEDED)
        )
    }
}

@Composable
private fun StatusOptionButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val v = statusDialogVisuals(text)

    val bg = if (selected) Color(0xFF111111) else v.softBg
    val fg = if (selected) Color.White else Color(0xFF111111)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.10f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        color = if (selected) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(v.icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            }

            Spacer(Modifier.width(12.dp))

            Text(
                v.label,
                color = fg,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )

            if (selected) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun UpdateStatusDialog(
    show: Boolean,
    currentStatus: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!show) return

    val options = listOf("Open", "In Progress", "Resolved")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Color(0xFFF4F0FA),
        title = {
            Text(
                "Update Status",
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                options.forEach { s ->
                    StatusOptionButton(
                        text = s,
                        selected = s.equals(currentStatus, ignoreCase = true),
                        onClick = { onPick(s) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

// ---------- Main Screen ----------

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ComplaintsScreen(nav: NavHostController, uid: String) {
    val vm = remember { ComplaintsViewModel() }
    val state by vm.state.collectAsState()

    val tabs = listOf("All", "Open", "In Progress", "Resolved")

    var query by remember { mutableStateOf("") }

    var showStatusDialog by remember { mutableStateOf(false) }
    var selectedComplaintId by remember { mutableStateOf("") }
    var currentStatus by remember { mutableStateOf("Open") }

    fun reloadRealtime() {
        if (uid.isNotBlank()) vm.observe(uid)
    }

    LaunchedEffect(uid) { reloadRealtime() }

    val df = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    val pullState = rememberPullRefreshState(
        refreshing = state.loading,
        onRefresh = { reloadRealtime() }
    )

    val filtered = remember(state.items, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) state.items
        else state.items.filter {
            it.title.lowercase().contains(q) ||
                    it.description.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.status.lowercase().contains(q)
        }
    }

    UpdateStatusDialog(
        show = showStatusDialog,
        currentStatus = currentStatus,
        onPick = { chosen ->
            showStatusDialog = false
            if (uid.isNotBlank() && selectedComplaintId.isNotBlank()) {
                vm.updateStatus(uid, selectedComplaintId, chosen)
            }
        },
        onDismiss = { showStatusDialog = false }
    )

    AppScaffold(
        title = "Complaints",
        subtitle = "Track and manage issues",
        bottomBar = { MainBottomBar(nav) },
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 18.dp)
                .padding(top = 0.dp)
                .fillMaxSize()
                .pullRefresh(pullState)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {

                // Search
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text("Search complaints...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
                    )
                )

                // Tabs (hitam-putih seperti referensi)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tabs) { t ->
                        val selected = state.selectedStatus == t

                        FilterChip(
                            selected = selected,
                            onClick = { if (uid.isNotBlank()) vm.setFilter(uid, t) },
                            label = { Text(t, fontWeight = FontWeight.SemiBold) },
                            shape = RoundedCornerShape(999.dp),
                            border = if (!selected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f))
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                                selectedLabelColor = MaterialTheme.colorScheme.surface,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }

                if (state.error != null) {
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                }

                // Empty state
                if (!state.loading && filtered.isEmpty()) {
                    EmptyStateCard(
                        title = if (query.isBlank()) "No complaints yet" else "No results",
                        desc = if (query.isBlank())
                            "Create a complaint to track progress here."
                        else
                            "Try different keywords or clear search.",
                        actionText = if (query.isBlank()) "New Complaint" else "Clear Search",
                        onAction = {
                            if (query.isBlank()) nav.navigate(Routes.NEW_COMPLAINT)
                            else query = ""
                        }
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(Modifier.padding(16.dp)) {

                                    // Header row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val icon = categoryIcon(item.category)

                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(icon, contentDescription = null)
                                            }
                                        }

                                        Spacer(Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.title, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                item.category,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.60f)
                                            )
                                        }

                                        TextButton(
                                            onClick = {
                                                selectedComplaintId = item.id
                                                currentStatus = item.status
                                                showStatusDialog = true
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("Update", fontWeight = FontWeight.SemiBold)
                                            Spacer(Modifier.width(6.dp))
                                            Icon(
                                                Icons.Outlined.ArrowForwardIos,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        item.description,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.70f)
                                    )

                                    Spacer(Modifier.height(12.dp))

                                    // Footer row: StatusChip + date
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // ✅ pakai StatusChip kamu (bukan StatusPill)
                                        StatusChip(item.status)

                                        Spacer(Modifier.weight(1f))

                                        val dateText =
                                            if (item.createdAtMillis == 0L) "-" else df.format(Date(item.createdAtMillis))

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.CalendarMonth,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                dateText,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.60f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(Modifier.height(110.dp)) }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = state.loading,
                state = pullState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
