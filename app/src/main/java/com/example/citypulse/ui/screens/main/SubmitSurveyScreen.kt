package com.example.citypulse.ui.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.citypulse.R
import com.example.citypulse.ui.components.WrapFlowRow
import com.example.citypulse.viewmodel.SurveyViewModel
import androidx.compose.foundation.lazy.grid.items
@Composable
fun SubmitSurveyScreen(
    nav: NavHostController,
    uid: String
) {
    val vm = remember { SurveyViewModel() }
    val state by vm.state.collectAsState()

    var step by remember { mutableStateOf(1) } // 1..3

    var service by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("Downtown") }

    var rating by remember { mutableStateOf(4) }
    var ratingLabel by remember { mutableStateOf("Very Good") }

    val allTags = listOf(
        "Excellent Service",
        "Timely Response",
        "Needs Improvement",
        "Poor Quality",
        "Staff Behavior",
        "Cleanliness"
    )
    var selectedTags by remember { mutableStateOf(setOf<String>()) }
    var comment by remember { mutableStateOf("") }

    fun updateRatingLabel(r: Int) {
        ratingLabel = when (r) {
            5 -> "Excellent"
            4 -> "Very Good"
            3 -> "Good"
            2 -> "Fair"
            else -> "Poor"
        }
    }

    LaunchedEffect(rating) { updateRatingLabel(rating) }

    LaunchedEffect(state.created) {
        if (state.created) {
            vm.consumeCreated()
            nav.popBackStack()
        }
    }

    // ✅ supaya status bar / nav bar tidak menimpa konten
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        SubmitHeader(
            step = step,
            onBack = { nav.popBackStack() }
        )

        // Content area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.error != null) Text(state.error ?: "", color = MaterialTheme.colorScheme.error)

            when (step) {
                1 -> Step1Service(
                    service = service,
                    onService = { service = it },
                    onContinue = { step = 2 }
                )

                2 -> Step2RatingRegion(
                    service = service.ifBlank { "Road Maintenance" },
                    rating = rating,
                    ratingLabel = ratingLabel,
                    onRating = { rating = it },
                    region = region,
                    onRegion = { region = it },
                    onBack = { step = 1 },
                    onContinue = { step = 3 }
                )

                3 -> Step3TagsComment(
                    tags = allTags,
                    selected = selectedTags,
                    onToggle = { tag ->
                        selectedTags =
                            if (selectedTags.contains(tag)) selectedTags - tag else selectedTags + tag
                    },
                    comment = comment,
                    onComment = { comment = it },
                    onBack = { step = 2 },
                    onSubmit = {
                        if (uid.isBlank()) return@Step3TagsComment
                        vm.create(
                            uid = uid,
                            service = service.ifBlank { "Road Maintenance" },
                            region = region,
                            rating = rating,
                            tags = selectedTags.toList(),
                            comment = comment
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun SubmitHeader(
    step: Int,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = null)
            }

            Spacer(Modifier.width(8.dp))

            // ✅ logo city + CityPulse
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
            ) {
                Box(
                    modifier = Modifier.size(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // GANTI kalau nama drawable logomu beda
                    Icon(
                        painter = painterResource(R.drawable.logo_city),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Text("CityPulse", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(10.dp))

        Text(
            "Submit Survey",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            "Step $step of 3",
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
        )

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(Modifier.weight(1f)) { StepBar(active = step >= 1) }
            Box(Modifier.weight(1f)) { StepBar(active = step >= 2) }
            Box(Modifier.weight(1f)) { StepBar(active = step >= 3) }
        }
    }
}

@Composable
private fun StepBar(active: Boolean) {
    val color = if (active) MaterialTheme.colorScheme.onSurface
    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp),
        shape = RoundedCornerShape(999.dp),
        color = color
    ) {}
}

/* ---------------------------
   STEP 1 - SERVICE (1 kolom)
---------------------------- */
@Composable
private fun Step1Service(
    service: String,
    onService: (String) -> Unit,
    onContinue: () -> Unit
) {
    val services = listOf(
        "Public Transport",
        "Healthcare",
        "Road Maintenance",
        "Waste Management",
        "Education",
        "Water Supply",
        "Electricity",
        "Internet",
        "Public Safety",
        "Administrative",
        "Parks & Recreation",
        "Housing",
        "Licensing",
        "Emergency"
    )

    Text("Select Service", fontWeight = FontWeight.SemiBold)

    // list bisa scroll, tombol ada di bawah tapi tidak mentok
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(services) { s ->
                ServiceChoiceCard(
                    title = s,
                    subtitle = "Tap to choose",
                    iconRes = serviceIconRes(s),
                    selected = service == s,
                    onClick = { onService(s) }
                )
            }
        }

        // ✅ Continue lebih besar + tidak mentok bawah
        Button(
            onClick = onContinue,
            enabled = service.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(bottom = 22.dp), // naikkan dari bawah
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onSurface,
                contentColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Text("Continue", fontWeight = FontWeight.SemiBold)
        }
    }
}

