package mx.uv.catalogo.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class RegistroConEjemplares(
    @Embedded val registro: RegistroEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "registroId"
    )
    val ejemplares: List<EjemplarEntity>
)
