package com.example.bizimzikirmatik.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bizimzikirmatik.ui.theme.PrimaryGreen

@Composable
fun ZikirBottomNavigation(
    currentRoute: String,
    onHomeClick: () -> Unit,
    onZikirlerClick: () -> Unit,
    onQuranClick: () -> Unit,
    onReportsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSocialClick: () -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        BottomNavItem(
            selected = currentRoute == "home",
            onClick = onHomeClick,
            icon = Icons.Default.Home,
            label = "Ana Sayfa"
        )
        BottomNavItem(
            selected = currentRoute == "zikirler",
            onClick = onZikirlerClick,
            icon = Icons.AutoMirrored.Filled.ListAlt,
            label = "Zikirler"
        )
        BottomNavItem(
            selected = currentRoute == "quran",
            onClick = onQuranClick,
            icon = Icons.AutoMirrored.Filled.MenuBook,
            label = "Kur'an"
        )
        BottomNavItem(
            selected = currentRoute == "social",
            onClick = onSocialClick,
            icon = Icons.Default.People,
            label = "Sosyal"
        )
        BottomNavItem(
            selected = currentRoute == "reports",
            onClick = onReportsClick,
            icon = Icons.Default.BarChart,
            label = "Raporlar"
        )
        BottomNavItem(
            selected = currentRoute == "settings",
            onClick = onSettingsClick,
            icon = Icons.Default.Settings,
            label = "Ayarlar"
        )
    }
}

@Composable
fun RowScope.BottomNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label, fontSize = 10.sp) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = PrimaryGreen,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedTextColor = PrimaryGreen,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            indicatorColor = MaterialTheme.colorScheme.secondaryContainer
        )
    )
}
