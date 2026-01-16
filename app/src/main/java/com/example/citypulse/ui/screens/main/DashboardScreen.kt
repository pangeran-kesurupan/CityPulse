package com.example.citypulse.ui.screens.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ImageNotSupported
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.citypulse.R
import com.example.citypulse.data.dashboard.WeekBar
import com.example.citypulse.ui.components.AppScaffold
import com.example.citypulse.ui.components.EmptyStateCard
import com.example.citypulse.ui.navigation.Routes
import com.example.citypulse.viewmodel.DashboardViewModel
import kotlin.math.abs

@Composable
fun DashboardScreen(nav: NavHostController, uid: String) {
    val vm = remember { DashboardViewModel() }
    val state by vm.state.collectAsState()

    LaunchedEffect(Unit) { vm.loadGlobal() }

    val data = state.data
    val isEmpty = !state.loading && data.overall == 0 && data.serviceScores.isEmpty()

    val tags = remember {
        listOf(
            "All Services",
            "Transport",
            "Healthcare",
            "Road",
            "Waste",
            "Education",
            "Water Supply",
            "Electricity",
            "Internet",
            "Public Safety",
            "Administrative",
            "Parks",
            "Housing",
            "Licensing",
            "Emergency"
        )
    }

    var selectedTag by remember { mutableStateOf("All Services") }

    AppScaffold(
        title = "Dashboard",
        subtitle = "Track public service satisfaction",
        bottomBar = { MainBottomBar(nav) },
    ) { padding ->
        val ink = MaterialTheme.colorScheme.onSurface
        val paper = MaterialTheme.colorScheme.surface
        val muted = ink.copy(alpha = 0.62f)
        val softPanel = ink.copy(alpha = 0.06f)
        val outlineSoft = ink.copy(alpha = 0.10f)

        val filteredServices = remember(data.serviceScores, selectedTag) {
            if (selectedTag == "All Services") data.serviceScores
            else data.serviceScores.filter { s ->
                s.service.contains(selectedTag, ignoreCase = true)
            }
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 0.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (state.loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = ink,
                    trackColor = ink.copy(alpha = 0.12f)
                )
            }
            if (state.error != null) {
                Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
            }

            if (isEmpty) {
                EmptyStateCard(
                    title = "No data yet",
                    desc = "Submit your first survey to generate dashboard insights.",
                    actionText = "Submit Survey",
                    onAction = { nav.navigate(Routes.SUBMIT_SURVEY) }
                )
                Spacer(Modifier.height(90.dp))
                return@AppScaffold
            }

            BannerWithOverviewCard(
                overall = data.overall,
                delta = data.overallDelta,
                ink = ink,
                paper = paper,
                muted = muted,
                softPanel = softPanel,
                outlineSoft = outlineSoft
            )

            ServiceFilterChips(
                tags = tags,
                selected = selectedTag,
                onSelected = { selectedTag = it },
                ink = ink,
                softPanel = softPanel,
                outlineSoft = outlineSoft
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = paper),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Weekly Trend", fontWeight = FontWeight.SemiBold)
                        AssistChip(
                            onClick = { },
                            label = { Text("Last 7 days") },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = softPanel,
                                labelColor = ink
                            ),
                            border = AssistChipDefaults.assistChipBorder(
                                enabled = true,
                                borderColor = outlineSoft
                            )
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    WeekBars(data.weekBars)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Top Services", fontWeight = FontWeight.SemiBold)
                Text(selectedTag, color = muted, style = MaterialTheme.typography.labelLarge)
            }

            val listToShow = filteredServices.take(6)

            if (listToShow.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = paper),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("No services found for \"$selectedTag\"", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text("Try selecting another tag.", color = muted)
                    }
                }
            } else {
                listToShow.forEach { s ->
                    ServiceScoreRowWithIcon(
                        service = s.service,
                        score = s.score,
                        delta = s.delta
                    )
                }
            }

            Spacer(Modifier.height(110.dp))
        }
    }
}

@Composable
private fun ServiceFilterChips(
    tags: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    ink: Color,
    softPanel: Color,
    outlineSoft: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tags.forEach { tag ->
            val isSelected = tag == selected

            FilterChip(
                selected = isSelected,
                onClick = { onSelected(tag) },
                label = {
                    Text(
                        tag,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ink,
                    selectedLabelColor = Color.White,
                    containerColor = softPanel,
                    labelColor = ink
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = outlineSoft
                )
            )
        }
    }
}

