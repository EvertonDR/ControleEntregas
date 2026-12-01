package br.com.erdelivery.app.core.data.repository

import br.com.erdelivery.app.core.database.dao.CustoDao
import br.com.erdelivery.app.core.database.entity.CustoEntity
import kotlinx.coroutines.flow.Flow

class CustoRepository(private val custoDao: CustoDao) {
    fun getCustos(): Flow<List<CustoEntity>> = custoDao.listar()
    fun getTotalCustos(): Flow<Double?> = custoDao.totalCustos()
    suspend fun insertCusto(custo: CustoEntity) = custoDao.inserir(custo)
    suspend fun deleteCusto(custo: CustoEntity) = custoDao.delete(custo)
}
