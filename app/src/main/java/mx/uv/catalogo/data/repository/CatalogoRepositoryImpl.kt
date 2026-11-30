package mx.uv.catalogo.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import mx.uv.catalogo.data.local.dao.HistorialDao
import mx.uv.catalogo.data.local.dao.RegistroDao
import mx.uv.catalogo.data.local.mapper.toDomain
import mx.uv.catalogo.data.local.mapper.toEntity
import mx.uv.catalogo.domain.model.HistorialBusqueda
import mx.uv.catalogo.domain.model.RegistroCompleto
import mx.uv.catalogo.domain.repository.CatalogoRepository

class CatalogoRepositoryImpl(
    private val registroDao: RegistroDao,
    private val historialDao: HistorialDao
) : CatalogoRepository {

    override fun observarCatalogo(): Flow<List<RegistroCompleto>> {
        return registroDao.observarTodosConEjemplares().map { lista ->
            lista.map { it.toDomain() }
        }
    }

    override suspend fun obtenerPorId(id: Int): RegistroCompleto? {
        return registroDao.obtenerPorIdConEjemplares(id)?.toDomain()
    }

    override fun observarHistorial(): Flow<List<HistorialBusqueda>> {
        return historialDao.observarTodos().map { lista ->
            lista.map { it.toDomain() }
        }
    }

    override suspend fun insertarHistorial(historial: HistorialBusqueda) {
        historialDao.insertar(historial.toEntity())
    }

    override suspend fun eliminarHistorial() {
        historialDao.eliminarTodos()
    }
}
