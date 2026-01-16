package com.example.citypulse.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ListRowItem(
    leading: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { if (subtitle != null) Text(subtitle) },
        leadingContent = leading,
        trailingContent = trailing,
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it else it }
    )
    Divider(Modifier.padding(horizontal = 16.dp), thickness = 0.6.dp)
}
