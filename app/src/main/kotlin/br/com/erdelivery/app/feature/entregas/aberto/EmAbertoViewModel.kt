package br.com.erdelivery.app.feature.entregas.aberto

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.erdelivery.app.core.data.EntregaFilter
import br.com.erdelivery.app.core.data.EntregasFilterStore
import br.com.erdelivery.app.core.data.mapper.toDisplayList
import br.com.erdelivery.app.core.data.repository.BackupRepository
import br.com.erdelivery.app.core.data.repository.BairroRepository
import br.com.erdelivery.app.core.data.repository.ClienteRepository
import br.com.erdelivery.app.core.data.repository.EntregaRepository
import br.com.erdelivery.app.core.database.entity.EntregaEntity
import br.com.erdelivery.app.core.export.JsonExporter
import br.com.erdelivery.app.core.export.PdfExporter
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class EmAbertoUiState(
    val entregas: List<EntregaDisplay> = emptyList(),
    val total: Double = 0.0
)

@OptIn(ExperimentalCoroutinesApi::class)
class EmAbertoViewModel(
    private val entregaRepository: EntregaRepository,
    clienteRepository: ClienteRepository,
    bairroRepository: BairroRepository,
    private val backupRepository: BackupRepository,
    filterStore: EntregasFilterStore,
    private val jsonExporter: JsonExporter,
    private val pdfExporter: PdfExporter
) : ViewModel() {

    val filtroFilter: StateFlow<EntregaFilter> = filterStore.emAbertoFilter
    val filtroData: StateFlow<String?> = filterStore.emAbertoFilter
        .map { it.label() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), filterStore.emAbertoFilter.value.label())

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<EmAbertoUiState> = filtroFilter.flatMapLatest { filter ->
        combine(
            entregaRepository.getEntregasEmAberto(),
            clienteRepository.getClientes(),
            bairroRepository.getBairros()
        ) { entregas, clientes, bairros ->
            val list = entregas.toDisplayList(clientes, bairros).filter { filter.matches(it.data) }
            EmAbertoUiState(
                entregas = list,
                total = list.sumOf { it.valor }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EmAbertoUiState())

    fun togglePagoStatus(entrega: EntregaEntity) = viewModelScope.launch {
        entregaRepository.updateEntrega(entrega.copy(pago = !entrega.pago))
    }

    fun toggleRealizadaStatus(entrega: EntregaEntity) = viewModelScope.launch {
        entregaRepository.updateEntrega(entrega.copy(realizada = !entrega.realizada))
    }

    fun deleteEntrega(entrega: EntregaEntity) = viewModelScope.launch {
        entregaRepository.deleteEntrega(entrega)
    }

    fun exportarBackupTotal() = viewModelScope.launch {
        val backup = backupRepository.gerarBackup()
        val displayList = backup.entregas.toDisplayList(backup.clientes, backup.bairros)
        val nome = "ERDelivery_Backup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}"

        val pdfResult = pdfExporter.exportarBackupTotal(displayList, nome)
        val jsonResult = jsonExporter.export(backup, nome)

        val message = when {
            jsonResult.isSuccess && pdfResult.isSuccess -> "Backup JSON e PDF salvos em Downloads!"
            jsonResult.isSuccess -> "JSON salvo em Downloads! (${pdfResult.exceptionOrNull()?.message})"
            else -> "Erro ao exportar backup: ${jsonResult.exceptionOrNull()?.message}"
        }
        _events.emit(message)
    }

    fun importarBackup(uri: Uri) = viewModelScope.launch {
        val importResult = jsonExporter.import(uri)
        importResult.fold(
            onSuccess = { backup ->
                runCatching { backupRepository.restaurarBackup(backup) }
                    .onSuccess { _events.emit("Backup restaurado com sucesso!") }
                    .onFailure { _events.emit("Erro ao restaurar backup: ${it.message}") }
            },
            onFailure = {
                _events.emit("Arquivo de backup inválido.")
            }
        )
    }
}
