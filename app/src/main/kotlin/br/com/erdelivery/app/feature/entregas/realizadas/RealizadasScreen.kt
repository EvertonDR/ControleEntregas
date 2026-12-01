package br.com.erdelivery.app.feature.entregas.realizadas

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.erdelivery.app.core.di.AppViewModelProvider
import br.com.erdelivery.app.core.ui.component.EntregaCard
import br.com.erdelivery.app.core.ui.component.Header
import br.com.erdelivery.app.core.ui.model.EntregaDisplay

@Composable
fun RealizadasScreen(
    onShowMessage: (String) -> Unit,
    viewModel: RealizadasViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val filtroData by viewModel.filtroData.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            onShowMessage(message)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Header(
            defaultTitle = "Total Realizadas",
            total = uiState.totalRealizadas,
            filtro = filtroData,
            onFilterClick = { viewModel.setFiltroData(it) },
            onClearFilter = { viewModel.setFiltroData(null) },
            showFilterActions = false
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.entregasPorCliente.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Nenhuma entrega realizada encontrada")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.entregasPorCliente.forEach { (clienteNome, entregas) ->
                    item {
                        ClienteRealizadasSection(
                            clienteNome = clienteNome,
                            entregas = entregas,
                            onDownloadClick = { viewModel.exportarResumoCliente(clienteNome) },
                            onPagoChange = { viewModel.togglePagoStatus(it.originalEntrega) },
                            onRealizadaChange = { viewModel.toggleRealizadaStatus(it.originalEntrega) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClienteRealizadasSection(
    clienteNome: String,
    entregas: List<EntregaDisplay>,
    onDownloadClick: () -> Unit,
    onPagoChange: (EntregaDisplay) -> Unit,
    onRealizadaChange: (EntregaDisplay) -> Unit
) {
    var isClienteExpanded by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isClienteExpanded = !isClienteExpanded }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$clienteNome (${entregas.size})",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge
            )
            IconButton(onClick = onDownloadClick) {
                Icon(Icons.Default.Download, contentDescription = "Baixar Resumo")
            }
            Icon(
                imageVector = if (isClienteExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isClienteExpanded) "Recolher" else "Expandir"
            )
        }

        if (isClienteExpanded) {
            val (entregasPagas, entregasNaoPagas) = entregas.partition { it.pago }

            Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp)) {
                EntregasSubSection(
                    title = "Pagas (${entregasPagas.size})",
                    entregas = entregasPagas,
                    onPagoChange = onPagoChange,
                    onRealizadaChange = onRealizadaChange
                )
                EntregasSubSection(
                    title = "Não Pagas (${entregasNaoPagas.size})",
                    entregas = entregasNaoPagas,
                    onPagoChange = onPagoChange,
                    onRealizadaChange = onRealizadaChange
                )
            }
        }
    }
}

@Composable
private fun EntregasSubSection(
    title: String,
    entregas: List<EntregaDisplay>,
    onPagoChange: (EntregaDisplay) -> Unit,
    onRealizadaChange: (EntregaDisplay) -> Unit
) {
    var isSubSectionExpanded by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isSubSectionExpanded = !isSubSectionExpanded }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium
            )
            Icon(
                imageVector = if (isSubSectionExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isSubSectionExpanded) "Recolher" else "Expandir"
            )
        }

        if (isSubSectionExpanded) {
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
