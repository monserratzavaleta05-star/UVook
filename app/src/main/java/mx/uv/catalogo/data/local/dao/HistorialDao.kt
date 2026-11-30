package mx.uv.catalogo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import mx.uv.catalogo.data.local.entity.HistorialEntity

@Dao
interface HistorialDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(historial: HistorialEntity): Long

    @Query("SELECT * FROM historial ORDER BY fechaHora DESC")
    fun observarTodos(): Flow<List<HistorialEntity>>

    @Query("DELETE FROM historial")
    suspend fun eliminarTodos()
}
