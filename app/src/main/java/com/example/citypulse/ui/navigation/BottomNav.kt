package com.example.citypulse.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomItems = listOf(
    BottomItem(Routes.DASHBOARD, "Home", Icons.Outlined.Home),
    BottomItem(Routes.HISTORY, "History", Icons.Outlined.ReceiptLong),
    BottomItem(Routes.COMPLAINTS, "Complaints", Icons.Outlined.Assignment),
    BottomItem(Routes.PROFILE, "Profile", Icons.Outlined.Person),
)
