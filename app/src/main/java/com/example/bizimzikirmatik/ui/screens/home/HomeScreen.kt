package com.example.bizimzikirmatik.ui.screens.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bizimzikirmatik.ui.components.ZikirBottomNavigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToZikirler: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToSocial: () -> Unit,
    onNavigateToAuth: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val prayerTimes by viewModel.prayerTimes.collectAsState()
    val userPrayers by viewModel.userPrayers.collectAsState()
    val currentLocationName by viewModel.currentLocationName.collectAsState()
    
    var showPrayerDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            // Re-fetch location if permission granted
            // Note: In a real app, you might want to call a refresh function in ViewModel
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    Scaffold(
        containerColor = Color(0xFF1B3D46),
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Bizim Zikirmatik", 
                        color = Color.White, 
                        fontSize = 20.sp, 
                        fontWeight = FontWeight.Bold 
                    ) 
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            ZikirBottomNavigation(
                currentRoute = "home",
                onHomeClick = { },
                onZikirlerClick = onNavigateToZikirler,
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
                .padding(horizontal = 16.dp)
        ) {
            // Location
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text("Konum", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                    Text(currentLocationName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Next Prayer Countdown
            prayerTimes?.let { times ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(times.nextPrayerName, color = Color.White, fontSize = 20.sp)
                        }
                        Text(times.remainingTime, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Prayer Times Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PrayerTimeItem("İmsak", times.imsak, false)
                    PrayerTimeItem("Öğle", times.ogle, true)
                    PrayerTimeItem("İkindi", times.ikindi, false)
                    PrayerTimeItem("Akşam", times.aksam, false)
                    PrayerTimeItem("Yatsı", times.yatsi, false)
                }
            } ?: Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // User Prayers Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dualar", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Surface(
                    color = Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(16.dp),
                    onClick = { showPrayerDialog = true }
                ) {
                    Text("+ Dua Gönder", color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Display latest 5 prayers from Firebase
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(userPrayers) { prayer ->
                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(prayer.userName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(prayer.content, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    if (showPrayerDialog) {
        var prayerText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPrayerDialog = false },
            title = { Text("Duanızı Yazın") },
            text = {
                TextField(
                    value = prayerText,
                    onValueChange = { prayerText = it },
                    placeholder = { Text("Buraya yazın...") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (prayerText.isNotBlank()) {
                        viewModel.sendPrayer(prayerText)
                        showPrayerDialog = false
                    }
                }) {
                    Text("Gönder")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrayerDialog = false }) {
                    Text("İptal")
                }
            }
        )
    }
}

@Composable
fun PrayerTimeItem(label: String, time: String, isCurrent: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = if (isCurrent) Color(0xFF2D6A6D) else Color.White.copy(alpha = 0.15f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(label, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            color = if (isCurrent) Color.White else Color.Black.copy(alpha = 0.3f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                time, 
                color = if (isCurrent) Color.Black else Color.White, 
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
