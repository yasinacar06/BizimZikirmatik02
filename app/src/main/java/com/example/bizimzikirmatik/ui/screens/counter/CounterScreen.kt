package com.example.bizimzikirmatik.ui.screens.counter

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bizimzikirmatik.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterScreen(
    zikirId: Int,
    onNavigateBack: () -> Unit,
    viewModel: CounterViewModel = hiltViewModel()
) {
    val zikir by viewModel.zikir.collectAsState()
    val isVibrationEnabled by viewModel.isVibrationEnabled.collectAsState(initial = true)
    val context = LocalContext.current
    var showEditTargetDialog by remember { mutableStateOf(false) }
    var showManualAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(zikirId) {
        viewModel.loadZikir(zikirId)
    }

    // Handle system back button to save history
    BackHandler {
        viewModel.saveSessionToHistory()
        onNavigateBack()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(zikir?.name ?: "", color = MaterialTheme.colorScheme.onBackground) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.saveSessionToHistory()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                actions = {
                    IconButton(onClick = { showManualAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Toplu Ekle", tint = PrimaryGreen)
                    }
                    IconButton(onClick = { showEditTargetDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Hedef Düzenle", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(onClick = { viewModel.reset() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sıfırla", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // İlerleme Çubuğu
            val progress = zikir?.let { (it.count.toFloat() / it.target.toFloat()).coerceIn(0f, 1f) } ?: 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimaryGreen,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            
            Text(
                text = "${zikir?.count ?: 0} / ${zikir?.target ?: 0}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.weight(1f))
            
            // Büyük Dokun Butonu
            Surface(
                onClick = {
                    viewModel.increment()
                    if (isVibrationEnabled) {
                        vibrate(context)
                    }
                },
                color = PrimaryGreen,
                shape = CircleShape,
                modifier = Modifier.size(250.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = (zikir?.count ?: 0).toString(),
                            color = Color.Black,
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "DOKUN",
                            color = Color.Black.copy(alpha = 0.7f),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Zikri Sil Butonu (En Altta)
            TextButton(
                onClick = {
                    viewModel.deleteZikir()
                    onNavigateBack()
                },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("BU ZİKRİ SİL")
            }
        }

        if (showEditTargetDialog) {
            var newTarget by remember { mutableStateOf(zikir?.target?.toString() ?: "99") }
            AlertDialog(
                onDismissRequest = { showEditTargetDialog = false },
                title = { Text("Hedefi Güncelle") },
                text = {
                    TextField(
                        value = newTarget,
                        onValueChange = { newTarget = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Yeni Hedef") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.updateTarget(newTarget.toIntOrNull() ?: 0)
                        showEditTargetDialog = false
                    }) {
                        Text("Güncelle", color = PrimaryGreen)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditTargetDialog = false }) {
                        Text("İptal")
                    }
                }
            )
        }

        if (showManualAddDialog) {
            var addAmount by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showManualAddDialog = false },
                title = { Text("Zikir Ekle") },
                text = {
                    Column {
                        Text("Mevcut zikre ne kadar eklemek istersiniz?", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = addAmount,
                            onValueChange = { if (it.all { char -> char.isDigit() }) addAmount = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            label = { Text("Eklenecek Miktar") },
                            placeholder = { Text("Örn: 250") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val amount = addAmount.toIntOrNull() ?: 0
                        if (amount > 0) {
                            viewModel.addManualCount(amount)
                        }
                        showManualAddDialog = false
                    }) {
                        Text("Ekle", color = PrimaryGreen)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showManualAddDialog = false }) {
                        Text("İptal")
                    }
                }
            )
        }
    }
}

private fun vibrate(context: Context) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(50)
    }
}
