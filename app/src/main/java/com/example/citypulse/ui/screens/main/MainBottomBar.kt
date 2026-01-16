package com.example.citypulse.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.citypulse.R
import com.example.citypulse.ui.navigation.Routes

private data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector? = null,
    val drawableRes: Int? = null
)

@Composable
fun MainBottomBar(nav: NavHostController) {
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val items = listOf(
        BottomItem(Routes.DASHBOARD, "Home", icon = Icons.Outlined.Home),
        BottomItem(Routes.HISTORY, "History", icon = Icons.Outlined.Assignment),

        // ✅ Complaints pakai drawable (sesuaikan nama drawable kamu)
        BottomItem(Routes.COMPLAINTS, "Complaints", drawableRes = R.drawable.complaintbar),

        BottomItem(Routes.PROFILE, "Profile", icon = Icons.Outlined.AccountCircle),
    )

    // ✅ Theme: dominan hitam + putih
    val barBg = Color(0xFF0E0E0E)
    val pillSelected = Color(0xFF2A2A2A)
    val textWhite = Color.White
    val textMuted = Color.White.copy(alpha = 0.72f)

    val barShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)

    // ✅ FAB behavior by route
    val fabRoute: String? = when (currentRoute) {
        Routes.PROFILE -> null
        Routes.COMPLAINTS -> Routes.NEW_COMPLAINT
        Routes.HISTORY, Routes.DASHBOARD -> Routes.SUBMIT_SURVEY
        else -> Routes.SUBMIT_SURVEY
    }

    Box(modifier = Modifier.fillMaxWidth()) {

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = barBg,
            shape = barShape,
            shadowElevation = 18.dp,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(WindowInsets.navigationBars.asPaddingValues())
            ) {
                Spacer(Modifier.height(10.dp))

                // ✅ Kalau FAB ada: buat “ruang” di tengah
                if (fabRoute != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // kiri: Home, History
                        items.take(2).forEach { item ->
                            val selected = currentRoute == item.route
                            BottomBarItem(
                                item = item,
                                selected = selected,
                                selectedBg = pillSelected,
                                iconColor = textWhite,
                                labelColor = if (selected) textWhite else textMuted,
                                onClick = {
                                    if (!selected) {
                                        nav.navigate(item.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                            popUpTo(nav.graph.startDestinationId) { saveState = true }
                                        }
                                    }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f)) // ruang tengah FAB

                        // kanan: Complaints, Profile
                        items.takeLast(2).forEach { item ->
                            val selected = currentRoute == item.route
                            BottomBarItem(
                                item = item,
                                selected = selected,
                                selectedBg = pillSelected,
                                iconColor = textWhite,
                                labelColor = if (selected) textWhite else textMuted,
                                onClick = {
                                    if (!selected) {
                                        nav.navigate(item.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                            popUpTo(nav.graph.startDestinationId) { saveState = true }
                                        }
                                    }
                                }
                            )
                        }
                    }
                } else {
                    // ✅ Kalau FAB HILANG (Profile): buat rapi sejajar (tanpa gap tengah)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items.forEach { item ->
                            val selected = currentRoute == item.route
                            BottomBarItem(
                                item = item,
                                selected = selected,
                                selectedBg = pillSelected,
                                iconColor = textWhite,
                                labelColor = if (selected) textWhite else textMuted,
                                onClick = {
                                    if (!selected) {
                                        nav.navigate(item.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                            popUpTo(nav.graph.startDestinationId) { saveState = true }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // ✅ FAB tengah: background transparan (opacity 0), nyatu dengan bar
        if (fabRoute != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-18).dp)
            ) {
                // “bump” tetap warna bar biar nyatu
                Surface(
                    modifier = Modifier.size(76.dp),
                    shape = CircleShape,
                    color = barBg,
                    shadowElevation = 12.dp,
                    tonalElevation = 0.dp
                ) {}

                FloatingActionButton(
                    onClick = { nav.navigate(fabRoute) },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(58.dp),
                    containerColor = Color.Transparent, // ✅ opacity 0
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        focusedElevation = 0.dp,
                        hoveredElevation = 0.dp
                    )
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add")
                }
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    item: BottomItem,
    selected: Boolean,
    selectedBg: Color,
    iconColor: Color,
    labelColor: Color,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) selectedBg else Color.Transparent)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            item.drawableRes != null -> {
                Icon(
                    painter = painterResource(item.drawableRes),
                    contentDescription = item.label,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            item.icon != null -> {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
