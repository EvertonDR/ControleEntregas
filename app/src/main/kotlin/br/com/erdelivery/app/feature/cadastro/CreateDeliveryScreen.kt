package br.com.erdelivery.app.feature.cadastro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.erdelivery.app.core.di.AppViewModelProvider
import br.com.erdelivery.app.core.ui.component.AppDropdown
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateDeliveryScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateDeliveryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val clientes by viewModel.clientes.collectAsState()
    val todosOsBairros by viewModel.bairros.collectAsState()
    val cidades = listOf("Bayeux", "João Pessoa", "Santa Rita")

    var selectedClienteId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedBairroId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedCidade by rememberSaveable { mutableStateOf<String?>(null) }

    val bairrosFiltrados = todosOsBairros.filter { it.cidade == selectedCidade }

    LaunchedEffect(selectedCidade) {
        selectedBairroId = null
    }

    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    var data by rememberSaveable { mutableStateOf(sdf.format(Date())) }

    val selectedCliente = clientes.find { it.id == selectedClienteId }
    val selectedBairro = bairrosFiltrados.find { it.id == selectedBairroId }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Nova Entrega") }) }
    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppDropdown(
                label = "Cliente",
                items = clientes,
                selectedItem = selectedCliente,
                onItemSelected = { selectedClienteId = it.id },
                itemLabel = { it.nome }
            )

            AppDropdown(
                label = "Cidade",
                items = cidades,
                selectedItem = selectedCidade,
                onItemSelected = { selectedCidade = it },
                itemLabel = { it }
            )

            AppDropdown(
                label = "Bairro",
                items = bairrosFiltrados,
                selectedItem = selectedBairro,
                onItemSelected = { selectedBairroId = it.id },
                itemLabel = { "${it.nome} - R$ ${it.valorEntrega}" }
            )

            OutlinedTextField(
                value = data,
                onValueChange = { data = it },
                label = { Text("Data") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (selectedCliente != null && selectedBairro != null && selectedCidade != null) {
                        viewModel.inserirEntrega(selectedCliente.id, selectedBairro.id, selectedBairro.valorEntrega, data, selectedCidade!!)
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedCliente != null && selectedBairro != null && selectedCidade != null
            ) {
                Text("Salvar")
            }
        }
    }
}
