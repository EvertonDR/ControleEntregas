package br.com.erdelivery.app.feature.cadastro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.erdelivery.app.core.data.repository.BairroRepository
import br.com.erdelivery.app.core.data.repository.ClienteRepository
import br.com.erdelivery.app.core.data.repository.EntregaRepository
import br.com.erdelivery.app.core.database.entity.BairroEntity
import br.com.erdelivery.app.core.database.entity.ClienteEntity
import br.com.erdelivery.app.core.database.entity.EntregaEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CreateDeliveryViewModel(
    private val entregaRepository: EntregaRepository,
    clienteRepository: ClienteRepository,
    bairroRepository: BairroRepository
) : ViewModel() {

    val clientes: StateFlow<List<ClienteEntity>> = clienteRepository.getClientes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bairros: StateFlow<List<BairroEntity>> = bairroRepository.getBairros()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun inserirEntrega(clienteId: Int, bairroId: Int, valor: Double, data: String, cidade: String) =
        viewModelScope.launch {
            entregaRepository.insertEntrega(
                EntregaEntity(
                    clienteId = clienteId,
                    bairroId = bairroId,
                    valor = valor,
                    data = data,
                    pago = false,
                    realizada = false,
                    cidade = cidade
                )
            )
        }
}
