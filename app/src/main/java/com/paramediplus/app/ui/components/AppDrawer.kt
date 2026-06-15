package com.paramediplus.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paramediplus.app.ui.theme.Primary
import com.paramediplus.app.ui.theme.PrimaryDark
import com.paramediplus.app.ui.theme.SurfaceTint

data class DrawerItem(val id: String, val label: String)

@Composable
fun AppDrawerContent(items: List<DrawerItem>, onItem: (String) -> Unit, onClose: () -> Unit) {
    Column(Modifier.fillMaxHeight().width(280.dp).background(SurfaceTint)) {
        Box(Modifier.fillMaxWidth().background(Primary).padding(24.dp)) {
            Column {
                Text("Paramedi Plus", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Text("Medical learning", color = MaterialTheme.colorScheme.onPrimary.copy(0.85f), style = MaterialTheme.typography.bodySmall)
            }
        }
        items.forEach { item ->
            NavigationDrawerItem(
                label = { Text(item.label) },
                selected = false,
                onClick = { onItem(item.id); onClose() },
                modifier = Modifier.padding(horizontal = 12.dp),
                colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = PrimaryDark.copy(0.15f))
            )
        }
    }
}
