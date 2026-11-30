package mx.uv.catalogo.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ejemplares",
    foreignKeys = [
        ForeignKey(
            entity = RegistroEntity::class,
            parentColumns = ["id"],
            childColumns = ["registroId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["registroId"])]
)
data class EjemplarEntity(
    @PrimaryKey val id: Int,
    val registroId: Int,
    val biblioteca: String,
    val coleccion: String,
    val numeroEjemplar: String,
    val estado: String
)
