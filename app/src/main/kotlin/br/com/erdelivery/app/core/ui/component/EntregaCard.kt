package br.com.erdelivery.app.core.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.erdelivery.app.core.ui.model.EntregaDisplay

@Composable
fun EntregaCard(
    item: EntregaDisplay,
    onPagoChange: (EntregaDisplay) -> Unit,
    onRealizadaChange: (EntregaDisplay) -> Unit,
    onDelete: ((EntregaDisplay) -> Unit)? = null,
    showClienteName: Boolean = false
) {
    var showPagoDialog by remember { mutableStateOf(false) }
    var showRealDialog by remember { mutableStateOf(false) }

    if (showPagoDialog) {
        AlertDialog(
            onDismissRequest = { showPagoDialog = false },
            title = { Text("Confirmar Pagamento") },
            text = { Text("Deseja alterar o status de pagamento desta entrega?") },
            confirmButton = {
                Button(onClick = { onPagoChange(item); showPagoDialog = false }) { Text("Sim") }
            },
            dismissButton = {
                TextButton(onClick = { showPagoDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showRealDialog) {
        AlertDialog(
            onDismissRequest = { showRealDialog = false },
            title = { Text("Confirmar Realização") },
            text = { Text("Deseja alterar o status de realização desta entrega?") },
            confirmButton = {
                Button(onClick = { onRealizadaChange(item); showRealDialog = false }) { Text("Sim") }
            },
            dismissButton = {
                TextButton(onClick = { showRealDialog = false }) { Text("Cancelar") }
            }
        )
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = item.pago, onCheckedChange = { showPagoDialog = true })
                    Text("Paga", fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = item.realizada, onCheckedChange = { showRealDialog = true })
                    Text("Realizada", fontSize = 12.sp)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                if (showClienteName) {
                    Text(item.clienteNome, fontWeight = FontWeight.Bold)
                }
                Text("${item.bairroNome} - ${item.cidade}", fontSize = 14.sp)
                Text(if (showClienteName) item.data else "Data: ${item.data}", fontSize = 14.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                if (onDelete != null) {
                    IconButton(onClick = { onDelete(item) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Apagar entrega")
                    }
                }
                Text(
                    text = "R$ ${String.format("%.2f", item.valor)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
