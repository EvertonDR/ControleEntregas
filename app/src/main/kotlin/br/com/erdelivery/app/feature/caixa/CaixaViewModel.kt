package br.com.erdelivery.app.feature.caixa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.erdelivery.app.core.data.repository.CustoRepository
import br.com.erdelivery.app.core.data.repository.EntregaRepository
import br.com.erdelivery.app.core.database.entity.CustoEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CaixaUiState(
    val saldo: Double = 0.0,
    val entradas: Double = 0.0,
    val saidas: Double = 0.0,
    val custos: List<CustoEntity> = emptyList()
)

class CaixaViewModel(
    entregaRepository: EntregaRepository,
    private val custoRepository: CustoRepository
) : ViewModel() {

    val uiState: StateFlow<CaixaUiState> = combine(
        entregaRepository.getTotalPago(),
        custoRepository.getTotalCustos(),
        custoRepository.getCustos()
    ) { totalPago, totalCustos, custos ->
        val entradas = totalPago ?: 0.0
        val saidas = totalCustos ?: 0.0
        CaixaUiState(
            saldo = entradas - saidas,
            entradas = entradas,
            saidas = saidas,
            custos = custos
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CaixaUiState())

    fun deleteCusto(custo: CustoEntity) = viewModelScope.launch {
        custoRepository.deleteCusto(custo)
    }
}
