package com.example.bizimzikirmatik.ui.screens.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.bizimzikirmatik.data.Zikir
import com.example.bizimzikirmatik.ui.theme.PrimaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToProfile: (String) -> Unit,
    onNavigateToCounter: (Int) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToSocial: () -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val zikirler by viewModel.zikirler.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Bizim Zikirmatik", color = MaterialTheme.colorScheme.onBackground) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Zikir Ekle", tint = PrimaryGreen)
                    }
                }
            )
        },
        bottomBar = {
            ZikirBottomNavigation(
                currentRoute = "zikirler",
                onHomeClick = onNavigateToHome,
                onZikirlerClick = { },
                onQuranClick = onNavigateToQuran,
                onReportsClick = onNavigateToReports,
                onSettingsClick = onNavigateToSettings,
                onSocialClick = onNavigateToSocial
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(zikirler) { zikir ->
                    ZikirCard(
                        zikir = zikir,
                        onClick = { onNavigateToCounter(zikir.id) }
                    )
                }
            }
        }

        if (showAddDialog) {
            AddZikirDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, target ->
                    viewModel.addZikir(name, target)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun ZikirCard(zikir: Zikir, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = zikir.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LinearProgressIndicator(
                progress = { if (zikir.target > 0) zikir.count.toFloat() / zikir.target else 0f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = PrimaryGreen,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${zikir.count} / ${zikir.target}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "%${if (zikir.target > 0) (zikir.count * 100 / zikir.target) else 0}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
            }
        }
    }
}

@Composable
fun AddZikirDialog(onDismiss: () -> Unit, onConfirm: (String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Zikir Ekle") },
        text = {
            Column {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Zikir Adı") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("Hedef Sayı") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, target.toIntOrNull() ?: 0) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Ekle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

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
            icon = Icons.Outlined.Home,
            label = "Ana Sayfa"
        )
        BottomNavItem(
            selected = currentRoute == "zikirler",
            onClick = onZikirlerClick,
            icon = Icons.Outlined.ListAlt,
            label = "Zikirler"
        )
        BottomNavItem(
            selected = currentRoute == "quran",
            onClick = onQuranClick,
            icon = Icons.Default.MenuBook,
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
