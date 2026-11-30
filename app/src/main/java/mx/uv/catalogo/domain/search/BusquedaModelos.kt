package mx.uv.catalogo.domain.search

enum class CampoBusqueda(val etiqueta: String) {
    PALABRA_CLAVE("Palabra clave"),
    TITULO("Título"),
    AUTOR("Autor"),
    TEMA("Tema"),
    ISBN("ISBN"),
    EDITOR("Editor")
}

enum class Operador(val etiqueta: String) {
    Y("y"),
    O("o"),
    NO("no")
}

data class FilaConsulta(
    val campo: CampoBusqueda = CampoBusqueda.PALABRA_CLAVE,
    val texto: String = "",
    val operador: Operador = Operador.Y
)

data class RangoAnios(
    val desde: Int?,
    val hasta: Int?
)

data class FiltrosBusqueda(
    val tiposItem: Set<String> = emptySet(),
    val rangoTexto: String = "",
    val biblioteca: String? = null,
    val soloDisponibles: Boolean = false
)

enum class Orden(val etiqueta: String) {
    RELEVANCIA("Relevancia"),
    TITULO_AZ("Título A-Z"),
    AUTOR_AZ("Autor A-Z"),
    PUBLICACION_NUEVOS("Publicación: nuevos a viejos")
}

enum class TipoFaceta(val etiqueta: String) {
    AUTOR("Autor"),
    TIPO_ITEM("Tipo de ítem"),
    BIBLIOTECA("Biblioteca")
}

data class Facetas(
    val autores: Map<String, Int>,
    val tiposItem: Map<String, Int>,
    val bibliotecas: Map<String, Int>
)
