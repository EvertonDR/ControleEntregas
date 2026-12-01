package br.com.erdelivery.app.feature.entregas.realizadas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.erdelivery.app.core.data.EntregaFilter
import br.com.erdelivery.app.core.data.EntregasFilterStore
import br.com.erdelivery.app.core.data.mapper.toDisplayList
import br.com.erdelivery.app.core.data.repository.BairroRepository
import br.com.erdelivery.app.core.data.repository.ClienteRepository
import br.com.erdelivery.app.core.data.repository.EntregaRepository
import br.com.erdelivery.app.core.database.entity.EntregaEntity
import br.com.erdelivery.app.core.export.PdfExporter
import br.com.erdelivery.app.core.ui.model.ClienteResumo
import br.com.erdelivery.app.core.ui.model.EntregaDisplay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Date

data class RealizadasUiState(
    val entregasPorCliente: Map<String, List<EntregaDisplay>> = emptyMap(),
    val resumoPorCliente: Map<String, ClienteResumo> = emptyMap(),
    val totalRealizadas: Double = 0.0
)

@OptIn(ExperimentalCoroutinesApi::class)
class RealizadasViewModel(
    private val entregaRepository: EntregaRepository,
    clienteRepository: ClienteRepository,
    bairroRepository: BairroRepository,
    private val filterStore: EntregasFilterStore,
    private val pdfExporter: PdfExporter
) : ViewModel() {

    val filtroFilter: StateFlow<EntregaFilter> = filterStore.realizadasFilter
    val filtroData: StateFlow<String?> = filterStore.realizadasFilter
        .map { it.label() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), filterStore.realizadasFilter.value.label())

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<RealizadasUiState> = filtroFilter.flatMapLatest { filter ->
        combine(
            entregaRepository.getEntregasRealizadas(),
            clienteRepository.getClientes(),
            bairroRepository.getBairros()
        ) { entregas, clientes, bairros ->
            val list = entregas.toDisplayList(clientes, bairros).filter { filter.matches(it.data) }
            val agrupadas = list.groupBy { it.clienteNome }
            val resumos = agrupadas.mapValues { (_, sub) ->
                val pagas = sub.filter { it.pago }
                val naoPagas = sub.filter { !it.pago }
                ClienteResumo(
                    totalEntregasRealizadas = sub.size,
                    totalEntregasPagas = pagas.size,
                    totalEntregasNaoPagas = naoPagas.size,
                    valorTotalPago = pagas.sumOf { it.valor },
                    valorTotalNaoPago = naoPagas.sumOf { it.valor }
                )
            }
            RealizadasUiState(agrupadas, resumos, list.sumOf { it.valor })
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RealizadasUiState())

    fun setFiltroFilter(filter: EntregaFilter) = filterStore.setRealizadasFilter(filter)
    fun setFiltroData(date: Date?) = filterStore.setRealizadasData(date)

    fun togglePagoStatus(entrega: EntregaEntity) = viewModelScope.launch {
        entregaRepository.updateEntrega(entrega.copy(pago = !entrega.pago))
    }

    fun toggleRealizadaStatus(entrega: EntregaEntity) = viewModelScope.launch {
        entregaRepository.updateEntrega(entrega.copy(realizada = !entrega.realizada))
    }

    fun exportarResumoCliente(nome: String) = viewModelScope.launch {
        val state = uiState.value
        val resumo = state.resumoPorCliente[nome] ?: return@launch
        val entregas = state.entregasPorCliente[nome] ?: return@launch
        val fileName = PdfExporter.buildUniqueFileName("Resumo", nome)
        pdfExporter.exportarResumoCliente(nome, resumo, entregas, fileName)
            .onSuccess { _events.emit(it) }
            .onFailure { _events.emit("Erro ao salvar PDF: ${it.message}") }
    }
}
