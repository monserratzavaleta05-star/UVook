package mx.uv.catalogo.domain.model

data class Registro(
    val id: Int,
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
    val temas: List<String>,
    val fechaAdquisicion: String,
    val popularidad: Int
)
