package com.example.bizimzikirmatik.ui.screens.settings

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bizimzikirmatik.BuildConfig
import com.example.bizimzikirmatik.ui.theme.*
import com.example.bizimzikirmatik.ui.components.ZikirBottomNavigation
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToZikirler: () -> Unit,
    onNavigateToSocial: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val isVibrationEnabled by viewModel.isVibrationEnabled.collectAsState()
    val isUserLoggedIn = viewModel.isUserLoggedIn()
    val context = LocalContext.current
    
    var showWebView by remember { mutableStateOf(false) }

    if (showWebView) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Ehli Sünnet Yolu Blog") },
                    navigationIcon = {
                        IconButton(onClick = { showWebView = false }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                        }
                    }
                )
            }
        ) { padding ->
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        webViewClient = WebViewClient()
                        settings.javaScriptEnabled = true
                        loadUrl("https://esyolu.blogspot.com/")
                    }
                },
                modifier = Modifier.padding(padding).fillMaxSize()
            )
        }
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Text("Ayarlar", color = MaterialTheme.colorScheme.onBackground) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            },
            bottomBar = {
                ZikirBottomNavigation(
                    currentRoute = "settings",
                    onHomeClick = onNavigateToHome,
                    onZikirlerClick = onNavigateToZikirler,
                    onQuranClick = onNavigateToQuran,
                    onReportsClick = onNavigateToReports,
                    onSettingsClick = { },
                    onSocialClick = onNavigateToSocial
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Karanlık Tema", color = MaterialTheme.colorScheme.onBackground)
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.setDarkMode(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryGreen)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Titreşim", color = MaterialTheme.colorScheme.onBackground)
                    Switch(
                        checked = isVibrationEnabled,
                        onCheckedChange = { viewModel.setVibrationEnabled(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryGreen)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))

                // Blog Butonu
                Button(
                    onClick = { showWebView = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A6D)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Language, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ehli Sünnet Yolu Blog")
                }

                Spacer(modifier = Modifier.weight(1f))

                // Güncelleme Kontrol Butonu
                Button(
                    onClick = {
                        val remoteConfig = FirebaseRemoteConfig.getInstance()
                        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val latestVersion = remoteConfig.getLong("latest_version_code")
                                val currentVersion = BuildConfig.VERSION_CODE
                                
                                if (latestVersion > currentVersion) {
                                    val updateUrl = remoteConfig.getString("update_url")
                                    // Google Drive linkini tarayıcıda açmak en güvenlisidir
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl))
                                    context.startActivity(intent)
                                    Toast.makeText(context, "Yeni güncelleme bulundu!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Uygulama güncel.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "Kontrol edilemedi.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen.copy(alpha = 0.8f))
                ) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Güncellemeleri Denetle")
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!isUserLoggedIn) {
                    Button(
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Bilgilerimi Paylaş (Giriş Yap)")
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.logout()
                            onLogout()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Çıkış Yap")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "YACAR V02",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}
