package br.com.erdelivery.app.core.ui.model

data class ClienteResumo(
    val totalEntregasRealizadas: Int,
    val totalEntregasPagas: Int,
    val totalEntregasNaoPagas: Int,
    val valorTotalPago: Double,
    val valorTotalNaoPago: Double
)
