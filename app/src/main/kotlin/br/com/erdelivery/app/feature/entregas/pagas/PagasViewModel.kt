package br.com.erdelivery.app.feature.entregas.pagas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.erdelivery.app.core.data.EntregaFilter
import br.com.erdelivery.app.core.data.EntregasFilterStore
import br.com.erdelivery.app.core.data.mapper.toDisplayList
import br.com.erdelivery.app.core.data.repository.BairroRepository
import br.com.erdelivery.app.core.data.repository.ClienteRepository
import br.com.erdelivery.app.core.data.repository.CustoRepository
import br.com.erdelivery.app.core.data.repository.EntregaRepository
import br.com.erdelivery.app.core.database.entity.CustoEntity
import br.com.erdelivery.app.core.database.entity.EntregaEntity
import br.com.erdelivery.app.core.ui.model.EntregaDisplay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Date

data class PagasUiState(
    val entregasPagasPorCliente: Map<String, List<EntregaDisplay>> = emptyMap(),
    val totalPago: Double = 0.0
)

@OptIn(ExperimentalCoroutinesApi::class)
class PagasViewModel(
    private val entregaRepository: EntregaRepository,
    clienteRepository: ClienteRepository,
    bairroRepository: BairroRepository,
    private val custoRepository: CustoRepository,
    private val filterStore: EntregasFilterStore
) : ViewModel() {

    val filtroFilter: StateFlow<EntregaFilter> = filterStore.pagasFilter
    val filtroData: StateFlow<String?> = filterStore.pagasFilter
        .map { it.label() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), filterStore.pagasFilter.value.label())

    val uiState: StateFlow<PagasUiState> = filtroFilter.flatMapLatest { filter ->
        combine(
            entregaRepository.getEntregasPagas(),
            clienteRepository.getClientes(),
            bairroRepository.getBairros()
        ) { entregas, clientes, bairros ->
            val list = entregas.toDisplayList(clientes, bairros).filter { filter.matches(it.data) }
            PagasUiState(
                entregasPagasPorCliente = list.groupBy { it.clienteNome },
                totalPago = list.sumOf { it.valor }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PagasUiState())

    fun setFiltroFilter(filter: EntregaFilter) = filterStore.setPagasFilter(filter)
    fun setFiltroData(date: Date?) = filterStore.setPagasData(date)

    fun togglePagoStatus(entrega: EntregaEntity) = viewModelScope.launch {
        entregaRepository.updateEntrega(entrega.copy(pago = !entrega.pago))
    }

    fun toggleRealizadaStatus(entrega: EntregaEntity) = viewModelScope.launch {
        entregaRepository.updateEntrega(entrega.copy(realizada = !entrega.realizada))
    }

    fun inserirCusto(nome: String, valor: Double) = viewModelScope.launch {
        custoRepository.insertCusto(CustoEntity(nome = nome, valor = valor))
    }
}
