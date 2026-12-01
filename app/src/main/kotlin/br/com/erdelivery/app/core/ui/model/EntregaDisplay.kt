package br.com.erdelivery.app.core.ui.model

import br.com.erdelivery.app.core.database.entity.EntregaEntity

data class EntregaDisplay(
    val id: Int,
    val clienteNome: String,
    val bairroNome: String,
    val cidade: String,
    val valor: Double,
    val data: String,
    val pago: Boolean,
    val realizada: Boolean,
    val originalEntrega: EntregaEntity
)
