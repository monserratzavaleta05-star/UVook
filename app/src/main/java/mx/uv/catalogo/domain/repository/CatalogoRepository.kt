package mx.uv.catalogo.domain.repository

import kotlinx.coroutines.flow.Flow
import mx.uv.catalogo.domain.model.HistorialBusqueda
import mx.uv.catalogo.domain.model.RegistroCompleto

interface CatalogoRepository {
    fun observarCatalogo(): Flow<List<RegistroCompleto>>
    suspend fun obtenerPorId(id: Int): RegistroCompleto?
    fun observarHistorial(): Flow<List<HistorialBusqueda>>
    suspend fun insertarHistorial(historial: HistorialBusqueda)
    suspend fun eliminarHistorial()
}
