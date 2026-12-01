package br.com.erdelivery.app.core.data.repository

import br.com.erdelivery.app.core.database.dao.BairroDao
import br.com.erdelivery.app.core.database.entity.BairroEntity
import kotlinx.coroutines.flow.Flow

class BairroRepository(private val bairroDao: BairroDao) {
    fun getBairros(): Flow<List<BairroEntity>> = bairroDao.listar()
    suspend fun insertBairro(bairro: BairroEntity) = bairroDao.inserir(bairro)
}
