package com.example.bizimzikirmatik.ui.screens.quran

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bizimzikirmatik.ui.theme.*
import com.example.bizimzikirmatik.ui.components.ZikirBottomNavigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToZikirler: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToSocial: () -> Unit,
    viewModel: QuranViewModel = hiltViewModel()
) {
    val hatimCount by viewModel.hatimCount.collectAsState()
    val cuzCounts = viewModel.cuzCounts

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Kur'an-ı Kerim Cüz Takibi", color = MaterialTheme.colorScheme.onBackground) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            ZikirBottomNavigation(
                currentRoute = "quran",
                onHomeClick = onNavigateToHome,
                onZikirlerClick = onNavigateToZikirler,
                onQuranClick = { },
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
                .padding(16.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Toplam Hatim Sayısı", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.decrementHatim() }) {
                            Icon(Icons.Default.Remove, contentDescription = null, tint = PrimaryGreen)
                        }
                        Text(hatimCount.toString(), color = MaterialTheme.colorScheme.onSurface, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { viewModel.incrementHatim() }) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryGreen)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(30) { index ->
                    CuzItem(
                        number = index + 1,
                        count = cuzCounts[index],
                        onIncrement = { viewModel.incrementCuz(index) },
                        onDecrement = { viewModel.decrementCuz(index) }
                    )
                }
            }
        }
    }
}

@Composable
fun CuzItem(number: Int, count: Int, onIncrement: () -> Unit, onDecrement: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$number. Cüz", color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrement) { 
                    Icon(Icons.Default.Remove, contentDescription = null, tint = PrimaryGreen) 
                }
                Text(count.toString(), color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 8.dp))
                IconButton(onClick = onIncrement) { 
                    Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryGreen)
                }
            }
        }
    }
}
