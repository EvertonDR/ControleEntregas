package br.com.erdelivery.app.core.data.repository

import br.com.erdelivery.app.core.database.dao.ClienteDao
import br.com.erdelivery.app.core.database.entity.ClienteEntity
import kotlinx.coroutines.flow.Flow

class ClienteRepository(private val clienteDao: ClienteDao) {
    fun getClientes(): Flow<List<ClienteEntity>> = clienteDao.listar()
    suspend fun insertCliente(cliente: ClienteEntity) = clienteDao.inserir(cliente)
}
