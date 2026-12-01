package br.com.erdelivery.app.core.data.repository

import br.com.erdelivery.app.core.database.dao.EntregaDao
import br.com.erdelivery.app.core.database.entity.EntregaEntity
import kotlinx.coroutines.flow.Flow

class EntregaRepository(private val entregaDao: EntregaDao) {
    fun getEntregasEmAberto(): Flow<List<EntregaEntity>> = entregaDao.listarEmAberto()
    fun getEntregasEmAbertoPorData(data: String): Flow<List<EntregaEntity>> = entregaDao.listarEmAbertoPorData(data)
    fun getTotalEmAberto(): Flow<Double?> = entregaDao.totalEmAberto()
    fun getTotalEmAbertoPorData(data: String): Flow<Double?> = entregaDao.totalEmAbertoPorData(data)
    suspend fun insertEntrega(entrega: EntregaEntity) = entregaDao.inserir(entrega)
    suspend fun updateEntrega(entrega: EntregaEntity) = entregaDao.update(entrega)
    suspend fun deleteEntrega(entrega: EntregaEntity) = entregaDao.delete(entrega)

    fun getEntregasPagas(): Flow<List<EntregaEntity>> = entregaDao.listarPagas()
    fun getEntregasPagasPorData(data: String): Flow<List<EntregaEntity>> = entregaDao.listarPagasPorData(data)
    fun getTotalPago(): Flow<Double?> = entregaDao.totalPago()
    fun getTotalPagoPorData(data: String): Flow<Double?> = entregaDao.totalPagoPorData(data)

    fun getEntregasRealizadas(): Flow<List<EntregaEntity>> = entregaDao.listarRealizadas()
    fun getEntregasRealizadasPorData(data: String): Flow<List<EntregaEntity>> = entregaDao.listarRealizadasPorData(data)
    fun getTotalRealizadas(): Flow<Double?> = entregaDao.totalRealizadas()
    fun getTotalRealizadasPorData(data: String): Flow<Double?> = entregaDao.totalRealizadasPorData(data)

    fun getEntregasNaoPagas(): Flow<List<EntregaEntity>> = entregaDao.listarNaoPagas()
    fun getTotalNaoPago(): Flow<Double?> = entregaDao.totalNaoPago()
    fun getTodasAsEntregas(): Flow<List<EntregaEntity>> = entregaDao.listarTodas()
}
