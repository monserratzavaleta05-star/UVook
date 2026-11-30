package mx.uv.catalogo.domain.model

data class RegistroCompleto(
    val registro: Registro,
    val ejemplares: List<Ejemplar>
)
