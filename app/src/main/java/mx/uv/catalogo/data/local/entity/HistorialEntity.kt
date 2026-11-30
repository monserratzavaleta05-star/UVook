package mx.uv.catalogo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "historial")
data class HistorialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fechaHora: Long,
    val descripcion: String,
    val consultaJson: String,
    val totalResultados: Int
)
