package mx.uv.catalogo

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mx.uv.catalogo.data.local.AppDatabase
import mx.uv.catalogo.data.repository.CatalogoRepositoryImpl
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun baseDeDatosSeLlenaCon20Registros() = runBlocking {
        database.precargarSiEstaVacia()

        val repository = CatalogoRepositoryImpl(
            registroDao = database.registroDao(),
            historialDao = database.historialDao()
        )

        val catalogo = repository.observarCatalogo().first()
        assertEquals(20, catalogo.size)

        val primerRegistro = repository.obtenerPorId(1)
        assertNotNull(primerRegistro)
        assertEquals(3, primerRegistro?.ejemplares?.size)
    }
}
