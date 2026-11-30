package mx.uv.catalogo.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import mx.uv.catalogo.data.local.dao.HistorialDao
import mx.uv.catalogo.data.local.dao.RegistroDao
import mx.uv.catalogo.data.local.entity.EjemplarEntity
import mx.uv.catalogo.data.local.entity.HistorialEntity
import mx.uv.catalogo.data.local.entity.RegistroEntity
import mx.uv.catalogo.data.seed.SeedData

@Database(
    entities = [
        RegistroEntity::class,
        EjemplarEntity::class,
        HistorialEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun registroDao(): RegistroDao
    abstract fun historialDao(): HistorialDao

    suspend fun precargarSiEstaVacia() {
        val dao = registroDao()
        if (dao.contarRegistros() == 0) {
            dao.insertarRegistros(SeedData.registros)
            dao.insertarEjemplares(SeedData.ejemplares)
        }
    }

    companion object {
        private const val NOMBRE_BD = "catalogo_uv.db"

        @Volatile
        private var instancia: AppDatabase? = null

        fun obtenerInstancia(context: Context): AppDatabase {
            return instancia ?: synchronized(this) {
                instancia ?: construirBaseDatos(context.applicationContext).also {
                    instancia = it
                }
            }
        }

        private fun construirBaseDatos(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                NOMBRE_BD
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        insertarDatosSemilla(db)
                    }
                })
                .build()
        }

        private fun insertarDatosSemilla(db: SupportSQLiteDatabase) {
            db.beginTransaction()
            try {
                SeedData.registros.forEach { r ->
                    val valores = ContentValues().apply {
                        put("id", r.id)
                        put("titulo", r.titulo)
                        put("autor", r.autor)
                        put("editorial", r.editorial)
                        put("anio", r.anio)
                        put("tipoItem", r.tipoItem)
                        put("signatura", r.signatura)
                        put("isbn", r.isbn)
                        put("issn", r.issn)
                        put("serie", r.serie)
                        put("idioma", r.idioma)
                        put("resumen", r.resumen)
                        put("temas", r.temas)
                        put("fechaAdquisicion", r.fechaAdquisicion)
                        put("popularidad", r.popularidad)
                    }
                    db.insert("registros", SQLiteDatabase.CONFLICT_REPLACE, valores)
                }

                SeedData.ejemplares.forEach { e ->
                    val valores = ContentValues().apply {
                        put("id", e.id)
                        put("registroId", e.registroId)
                        put("biblioteca", e.biblioteca)
                        put("coleccion", e.coleccion)
                        put("numeroEjemplar", e.numeroEjemplar)
                        put("estado", e.estado)
                    }
                    db.insert("ejemplares", SQLiteDatabase.CONFLICT_REPLACE, valores)
                }

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }
}
