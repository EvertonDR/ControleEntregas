package br.com.erdelivery.app.feature.entregas.naopagas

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.erdelivery.app.core.di.AppViewModelProvider
import br.com.erdelivery.app.core.ui.component.EntregaCard
import br.com.erdelivery.app.core.ui.model.EntregaDisplay

@Composable
fun NaoPagasScreen(
    onShowMessage: (String) -> Unit,
    viewModel: NaoPagasViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            onShowMessage(message)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Total a Receber", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("R$ ${String.format("%.2f", uiState.totalNaoPago)}", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.padding(8.dp))

        if (uiState.entregasNaoPagasPorCliente.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Nenhuma entrega não paga encontrada")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.entregasNaoPagasPorCliente.forEach { (clienteNome, entregas) ->
                    val subtotal = uiState.subtotalPorCliente[clienteNome] ?: 0.0
                    item {
                        ClienteNaoPagasSection(
                            clienteNome = clienteNome,
                            entregas = entregas,
                            subtotal = subtotal,
                            onDownloadClick = { viewModel.exportarNaoPagasCliente(clienteNome) },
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
private fun ClienteNaoPagasSection(
    clienteNome: String,
    entregas: List<EntregaDisplay>,
    subtotal: Double,
    onDownloadClick: () -> Unit,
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
                text = "$clienteNome (${entregas.size}) - R$ ${String.format("%.2f", subtotal)}",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge
            )
            IconButton(onClick = onDownloadClick) {
                Icon(Icons.Default.Download, contentDescription = "Baixar Relatório de Cobrança")
            }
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
