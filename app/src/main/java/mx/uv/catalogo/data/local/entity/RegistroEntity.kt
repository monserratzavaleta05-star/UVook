package mx.uv.catalogo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registros")
data class RegistroEntity(
    @PrimaryKey val id: Int,
    val titulo: String,
    val autor: String,
    val editorial: String,
    val anio: Int,
    val tipoItem: String,
    val signatura: String,
    val isbn: String,
    val issn: String,
    val serie: String,
    val idioma: String,
    val resumen: String,
    val temas: String,
    val fechaAdquisicion: String,
    val popularidad: Int
)
