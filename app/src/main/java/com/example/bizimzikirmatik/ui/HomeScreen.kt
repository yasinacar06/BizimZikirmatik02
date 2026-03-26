package com.example.bizimzikirmatik.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bizimzikirmatik.data.Zikir

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ZikirViewModel,
    onNavigateToDetail: (Int) -> Unit
) {
    val zikirler by viewModel.allZikirler.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Bizim Zikirmatik") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Zikir Ekle")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (zikirler.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Henüz zikir eklenmedi. + butonuna basarak ekle!")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(zikirler) { zikir ->
                        ZikirItem(
                            zikir = zikir,
                            onIncrement = { viewModel.incrementCount(zikir) },
                            onReset = { viewModel.resetCount(zikir) },
                            onDelete = { viewModel.deleteZikir(zikir) },
                            onClick = { onNavigateToDetail(zikir.id) }
                        )
                    }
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
fun ZikirItem(
    zikir: Zikir,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = zikir.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color.Red)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "${zikir.count} / ${if (zikir.target > 0) zikir.target else "∞"}",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                OutlinedButton(onClick = onReset) {
                    Icon(Icons.Default.Refresh, contentDescription = "Sıfırla")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sıfırla")
                }
                
                Button(
                    onClick = onIncrement,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("ZİKİR ÇEK", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AddZikirDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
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
                    label = { Text("Zikir Adı") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("Hedef Sayı (Opsiyonel)") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, target.toIntOrNull() ?: 0) }) {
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
