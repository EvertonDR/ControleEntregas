package br.com.erdelivery.app.feature.entregas.aberto

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.erdelivery.app.core.di.AppViewModelProvider
import br.com.erdelivery.app.core.ui.component.EntregaCard
import br.com.erdelivery.app.core.ui.model.EntregaDisplay

@Composable
fun EmAbertoScreen(
    onShowMessage: (String) -> Unit,
    viewModel: EmAbertoViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val filtro by viewModel.filtroData.collectAsState()
    var showBackupMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var entregaToDelete by remember { mutableStateOf<EntregaDisplay?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let { viewModel.importarBackup(it) }
        }
    )

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            onShowMessage(message)
        }
    }

    if (showDeleteDialog && entregaToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Apagar Entrega") },
            text = { Text("Tem certeza?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteEntrega(entregaToDelete!!.originalEntrega)
                    showDeleteDialog = false
                }) { Text("Sim") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Não") }
            }
        )
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = filtro ?: "Total em Aberto",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "R$ ${String.format("%.2f", uiState.total)}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box {
                IconButton(onClick = { showBackupMenu = true }) {
                    Icon(Icons.Default.Download, contentDescription = "Opções de Backup")
                }
                DropdownMenu(
                    expanded = showBackupMenu,
                    onDismissRequest = { showBackupMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Salvar Backup") },
                        onClick = {
                            viewModel.exportarBackupTotal()
                            showBackupMenu = false
                        },
                        leadingIcon = { Icon(Icons.Default.Save, null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Importar Backup") },
                        onClick = {
                            importLauncher.launch(arrayOf("application/json"))
                            showBackupMenu = false
                        },
                        leadingIcon = { Icon(Icons.Default.Upload, null) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (uiState.entregas.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Vazio") }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.entregas, key = { it.id }) { item ->
                    EntregaCard(
                        item = item,
                        onPagoChange = { viewModel.togglePagoStatus(it.originalEntrega) },
                        onRealizadaChange = { viewModel.toggleRealizadaStatus(it.originalEntrega) },
                        onDelete = {
                            entregaToDelete = it
                            showDeleteDialog = true
                        },
                        showClienteName = true
                    )
                }
            }
        }
    }
}