@Composable
private fun BannerWithOverviewCard(
    overall: Int,
    delta: Int,
    ink: Color,
    paper: Color,
    muted: Color,
    softPanel: Color,
    outlineSoft: Color
) {
    val bannerHeight = 170.dp
    val overlap = 44.dp

    Box(modifier = Modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(R.drawable.banner_dashboard),
            contentDescription = "Dashboard Banner",
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .clip(RoundedCornerShape(26.dp)),
            contentScale = ContentScale.Crop
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = bannerHeight - overlap)
                .shadow(14.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = paper),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Overview", fontWeight = FontWeight.SemiBold)
                        Text("Overall Satisfaction", color = muted)
                    }

                    AssistChip(
                        onClick = { },
                        label = { Text("This week") },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = softPanel,
                            labelColor = ink
                        ),
                        border = AssistChipDefaults.assistChipBorder(
                            enabled = true,
                            borderColor = outlineSoft
                        )
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$overall",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = ink
                    )
                    Spacer(Modifier.width(10.dp))
                    val sign = if (delta >= 0) "+" else "–"
                    Text(
                        text = "$sign${abs(delta)} pts",
                        color = ink.copy(alpha = 0.7f),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                LinearProgressIndicator(
                    progress = (overall.coerceIn(0, 100) / 100f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = ink,
                    trackColor = ink.copy(alpha = 0.12f)
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))
}

@Composable
private fun WeekBars(bars: List<WeekBar>) {
    val max = (bars.maxOfOrNull { it.value } ?: 100).coerceAtLeast(1)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { b ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                val h = (b.value.toFloat() / max.toFloat()).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((120 * h).dp.coerceAtLeast(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
                )
                Spacer(Modifier.height(8.dp))
                Text(b.dayLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

/**
 * ✅ Row Top Service dengan ICON dari drawable.
 * ✅ FIX: icon ikut warna theme (dark -> putih) pakai ColorFilter.tint(ink)
 */
@Composable
private fun ServiceScoreRowWithIcon(service: String, score: Int, delta: Int) {
    val ink = MaterialTheme.colorScheme.onSurface
    val paper = MaterialTheme.colorScheme.surface
    val muted = ink.copy(alpha = 0.65f)

    val iconRes = remember(service) { serviceIconRes(service) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = paper),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(Modifier.padding(14.dp)) {

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ink.copy(alpha = 0.06f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconRes != null) {
                            Image(
                                painter = painterResource(iconRes),
                                contentDescription = service,
                                modifier = Modifier.size(22.dp),
                                // ✅ ini kuncinya
                                colorFilter = ColorFilter.tint(ink)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.ImageNotSupported,
                                contentDescription = "No icon",
                                tint = ink.copy(alpha = 0.55f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))
                    Text(service, fontWeight = FontWeight.SemiBold)
                }

                val sign = if (delta >= 0) "+" else "–"
                Text("$sign${abs(delta)}", color = muted, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = (score.coerceIn(0, 100) / 100f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = ink,
                trackColor = ink.copy(alpha = 0.12f)
            )

            Spacer(Modifier.height(6.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text("$score", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun serviceIconRes(serviceName: String): Int? {
    val k = serviceName
        .trim()
        .lowercase()
        .replace("&", "and")
        .replace("-", " ")
        .replace("_", " ")
        .replace(Regex("\\s+"), " ")

    return when {
        k.contains("transport") -> R.drawable.public_transport
        k.contains("health") -> R.drawable.healthcare
        k.contains("road") -> R.drawable.road
        k.contains("waste") || k.contains("trash") || k.contains("garbage") -> R.drawable.waste_management
        k.contains("education") || k.contains("school") -> R.drawable.education
        k.contains("water") -> R.drawable.water
        k.contains("electric") -> R.drawable.electricity
        k.contains("internet") -> R.drawable.internet
        k.contains("public safety") || k.contains("safety") || k.contains("security") -> R.drawable.public_safety
        k.contains("administrative") || k.contains("administration") -> R.drawable.administrative
        k.contains("parks") || k.contains("park") -> R.drawable.park
        k.contains("housing") || k.contains("house") -> R.drawable.housing
        k.contains("licensing") || k.contains("license") || k.contains("permit") -> R.drawable.licensing
        k.contains("emergency") -> R.drawable.emergency
        else -> null
    }
}
