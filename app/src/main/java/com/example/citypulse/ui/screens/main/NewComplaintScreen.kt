package com.example.citypulse.ui.screens.main

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.example.citypulse.ui.theme.Black
import com.example.citypulse.ui.theme.TextSecondary
import com.example.citypulse.ui.theme.White
import com.example.citypulse.viewmodel.ComplaintsViewModel
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ✅ HARUS DI LUAR COMPOSABLE (top-level / file-level)
private enum class Pending { NONE, LOCATION }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewComplaintScreen(nav: NavHostController, uid: String) {
    val vm = remember { ComplaintsViewModel() }
    val state by vm.state.collectAsState()

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val categories = listOf(
        "Infrastructure", "Road Maintenance", "Waste Management",
        "Public Transport", "Healthcare", "Other"
    )
    var expanded by remember { mutableStateOf(false) }

    // ✅ setelah sukses create -> balik
    LaunchedEffect(state.created) {
        if (state.created) {
            vm.consumeCreated()
            nav.popBackStack()
        }
    }

    val canSubmit = title.isNotBlank() && category.isNotBlank() && description.isNotBlank()

    // =========================
    // Location + Time helpers
    // =========================
    val ctx = LocalContext.current
    val fused = remember { LocationServices.getFusedLocationProviderClient(ctx) }
    var helperMsg by remember { mutableStateOf<String?>(null) }

    var pending by remember { mutableStateOf(Pending.NONE) }

    fun appendLineSmart(newLine: String) {
        val trimmed = description.trimEnd()
        description = when {
            trimmed.isBlank() -> newLine
            trimmed.contains(newLine) -> trimmed // biar ga dobel
            else -> trimmed + "\n" + newLine
        }
    }

    fun addTimeToDescription() {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy • HH:mm", Locale.getDefault())
        appendLineSmart("🕒 Time: ${sdf.format(Date())}")
        helperMsg = "Time inserted"
    }

    @SuppressLint("MissingPermission")
    fun fetchAndInsertLocation() {
        helperMsg = "Getting location..."
        fused.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    val lat = String.format(Locale.US, "%.6f", loc.latitude)
                    val lon = String.format(Locale.US, "%.6f", loc.longitude)
                    appendLineSmart("📍 Location: $lat, $lon")
                    helperMsg = "Location inserted"
                } else {
                    helperMsg = "Location not available. Try again outside / turn on GPS."
                }
            }
            .addOnFailureListener {
                helperMsg = "Failed to get location."
            }
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fine || coarse
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
                (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true)

        if (granted && pending == Pending.LOCATION) {
            pending = Pending.NONE
            fetchAndInsertLocation()
        } else {
            pending = Pending.NONE
            helperMsg = "Permission denied. Can't insert location."
        }
    }

    fun onClickLocation() {
        if (hasLocationPermission()) {
            fetchAndInsertLocation()
        } else {
            pending = Pending.LOCATION
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // =========================
    // UI
    // =========================
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // Header (hitam)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Black)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = null, tint = White)
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        "New Complaint",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                    Spacer(Modifier.height(2.dp))
                    Text("Report an issue", color = TextSecondary)
                }
            }
        }

        // Content
        val scroll = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 18.dp)
                .padding(top = 14.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (state.loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (state.error != null) {
                Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text("Title", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("Brief description of the issue") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.EditNote, contentDescription = null) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                            cursorColor = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Text("Category", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            placeholder = { Text("Select a category") },
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Outlined.Label, contentDescription = null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                                cursorColor = MaterialTheme.colorScheme.onSurface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                        ) {
                            categories.forEach { c ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            c,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    onClick = {
                                        category = c
                                        expanded = false
                                    },
                                    colors = MenuDefaults.itemColors(
                                        textColor = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }

                    Text("Description", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = { Text("Provide detailed information about the issue...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onClickLocation() }) {
                                    Icon(
                                        Icons.Outlined.MyLocation,
                                        contentDescription = "Insert coordinates",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(onClick = { addTimeToDescription() }) {
                                    Icon(
                                        Icons.Outlined.Schedule,
                                        contentDescription = "Insert time",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                            cursorColor = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Text(
                        helperMsg ?: "Tip: Tap 📍 to insert coordinates and 🕒 to insert time.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                }
            }

            Button(
                onClick = {
                    if (uid.isBlank()) return@Button
                    vm.create(
                        uid = uid,
                        title = title.trim(),
                        category = category.trim(),
                        description = description.trim()
                    )
                },
                enabled = canSubmit && !state.loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = Color(0xFFE0E0E0),
                    disabledContentColor = Color(0xFF9A9A9A)
                )
            ) {
                Text("Submit Complaint", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(90.dp))
        }
    }
}
