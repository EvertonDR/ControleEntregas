package br.com.erdelivery.app.feature.entregas.pagas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.erdelivery.app.core.di.AppViewModelProvider
import br.com.erdelivery.app.core.ui.component.EntregaCard
import br.com.erdelivery.app.core.ui.component.Header
import br.com.erdelivery.app.core.ui.model.EntregaDisplay

@Composable
fun PagasScreen(
    onNavigateToCaixa: () -> Unit,
    viewModel: PagasViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val filtroData by viewModel.filtroData.collectAsState()
    var isExpanded by remember { mutableStateOf(false) }
    var showAddCustoDialog by remember { mutableStateOf(false) }

    if (showAddCustoDialog) {
        AddCustoDialog(
            onDismissRequest = { showAddCustoDialog = false },
            onConfirm = { novoCusto ->
                viewModel.inserirCusto(novoCusto.nome, novoCusto.valor)
                showAddCustoDialog = false
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isExpanded) {
                    FloatingActionButton(
                        onClick = {
                            onNavigateToCaixa()
                            isExpanded = false
                        }
                    ) {
                        Icon(Icons.Default.Money, "Caixa")
                    }
                    FloatingActionButton(
                        onClick = {
                            showAddCustoDialog = true
                            isExpanded = false
                        }
                    ) {
                        Icon(Icons.Default.MoneyOff, "Adicionar Custo")
                    }
                }
                FloatingActionButton(onClick = { isExpanded = !isExpanded }) {
                    Icon(
                        if (isExpanded) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = if (isExpanded) "Fechar" else "Adicionar"
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            Header(
                defaultTitle = "Total Recebido",
                total = uiState.totalPago,
                filtro = filtroData,
                onFilterClick = { viewModel.setFiltroData(it) },
                onClearFilter = { viewModel.setFiltroData(null) },
                onBackupClick = null,
                showFilterActions = false
            )
            Spacer(modifier = Modifier.padding(8.dp))

            if (uiState.entregasPagasPorCliente.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Nenhuma entrega paga encontrada")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.entregasPagasPorCliente.forEach { (clienteNome, entregas) ->
                        item {
                            ClientePagasSection(
                                clienteNome = clienteNome,
                                entregas = entregas,
                                onPagoChange = { viewModel.togglePagoStatus(it.originalEntrega) },
                                onRealizadaChange = { viewModel.toggleRealizadaStatus(it.originalEntrega) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCustoDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (CustoTemp) -> Unit
) {
    var nome by rememberSaveable { mutableStateOf("") }
    var valor by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Adicionar Novo Custo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Nome do custo") }
                )
                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it },
                    label = { Text("Valor do custo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val valorDouble = valor.toDoubleOrNull()
                    if (nome.isNotBlank() && valorDouble != null) {
                        onConfirm(CustoTemp(nome, valorDouble))
                    }
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text("Cancelar")
            }
        }
    )
}

private data class CustoTemp(val nome: String, val valor: Double)

@Composable
private fun ClientePagasSection(
    clienteNome: String,
    entregas: List<EntregaDisplay>,
    onPagoChange: (EntregaDisplay) -> Unit,
    onRealizadaChange: (EntregaDisplay) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$clienteNome (${entregas.size})",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Recolher" else "Expandir"
            )
        }

        if (expanded) {
            Column(
                modifier = Modifier.padding(start = 16.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                entregas.forEach { entrega ->
                    EntregaCard(
                        item = entrega,
                        onPagoChange = onPagoChange,
                        onRealizadaChange = onRealizadaChange
                    )
                }
            }
        }
    }
}
