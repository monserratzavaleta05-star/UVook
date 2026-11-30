package mx.uv.catalogo.domain.model

data class Ejemplar(
    val id: Int,
    val registroId: Int,
    val biblioteca: String,
    val coleccion: String,
    val numeroEjemplar: String,
    val estado: String
)
