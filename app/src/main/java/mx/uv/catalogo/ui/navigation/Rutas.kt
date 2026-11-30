package mx.uv.catalogo.ui.navigation

object Rutas {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val PRINCIPAL = "principal"
    const val INICIO = "inicio"
    const val RECURSOS = "recursos"
    const val RECURSOS_TIPOS = "recursos/tipos"
    const val RECURSOS_DIRECTORIO = "recursos/directorio"
    const val RECURSOS_GUIA = "recursos/guia"
    const val AVANZADA = "avanzada"
    const val HISTORIAL = "historial"
    const val CONTACTO = "contacto"
    const val RESULTADOS = "resultados"
    const val DETALLE = "detalle/{id}"

    fun detalle(id: Int): String = "detalle/$id"
}
