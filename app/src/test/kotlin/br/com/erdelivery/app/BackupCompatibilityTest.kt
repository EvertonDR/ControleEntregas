package br.com.erdelivery.app

import br.com.erdelivery.app.core.data.BackupData
import br.com.erdelivery.app.core.data.EntregaFilter
import br.com.erdelivery.app.core.data.EntregasFilterStore
import br.com.erdelivery.app.core.data.mapper.toDisplayList
import br.com.erdelivery.app.core.data.repository.BackupRepository
import br.com.erdelivery.app.core.database.dao.BairroDao
import br.com.erdelivery.app.core.database.dao.ClienteDao
import br.com.erdelivery.app.core.database.dao.CustoDao
import br.com.erdelivery.app.core.database.dao.EntregaDao
import br.com.erdelivery.app.core.database.entity.BairroEntity
import br.com.erdelivery.app.core.database.entity.ClienteEntity
import br.com.erdelivery.app.core.database.entity.CustoEntity
import br.com.erdelivery.app.core.database.entity.EntregaEntity
import br.com.erdelivery.app.core.export.JsonExporter
import br.com.erdelivery.app.core.export.PdfExporter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class BackupCompatibilityTest {

    @Test
    fun `legacy json backup without custos decodes cleanly`() {
        val legacyJson = """
            {
              "clientes": [
                { "id": 1, "nome": "Makeme" }
              ],
              "bairros": [
                { "id": 1, "nome": "Centro", "valorEntrega": 12.0, "cidade": "João Pessoa" }
              ],
              "entregas": [
                {
                  "id": 10,
                  "clienteId": 1,
                  "bairroId": 1,
                  "valor": 12.0,
                  "data": "01/12/2026",
                  "pago": false,
                  "realizada": true,
                  "cidade": "João Pessoa"
                }
              ]
            }
        """.trimIndent()

        val decoded = JsonExporter.decode(legacyJson)

        assertEquals(1, decoded.clientes.size)
        assertEquals("Makeme", decoded.clientes.first().nome)
        assertEquals(1, decoded.bairros.size)
        assertEquals("Centro", decoded.bairros.first().nome)
        assertEquals(1, decoded.entregas.size)
        assertEquals(10, decoded.entregas.first().id)
        assertNull(decoded.custos)
    }

    @Test
    fun `new json backup roundtrip preserves clientes bairros entregas and custos`() {
        val original = BackupData(
            clientes = listOf(ClienteEntity(id = 1, nome = "Glow")),
            bairros = listOf(BairroEntity(id = 2, nome = "Manaíra", valorEntrega = 20.0, cidade = "João Pessoa")),
            entregas = listOf(
                EntregaEntity(
                    id = 3,
                    clienteId = 1,
                    bairroId = 2,
                    valor = 20.0,
                    data = "01/12/2026",
                    pago = true,
                    realizada = true,
                    cidade = "João Pessoa"
                )
            ),
            custos = listOf(CustoEntity(id = 4, nome = "Gasolina", valor = 35.0))
        )

        val encoded = JsonExporter.encode(original)
        val decoded = JsonExporter.decode(encoded)

        assertEquals(original, decoded)
    }

    @Test
    fun `restaurarBackup legacy keeps existing custos and replaces entregas clientes bairros`() = runBlocking {
        val clienteDao = FakeClienteDao()
        val bairroDao = FakeBairroDao()
        val entregaDao = FakeEntregaDao()
        val custoDao = FakeCustoDao(mutableListOf(CustoEntity(id = 1, nome = "Óleo", valor = 25.0)))
        val repository = BackupRepository(clienteDao, bairroDao, entregaDao, custoDao)

        val legacyBackup = BackupData(
            clientes = listOf(ClienteEntity(id = 5, nome = "Ana Praia")),
            bairros = listOf(BairroEntity(id = 6, nome = "Bessa", valorEntrega = 20.0, cidade = "João Pessoa")),
            entregas = listOf(EntregaEntity(id = 7, clienteId = 5, bairroId = 6, valor = 20.0, data = "01/12/2026", pago = false)),
            custos = null
        )

        repository.restaurarBackup(legacyBackup)

        assertEquals(listOf("Ana Praia"), clienteDao.items.map { it.nome })
        assertEquals(listOf("Bessa"), bairroDao.items.map { it.nome })
        assertEquals(listOf(7), entregaDao.items.map { it.id })
        assertEquals(1, custoDao.items.size)
        assertEquals("Óleo", custoDao.items.first().nome)
    }

    @Test
    fun `restaurarBackup with custos replaces custos as well`() = runBlocking {
        val clienteDao = FakeClienteDao()
        val bairroDao = FakeBairroDao()
        val entregaDao = FakeEntregaDao()
        val custoDao = FakeCustoDao(mutableListOf(CustoEntity(id = 1, nome = "Antigo", valor = 10.0)))
        val repository = BackupRepository(clienteDao, bairroDao, entregaDao, custoDao)

        val newBackup = BackupData(
            clientes = listOf(ClienteEntity(id = 1, nome = "Makeme")),
            bairros = listOf(BairroEntity(id = 1, nome = "Centro", valorEntrega = 12.0, cidade = "João Pessoa")),
            entregas = emptyList(),
            custos = listOf(CustoEntity(id = 2, nome = "Gasolina", valor = 50.0))
        )

        repository.restaurarBackup(newBackup)

        assertEquals(listOf("Gasolina"), custoDao.items.map { it.nome })
    }

    @Test
    fun `toDisplayList maps client and bairro names with fallback`() {
        val clientes = listOf(ClienteEntity(id = 1, nome = "Makeme"))
        val bairros = listOf(BairroEntity(id = 2, nome = "Bessa", valorEntrega = 20.0, cidade = "João Pessoa"))
        val entregas = listOf(
            EntregaEntity(id = 1, clienteId = 1, bairroId = 2, valor = 20.0, data = "01/12/2026", pago = false, cidade = "João Pessoa"),
            EntregaEntity(id = 2, clienteId = 99, bairroId = 88, valor = 10.0, data = "01/12/2026", pago = true, cidade = "Bayeux")
        )

        val result = entregas.toDisplayList(clientes, bairros)

        assertEquals("Makeme", result[0].clienteNome)
        assertEquals("Bessa", result[0].bairroNome)
        assertEquals("Desconhecido", result[1].clienteNome)
        assertEquals("Desconhecido", result[1].bairroNome)
    }

    @Test
    fun `filterStore defaults realizadas to today and supports Dia, Semana, Mes and Ano filters`() {
        val store = EntregasFilterStore()
        val cal = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 1) }

        // Default realizadas filter should be Dia (today)
        assertTrue(store.realizadasFilter.value is EntregaFilter.Dia)

        store.setEmAbertoData(cal.time)
        assertEquals("01/12/2026", store.emAbertoData.value)
        assertNull(store.pagasData.value)

        // Test Semana filter
        val filterSemana = EntregaFilter.Semana(cal.time)
        assertTrue(filterSemana.matches("01/12/2026"))
        assertFalse(filterSemana.matches("01/11/2026"))

        // Test Mes filter
        val filterMes = EntregaFilter.Mes(2026, Calendar.DECEMBER)
        assertTrue(filterMes.matches("01/12/2026"))
        assertFalse(filterMes.matches("01/11/2026"))

        // Test Ano filter
        val filterAno = EntregaFilter.Ano(2026)
        assertTrue(filterAno.matches("01/12/2026"))
        assertFalse(filterAno.matches("01/12/2025"))
    }

    @Test
    fun `buildUniqueFileName sanitizes accents and appends timestamp`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 1, 14, 30, 5)
        }
        val fileName = PdfExporter.buildUniqueFileName("Cobranca", "Dona Moça / Centro", cal.time)
        assertEquals("Cobranca_Dona_Moca_Centro_20261201_143005", fileName)
    }
}

