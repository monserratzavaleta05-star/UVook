package mx.uv.catalogo.domain.search

import mx.uv.catalogo.domain.model.Registro
import mx.uv.catalogo.domain.model.RegistroCompleto
import java.text.Normalizer

private val REGEX_DIACRITICOS = "\\p{InCombiningDiacriticalMarks}+".toRegex()
private val ESTADOS_DISPONIBLES = setOf("Disponible", "Solo consulta")

fun normalizarTexto(texto: String): String {
    val descompuesto = Normalizer.normalize(texto, Normalizer.Form.NFD)
    return descompuesto
        .replace(REGEX_DIACRITICOS, "")
        .lowercase()
        .trim()
}

fun evaluarConsulta(registro: Registro, filas: List<FilaConsulta>): Boolean {
    val filasActivas = filas.filter { it.texto.isNotBlank() }
    if (filasActivas.isEmpty()) return true

    var resultado = coincideFila(registro, filasActivas.first())
    for (fila in filasActivas.drop(1)) {
        val coincide = coincideFila(registro, fila)
        resultado = when (fila.operador) {
            Operador.Y -> resultado && coincide
            Operador.O -> resultado || coincide
            Operador.NO -> resultado && !coincide
        }
    }
    return resultado
}

private fun coincideFila(registro: Registro, fila: FilaConsulta): Boolean {
    val consulta = normalizarTexto(fila.texto)
    if (consulta.isEmpty()) return true

    return when (fila.campo) {
        CampoBusqueda.PALABRA_CLAVE -> {
            normalizarTexto(registro.titulo).contains(consulta) ||
                normalizarTexto(registro.autor).contains(consulta) ||
                registro.temas.any { normalizarTexto(it).contains(consulta) } ||
                normalizarTexto(registro.editorial).contains(consulta) ||
                normalizarTexto(registro.resumen).contains(consulta)
        }
        CampoBusqueda.TITULO -> normalizarTexto(registro.titulo).contains(consulta)
        CampoBusqueda.AUTOR -> normalizarTexto(registro.autor).contains(consulta)
        CampoBusqueda.TEMA -> registro.temas.any { normalizarTexto(it).contains(consulta) }
        CampoBusqueda.ISBN -> normalizarTexto(registro.isbn).contains(consulta)
        CampoBusqueda.EDITOR -> normalizarTexto(registro.editorial).contains(consulta)
    }
}

fun parsearRango(texto: String): RangoAnios? {
    val limpio = texto.trim()
    if (limpio.isEmpty()) return null

    if ('-' !in limpio) {
        val anio = parsearAnioPositivo(limpio) ?: return null
        return RangoAnios(desde = anio, hasta = anio)
    }

    val partes = limpio.split('-')
    if (partes.size != 2) return null

    val izq = partes[0].trim()
    val der = partes[1].trim()
    if (izq.isEmpty() && der.isEmpty()) return null

    val desde = if (izq.isEmpty()) null else parsearAnioPositivo(izq) ?: return null
    val hasta = if (der.isEmpty()) null else parsearAnioPositivo(der) ?: return null

    if (desde != null && hasta != null && desde > hasta) return null

    return RangoAnios(desde = desde, hasta = hasta)
}

private fun parsearAnioPositivo(valor: String): Int? {
    if (valor.isEmpty() || !valor.all { it.isDigit() }) return null
    val numero = valor.toIntOrNull() ?: return null
    return numero.takeIf { it > 0 }
}

fun calcularFacetas(resultados: List<RegistroCompleto>): Facetas {
    val conteoAutores = mutableMapOf<String, Int>()
    val conteoTipos = mutableMapOf<String, Int>()
    val conteoBibliotecas = mutableMapOf<String, Int>()

    for (item in resultados) {
        val autor = item.registro.autor.trim()
        if (autor.isNotEmpty()) {
            conteoAutores[autor] = (conteoAutores[autor] ?: 0) + 1
        }

        val tipo = item.registro.tipoItem.trim()
        if (tipo.isNotEmpty()) {
            conteoTipos[tipo] = (conteoTipos[tipo] ?: 0) + 1
        }

        val bibliotecasDelRegistro = item.ejemplares
            .map { it.biblioteca.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        for (biblioteca in bibliotecasDelRegistro) {
            conteoBibliotecas[biblioteca] = (conteoBibliotecas[biblioteca] ?: 0) + 1
        }
    }

    return Facetas(
        autores = ordenarConteosDesc(conteoAutores),
        tiposItem = ordenarConteosDesc(conteoTipos),
        bibliotecas = ordenarConteosDesc(conteoBibliotecas)
    )
}

private fun ordenarConteosDesc(conteos: Map<String, Int>): Map<String, Int> {
    return conteos.entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .associate { it.key to it.value }
}

fun ejecutarBusqueda(
    catalogo: List<RegistroCompleto>,
    filas: List<FilaConsulta> = emptyList(),
    filtros: FiltrosBusqueda = FiltrosBusqueda(),
    orden: Orden = Orden.RELEVANCIA,
    facetasActivas: Map<TipoFaceta, String> = emptyMap()
): List<RegistroCompleto> {
    val rango = parsearRango(filtros.rangoTexto)
    val bibliotecaFiltro = filtros.biblioteca?.trim()?.takeIf { it.isNotEmpty() }

    val filtrados = catalogo.filter { item ->
        val registro = item.registro

        if (!evaluarConsulta(registro, filas)) return@filter false

        if (filtros.tiposItem.isNotEmpty() && registro.tipoItem !in filtros.tiposItem) {
            return@filter false
        }

        if (rango != null) {
            if (rango.desde != null && registro.anio < rango.desde) return@filter false
            if (rango.hasta != null && registro.anio > rango.hasta) return@filter false
        }

        val ejemplaresBiblioteca = if (bibliotecaFiltro != null) {
            item.ejemplares.filter { it.biblioteca == bibliotecaFiltro }
        } else {
            item.ejemplares
        }

        if (bibliotecaFiltro != null && ejemplaresBiblioteca.isEmpty()) {
            return@filter false
        }

        if (filtros.soloDisponibles && ejemplaresBiblioteca.none { it.estado in ESTADOS_DISPONIBLES }) {
            return@filter false
        }

        for ((tipoFaceta, valorFaceta) in facetasActivas) {
            val coincideFaceta = when (tipoFaceta) {
                TipoFaceta.AUTOR -> registro.autor == valorFaceta
                TipoFaceta.TIPO_ITEM -> registro.tipoItem == valorFaceta
                TipoFaceta.BIBLIOTECA -> item.ejemplares.any { it.biblioteca == valorFaceta }
            }
            if (!coincideFaceta) return@filter false
        }

        true
    }

    return when (orden) {
        Orden.RELEVANCIA -> filtrados.sortedWith(
            compareByDescending<RegistroCompleto> { it.registro.popularidad }
                .thenBy { normalizarTexto(it.registro.titulo) }
        )
        Orden.TITULO_AZ -> filtrados.sortedBy { normalizarTexto(it.registro.titulo) }
        Orden.AUTOR_AZ -> filtrados.sortedBy { normalizarTexto(it.registro.autor) }
        Orden.PUBLICACION_NUEVOS -> filtrados.sortedWith(
            compareByDescending<RegistroCompleto> { it.registro.anio }
                .thenByDescending { it.registro.popularidad }
        )
    }
}
