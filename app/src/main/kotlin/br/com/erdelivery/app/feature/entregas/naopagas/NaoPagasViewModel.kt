package br.com.erdelivery.app.feature.entregas.naopagas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.erdelivery.app.core.data.mapper.toDisplayList
import br.com.erdelivery.app.core.data.repository.BairroRepository
import br.com.erdelivery.app.core.data.repository.ClienteRepository
import br.com.erdelivery.app.core.data.repository.EntregaRepository
import br.com.erdelivery.app.core.database.entity.EntregaEntity
import br.com.erdelivery.app.core.export.PdfExporter
import br.com.erdelivery.app.core.ui.model.EntregaDisplay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NaoPagasUiState(
    val entregasNaoPagasPorCliente: Map<String, List<EntregaDisplay>> = emptyMap(),
    val subtotalPorCliente: Map<String, Double> = emptyMap(),
    val totalNaoPago: Double = 0.0
)

class NaoPagasViewModel(
    private val entregaRepository: EntregaRepository,
    clienteRepository: ClienteRepository,
    bairroRepository: BairroRepository,
    private val pdfExporter: PdfExporter
) : ViewModel() {

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<NaoPagasUiState> = combine(
        entregaRepository.getEntregasNaoPagas(),
        entregaRepository.getTotalNaoPago(),
        clienteRepository.getClientes(),
        bairroRepository.getBairros()
    ) { entregas, total, clientes, bairros ->
        val list = entregas.toDisplayList(clientes, bairros)
        val agrupadas = list.groupBy { it.clienteNome }
        NaoPagasUiState(
            entregasNaoPagasPorCliente = agrupadas,
            subtotalPorCliente = agrupadas.mapValues { entry -> entry.value.sumOf { it.valor } },
            totalNaoPago = total ?: 0.0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NaoPagasUiState())

    fun togglePagoStatus(entrega: EntregaEntity) = viewModelScope.launch {
        entregaRepository.updateEntrega(entrega.copy(pago = !entrega.pago))
    }

    fun toggleRealizadaStatus(entrega: EntregaEntity) = viewModelScope.launch {
        entregaRepository.updateEntrega(entrega.copy(realizada = !entrega.realizada))
    }

    fun exportarNaoPagasCliente(nome: String) = viewModelScope.launch {
        val entregas = uiState.value.entregasNaoPagasPorCliente[nome] ?: return@launch
        val fileName = PdfExporter.buildUniqueFileName("Cobranca", nome)
        pdfExporter.exportarNaoPagasCliente(nome, entregas, fileName)
            .onSuccess { _events.emit(it) }
            .onFailure { _events.emit("Erro ao salvar PDF: ${it.message}") }
    }
}
