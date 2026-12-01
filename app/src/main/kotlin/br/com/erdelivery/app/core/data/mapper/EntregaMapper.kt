package br.com.erdelivery.app.core.data.mapper

import br.com.erdelivery.app.core.database.entity.BairroEntity
import br.com.erdelivery.app.core.database.entity.ClienteEntity
import br.com.erdelivery.app.core.database.entity.EntregaEntity
import br.com.erdelivery.app.core.ui.model.EntregaDisplay

fun List<EntregaEntity>.toDisplayList(
    clientes: List<ClienteEntity>,
    bairros: List<BairroEntity>
): List<EntregaDisplay> {
    val clientesMap = clientes.associateBy { it.id }
    val bairrosMap = bairros.associateBy { it.id }
    return map { entrega ->
        EntregaDisplay(
            id = entrega.id,
            clienteNome = clientesMap[entrega.clienteId]?.nome ?: "Desconhecido",
            bairroNome = bairrosMap[entrega.bairroId]?.nome ?: "Desconhecido",
            cidade = entrega.cidade,
            valor = entrega.valor,
            data = entrega.data,
            pago = entrega.pago,
            realizada = entrega.realizada,
            originalEntrega = entrega
        )
    }
}
