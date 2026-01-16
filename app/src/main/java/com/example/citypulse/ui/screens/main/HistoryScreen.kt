package com.example.citypulse.ui.screens.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.citypulse.R
import com.example.citypulse.ui.components.AppScaffold
import com.example.citypulse.ui.components.EmptyStateCard
import com.example.citypulse.ui.components.TagChip
import com.example.citypulse.ui.components.WrapFlowRow
import com.example.citypulse.ui.navigation.Routes
import com.example.citypulse.viewmodel.SurveyViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HistoryScreen(nav: NavHostController, uid: String) {
    val vm = remember { SurveyViewModel() }
    val state by vm.state.collectAsState()

    var query by remember { mutableStateOf("") }

    // ✅ kalender selector (1..31)
    val calNow = remember { Calendar.getInstance().apply { timeInMillis = System.currentTimeMillis() } }
    var selectedDay by remember { mutableStateOf(calNow.get(Calendar.DAY_OF_MONTH)) }
    val selectedMonth by remember { mutableStateOf(calNow.get(Calendar.MONTH)) } // 0..11
    val selectedYear by remember { mutableStateOf(calNow.get(Calendar.YEAR)) }

    // ✅ REALTIME: subscribe listener
    LaunchedEffect(uid) {
        if (uid.isNotBlank()) vm.observe(uid)
    }

    val df = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    val dayDf = remember { SimpleDateFormat("EEE", Locale.getDefault()) } // Mon/Tue...

    // days in current month
    val daysInMonth = remember(selectedMonth, selectedYear) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    // ✅ filter by selected date + search
    val filtered by remember(state.items, query, selectedDay, selectedMonth, selectedYear) {
        derivedStateOf {
            val q = query.trim().lowercase()
            state.items
                .filter { it.createdAtMillis != 0L }
                .filter { sameDay(it.createdAtMillis, selectedDay, selectedMonth, selectedYear) }
                .filter { s ->
                    if (q.isBlank()) true
                    else s.service.lowercase().contains(q) ||
                            s.region.lowercase().contains(q) ||
                            s.tags.any { t -> t.lowercase().contains(q) }
                }
        }
    }

    val pullState = rememberPullRefreshState(
        refreshing = state.loading,
        onRefresh = { if (uid.isNotBlank()) vm.observe(uid) }
    )

    AppScaffold(
        title = "Survey History",
        subtitle = "Your past submissions",
        bottomBar = { MainBottomBar(nav) }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 18.dp)
                .padding(top = 8.dp) // ✅ lebih nempel ke header
                .fillMaxSize()
                .pullRefresh(pullState)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                // ✅ Banner paling atas
                Image(
                    painter = painterResource(R.drawable.history_banner),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .shadow(6.dp, RoundedCornerShape(22.dp)),
                    contentScale = ContentScale.Crop
                )

                // ✅ Date row (1..31) - rapi & simetris
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items((1..31).toList()) { day ->
                        val enabled = day <= daysInMonth
                        val isSelected = day == selectedDay

                        val dayLabel = remember(day, selectedMonth, selectedYear, enabled) {
                            if (!enabled) ""
                            else {
                                val c = Calendar.getInstance().apply {
                                    set(Calendar.YEAR, selectedYear)
                                    set(Calendar.MONTH, selectedMonth)
                                    set(Calendar.DAY_OF_MONTH, day)
                                }
                                dayDf.format(c.time)
                            }
                        }

                        val container =
                            if (!enabled) MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)
                            else if (isSelected) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)

                        val textColor =
                            if (!enabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                            else if (isSelected) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)

                        val circleBg =
                            if (!enabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                            else if (isSelected) MaterialTheme.colorScheme.surface.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

                        val dayModifier = Modifier
                            .width(74.dp)
                            .height(92.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(container)
                            .then(if (enabled) Modifier.clickable { selectedDay = day } else Modifier)
                            .padding(vertical = 10.dp)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = dayModifier
                        ) {
                            Text(
                                text = if (enabled) dayLabel else "",
                                color = textColor,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(circleBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$day",
                                    color = if (!enabled) textColor
                                    else if (isSelected) MaterialTheme.colorScheme.surface
                                    else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // ✅ Search
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                        )
                    },
                    placeholder = { Text("Search service, region, tag...") }
                )

                if (state.error != null) {
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                }

                if (!state.loading && filtered.isEmpty()) {
                    EmptyStateCard(
                        title = "No surveys on this date",
                        desc = "Try selecting another date or submit a new survey.",
                        actionText = "Submit Survey",
                        onAction = { nav.navigate(Routes.SUBMIT_SURVEY) },
                        containerColor = MaterialTheme.colorScheme.onSurface,
                        titleColor = MaterialTheme.colorScheme.surface,
                        descColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                        actionContainerColor = MaterialTheme.colorScheme.surface,
                        actionContentColor = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(110.dp))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filtered) { item ->
                            HistoryCard(
                                service = item.service,
                                region = item.region,
                                rating = item.rating,
                                tags = item.tags,
                                createdAtMillis = item.createdAtMillis,
                                df = df
                            )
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

@Composable
private fun HistoryCard(
    service: String,
    region: String,
    rating: Int,
    tags: List<String>,
    createdAtMillis: Long,
    df: SimpleDateFormat
) {
    val iconRes = serviceIconRes(service)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column {
                        Text(service, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            region,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                // stars (1..5)
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    val r = rating.coerceIn(0, 5)
                    repeat(5) { i ->
                        val filled = i < r
                        Icon(
                            painter = painterResource(
                                if (filled) R.drawable.ic_star_filled else R.drawable.ic_star_outline
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (filled) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                        )
                    }
                }
            }

            val showTags = tags.take(6)
            if (showTags.isNotEmpty()) {
                WrapFlowRow(itemsCount = showTags.size, maxItemsPerRow = 3) { i ->
                    TagChip(showTags[i])
                }
            }

            // ✅ tanggal (tanpa icon calendar)
            val dateText = if (createdAtMillis == 0L) "-" else df.format(Date(createdAtMillis))
            Text(
                dateText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
            )
        }
    }
}

private fun sameDay(millis: Long, day: Int, month0: Int, year: Int): Boolean {
    if (millis == 0L) return false
    val c = Calendar.getInstance().apply { timeInMillis = millis }
    return c.get(Calendar.DAY_OF_MONTH) == day &&
            c.get(Calendar.MONTH) == month0 &&
            c.get(Calendar.YEAR) == year
}

private fun serviceIconRes(service: String): Int {
    val key = service.trim().lowercase()
    return when (key) {
        "transport", "public transport" -> R.drawable.public_transport
        "healthcare" -> R.drawable.healthcare
        "road", "road maintenance" -> R.drawable.road
        "waste", "waste management" -> R.drawable.waste_management
        "education" -> R.drawable.education
        "water suppply", "water supply", "water" -> R.drawable.water
        "electricity" -> R.drawable.electricity
        "internet" -> R.drawable.internet
        "public safety" -> R.drawable.public_safety
        "administrative" -> R.drawable.administrative
        "parks" -> R.drawable.park
        "housing" -> R.drawable.housing
        "licensing" -> R.drawable.licensing
        "emergency" -> R.drawable.emergency
        else -> R.drawable.all_services
    }
}