/* ---------------------------
   STEP 2 - RATING (BLACK) + REGION
---------------------------- */
@Composable
private fun Step2RatingRegion(
    service: String,
    rating: Int,
    ratingLabel: String,
    onRating: (Int) -> Unit,
    region: String,
    onRegion: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val regions = listOf(
        "Downtown", "North District", "South District", "East District", "West District"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Content scroll area
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            item {
                RatingCardBlack(
                    service = service,
                    rating = rating,
                    ratingLabel = ratingLabel,
                    onRating = onRating
                )
            }

            item {
                Text("Select Region", fontWeight = FontWeight.SemiBold)
            }

            items(regions) { r ->
                RegionChoiceCard(
                    text = r,
                    selected = region == r,
                    onClick = { onRegion(r) }
                )
            }
        }

        // Bottom buttons (naik dari bawah)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f))
            ) { Text("Back", fontWeight = FontWeight.SemiBold) }

            Button(
                onClick = onContinue,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface
                )
            ) { Text("Continue", fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun RatingCardBlack(
    service: String,
    rating: Int,
    ratingLabel: String,
    onRating: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(26.dp)),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Rate Your Experience",
                color = MaterialTheme.colorScheme.surface,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                service,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.70f)
            )

            Spacer(Modifier.height(14.dp))

            // ✅ stars center
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                (1..5).forEach { i ->
                    IconButton(onClick = { onRating(i) }) {
                        Icon(
                            imageVector = if (i <= rating) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                            contentDescription = null,
                            modifier = Modifier.size(34.dp),
                            tint = MaterialTheme.colorScheme.surface
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                ratingLabel,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.70f)
            )
        }
    }
}

@Composable
private fun RegionChoiceCard(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface
    val fg = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
    val border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = border,
        tonalElevation = if (selected) 2.dp else 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 18.dp),
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/* ---------------------------
   STEP 3 - TAGS + COMMENT (wrap rapi)
---------------------------- */
@Composable
private fun Step3TagsComment(
    tags: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    comment: String,
    onComment: (String) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            item {
                Text("Select Tags (Optional)", fontWeight = FontWeight.SemiBold)
            }

            item {
                // ✅ rapi 2 kolom (wrap) + chip tidak “offside”
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp) // biar tidak “ngambil” seluruh tinggi layar
                ) {
                    items(tags) { t ->
                        TagPill(
                            text = t,
                            selected = selected.contains(t),
                            onClick = { onToggle(t) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Text("Additional Comments (Optional)", fontWeight = FontWeight.SemiBold)
            }

            item {
                OutlinedTextField(
                    value = comment,
                    onValueChange = onComment,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    shape = RoundedCornerShape(22.dp),
                    placeholder = { Text("Write your comment...") }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f))
            ) { Text("Back", fontWeight = FontWeight.SemiBold) }

            Button(
                onClick = onSubmit,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface
                )
            ) { Text("Submit", fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun TagPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface
    val fg = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
    val border = if (selected) null else BorderStroke(
        1.dp,
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
    )

    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = border
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = text, color = fg, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}



/* ---------------------------
   SERVICE CARD (icon + radio)
---------------------------- */
@Composable
private fun ServiceChoiceCard(
    title: String,
    subtitle: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface
    val fg = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
    val sub = if (selected) MaterialTheme.colorScheme.surface.copy(alpha = 0.70f)
    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)

    val border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp),
        shape = RoundedCornerShape(26.dp),
        color = bg,
        border = border,
        tonalElevation = if (selected) 2.dp else 0.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.surface.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = fg, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = sub)
            }

            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.surface,
                    unselectedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                )
            )
        }
    }
}

/* ---------------------------
   ICON MAPPING (gunakan drawable kamu)
---------------------------- */
private fun serviceIconRes(service: String): Int {
    return when (service.trim().lowercase()) {
        "public transport", "transport" -> R.drawable.public_transport
        "healthcare" -> R.drawable.healthcare
        "road maintenance", "road" -> R.drawable.road
        "waste management", "waste" -> R.drawable.waste_management
        "education" -> R.drawable.education
        "water supply", "water" -> R.drawable.water
        "electricity" -> R.drawable.electricity
        "internet" -> R.drawable.internet
        "public safety" -> R.drawable.public_safety
        "administrative" -> R.drawable.administrative
        "parks & recreation", "parks" -> R.drawable.park
        "housing" -> R.drawable.housing
        "licensing" -> R.drawable.licensing
        "emergency" -> R.drawable.emergency
        else -> R.drawable.all_services
    }
}