private class FakeClienteDao : ClienteDao {
    val items = mutableListOf<ClienteEntity>()
    private val flow = MutableStateFlow<List<ClienteEntity>>(emptyList())
    override suspend fun inserir(cliente: ClienteEntity) { items.add(cliente); flow.value = items.toList() }
    override suspend fun inserirLista(clientes: List<ClienteEntity>) { items.addAll(clientes); flow.value = items.toList() }
    override suspend fun limparTudo() { items.clear(); flow.value = emptyList() }
    override fun listar(): Flow<List<ClienteEntity>> = flow
}

private class FakeBairroDao : BairroDao {
    val items = mutableListOf<BairroEntity>()
    private val flow = MutableStateFlow<List<BairroEntity>>(emptyList())
    override suspend fun inserir(bairro: BairroEntity) { items.add(bairro); flow.value = items.toList() }
    override suspend fun inserirLista(bairros: List<BairroEntity>) { items.addAll(bairros); flow.value = items.toList() }
    override suspend fun limparTudo() { items.clear(); flow.value = emptyList() }
    override fun listar(): Flow<List<BairroEntity>> = flow
}

private class FakeCustoDao(
    val items: MutableList<CustoEntity> = mutableListOf()
) : CustoDao {
    private val flow = MutableStateFlow(items.toList())
    override suspend fun inserir(custo: CustoEntity) { items.add(custo); flow.value = items.toList() }
    override suspend fun inserirLista(custos: List<CustoEntity>) { items.addAll(custos); flow.value = items.toList() }
    override suspend fun delete(custo: CustoEntity) { items.remove(custo); flow.value = items.toList() }
    override suspend fun limparTudo() { items.clear(); flow.value = emptyList() }
    override fun listar(): Flow<List<CustoEntity>> = flow
    override fun totalCustos(): Flow<Double?> = flow.map { list -> list.sumOf { it.valor } }
}

