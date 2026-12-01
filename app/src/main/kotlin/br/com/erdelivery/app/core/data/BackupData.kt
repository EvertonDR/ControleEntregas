package br.com.erdelivery.app.core.data

import br.com.erdelivery.app.core.database.entity.BairroEntity
import br.com.erdelivery.app.core.database.entity.ClienteEntity
import br.com.erdelivery.app.core.database.entity.CustoEntity
import br.com.erdelivery.app.core.database.entity.EntregaEntity
import kotlinx.serialization.Serializable

@Serializable
data class BackupData(
    val clientes: List<ClienteEntity>,
    val bairros: List<BairroEntity>,
    val entregas: List<EntregaEntity>,
    val custos: List<CustoEntity>? = null
)
