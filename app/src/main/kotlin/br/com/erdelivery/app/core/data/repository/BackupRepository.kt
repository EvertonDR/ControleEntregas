package br.com.erdelivery.app.core.data.repository

import br.com.erdelivery.app.core.data.BackupData
import br.com.erdelivery.app.core.database.dao.BairroDao
import br.com.erdelivery.app.core.database.dao.ClienteDao
import br.com.erdelivery.app.core.database.dao.CustoDao
import br.com.erdelivery.app.core.database.dao.EntregaDao
import kotlinx.coroutines.flow.first

class BackupRepository(
    private val clienteDao: ClienteDao,
    private val bairroDao: BairroDao,
    private val entregaDao: EntregaDao,
    private val custoDao: CustoDao,
    private val runInTransaction: suspend (suspend () -> Unit) -> Unit = { it() }
) {
    suspend fun gerarBackup(): BackupData {
        return BackupData(
            clientes = clienteDao.listar().first(),
            bairros = bairroDao.listar().first(),
            entregas = entregaDao.listarTodas().first(),
            custos = custoDao.listar().first()
        )
    }

    suspend fun restaurarBackup(backup: BackupData) {
        runInTransaction {
            entregaDao.limparTudo()
            bairroDao.limparTudo()
            clienteDao.limparTudo()

            clienteDao.inserirLista(backup.clientes)
            bairroDao.inserirLista(backup.bairros)
            entregaDao.inserirLista(backup.entregas)

            backup.custos?.let { custos ->
                custoDao.limparTudo()
                custoDao.inserirLista(custos)
            }
        }
    }
}
