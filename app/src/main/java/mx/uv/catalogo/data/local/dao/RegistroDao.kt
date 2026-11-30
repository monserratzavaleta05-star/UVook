package mx.uv.catalogo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import mx.uv.catalogo.data.local.entity.EjemplarEntity
import mx.uv.catalogo.data.local.entity.RegistroConEjemplares
import mx.uv.catalogo.data.local.entity.RegistroEntity

@Dao
interface RegistroDao {
    @Transaction
    @Query("SELECT * FROM registros ORDER BY id ASC")
    fun observarTodosConEjemplares(): Flow<List<RegistroConEjemplares>>

    @Transaction
    @Query("SELECT * FROM registros WHERE id = :id")
    suspend fun obtenerPorIdConEjemplares(id: Int): RegistroConEjemplares?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRegistros(registros: List<RegistroEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarEjemplares(ejemplares: List<EjemplarEntity>)

    @Query("SELECT COUNT(*) FROM registros")
    suspend fun contarRegistros(): Int
}
