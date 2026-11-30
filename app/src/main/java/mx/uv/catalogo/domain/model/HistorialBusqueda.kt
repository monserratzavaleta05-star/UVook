package mx.uv.catalogo.domain.model

data class HistorialBusqueda(
    val id: Int = 0,
    val fechaHora: Long,
    val descripcion: String,
    val consultaJson: String,
    val totalResultados: Int
)
