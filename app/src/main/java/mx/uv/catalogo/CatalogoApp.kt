package mx.uv.catalogo

import android.app.Application
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import mx.uv.catalogo.data.local.AppDatabase
import mx.uv.catalogo.data.repository.CatalogoRepositoryImpl
import mx.uv.catalogo.domain.repository.CatalogoRepository

class CatalogoApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy {
        AppDatabase.obtenerInstancia(this)
    }

    val repository: CatalogoRepository by lazy {
        CatalogoRepositoryImpl(
            registroDao = database.registroDao(),
            historialDao = database.historialDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            database.precargarSiEstaVacia()
            val totalRegistros = database.registroDao().contarRegistros()
            Log.d(TAG, "Base de datos inicializada. Total de registros en catálogo: $totalRegistros")
        }
    }

    private companion object {
        const val TAG = "CatalogoApp"
    }
}