private class FakeEntregaDao : EntregaDao {
    val items = mutableListOf<EntregaEntity>()
    private val flow = MutableStateFlow<List<EntregaEntity>>(emptyList())
    override suspend fun inserir(entrega: EntregaEntity) { items.add(entrega); flow.value = items.toList() }
    override suspend fun inserirLista(entregas: List<EntregaEntity>) { items.addAll(entregas); flow.value = items.toList() }
    override suspend fun update(entrega: EntregaEntity) {}
    override suspend fun delete(entrega: EntregaEntity) { items.remove(entrega); flow.value = items.toList() }
    override suspend fun limparTudo() { items.clear(); flow.value = emptyList() }
    override fun listarEmAberto(): Flow<List<EntregaEntity>> = flow
    override fun listarEmAbertoPorData(data: String): Flow<List<EntregaEntity>> = flow
    override fun totalEmAberto(): Flow<Double?> = flow.map { 0.0 }
    override fun totalEmAbertoPorData(data: String): Flow<Double?> = flow.map { 0.0 }
    override fun listarPagas(): Flow<List<EntregaEntity>> = flow
    override fun listarPagasPorData(data: String): Flow<List<EntregaEntity>> = flow
    override fun totalPago(): Flow<Double?> = flow.map { 0.0 }
    override fun totalPagoPorData(data: String): Flow<Double?> = flow.map { 0.0 }
    override fun listarRealizadas(): Flow<List<EntregaEntity>> = flow
    override fun listarRealizadasPorData(data: String): Flow<List<EntregaEntity>> = flow
    override fun totalRealizadas(): Flow<Double?> = flow.map { 0.0 }
    override fun totalRealizadasPorData(data: String): Flow<Double?> = flow.map { 0.0 }
    override fun listarNaoPagas(): Flow<List<EntregaEntity>> = flow
    override fun totalNaoPago(): Flow<Double?> = flow.map { 0.0 }
    override fun listarTodas(): Flow<List<EntregaEntity>> = flow
}
