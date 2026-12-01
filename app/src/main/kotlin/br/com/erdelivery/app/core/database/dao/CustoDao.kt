package br.com.erdelivery.app.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.com.erdelivery.app.core.database.entity.CustoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustoDao {
    @Insert
    suspend fun inserir(custo: CustoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirLista(custos: List<CustoEntity>)

    @Delete
    suspend fun delete(custo: CustoEntity)

    @Query("DELETE FROM custos")
    suspend fun limparTudo()

    @Query("SELECT * FROM custos ORDER BY id DESC")
    fun listar(): Flow<List<CustoEntity>>

    @Query("SELECT SUM(valor) FROM custos")
    fun totalCustos(): Flow<Double?>
}
