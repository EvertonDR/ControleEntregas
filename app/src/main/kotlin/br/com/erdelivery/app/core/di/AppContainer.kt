package br.com.erdelivery.app.core.di

import android.content.Context
import androidx.room.withTransaction
import br.com.erdelivery.app.core.data.EntregasFilterStore
import br.com.erdelivery.app.core.data.repository.BackupRepository
import br.com.erdelivery.app.core.data.repository.BairroRepository
import br.com.erdelivery.app.core.data.repository.ClienteRepository
import br.com.erdelivery.app.core.data.repository.CustoRepository
import br.com.erdelivery.app.core.data.repository.EntregaRepository
import br.com.erdelivery.app.core.database.AppDatabase
import br.com.erdelivery.app.core.export.JsonExporter
import br.com.erdelivery.app.core.export.PdfExporter

interface AppContainer {
    val entregaRepository: EntregaRepository
    val clienteRepository: ClienteRepository
    val bairroRepository: BairroRepository
    val custoRepository: CustoRepository
    val backupRepository: BackupRepository
    val filterStore: EntregasFilterStore
    val jsonExporter: JsonExporter
    val pdfExporter: PdfExporter
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext
    private val database: AppDatabase by lazy { AppDatabase.getDatabase(appContext) }

    override val entregaRepository: EntregaRepository by lazy {
        EntregaRepository(database.entregaDao())
    }

    override val clienteRepository: ClienteRepository by lazy {
        ClienteRepository(database.clienteDao())
    }

    override val bairroRepository: BairroRepository by lazy {
        BairroRepository(database.bairroDao())
    }

    override val custoRepository: CustoRepository by lazy {
        CustoRepository(database.custoDao())
    }

    override val backupRepository: BackupRepository by lazy {
        BackupRepository(
            clienteDao = database.clienteDao(),
            bairroDao = database.bairroDao(),
            entregaDao = database.entregaDao(),
            custoDao = database.custoDao(),
            runInTransaction = { block -> database.withTransaction { block() } }
        )
    }

    override val filterStore: EntregasFilterStore by lazy { EntregasFilterStore() }
    override val jsonExporter: JsonExporter by lazy { JsonExporter(appContext) }
    override val pdfExporter: PdfExporter by lazy { PdfExporter(appContext) }
}
