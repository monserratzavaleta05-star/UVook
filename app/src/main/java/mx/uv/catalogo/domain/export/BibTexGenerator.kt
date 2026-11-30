package mx.uv.catalogo.domain.export

import mx.uv.catalogo.domain.model.Registro
import mx.uv.catalogo.domain.search.normalizarTexto

fun generarBibTeX(registro: Registro): String {
    val tipoEntrada = if (registro.tipoItem == "Tesis") "phdthesis" else "book"
    val clave = construirClaveCita(registro)

    val campos = mutableListOf<Pair<String, String>>()
    if (registro.autor.isNotBlank()) {
        campos.add("author" to registro.autor)
    }
    if (registro.titulo.isNotBlank()) {
        campos.add("title" to registro.titulo)
    }
    if (registro.editorial.isNotBlank()) {
        val claveEditorial = if (tipoEntrada == "phdthesis") "school" else "publisher"
        campos.add(claveEditorial to registro.editorial)
    }
    campos.add("year" to registro.anio.toString())

    if (registro.serie.isNotBlank()) {
        campos.add("series" to registro.serie)
    }
    if (registro.isbn.isNotBlank()) {
        campos.add("isbn" to registro.isbn)
    }
    if (registro.issn.isNotBlank()) {
        campos.add("issn" to registro.issn)
    }
    if (registro.signatura.isNotBlank()) {
        campos.add("note" to "Signatura: ${registro.signatura}")
    }

    return buildString {
        append("@$tipoEntrada{$clave,\n")
        campos.forEachIndexed { indice, (nombre, valor) ->
            val coma = if (indice < campos.lastIndex) "," else ""
            append("  $nombre = {$valor}$coma\n")
        }
        append("}")
    }
}

private fun construirClaveCita(registro: Registro): String {
    val primerTokenAutor = normalizarTexto(registro.autor)
        .split(',', ' ')
        .firstOrNull { it.isNotBlank() }
        .orEmpty()
        .filter { it.isLetterOrDigit() }

    val base = if (primerTokenAutor.isNotEmpty()) primerTokenAutor else "uv${registro.id}"
    return "$base${registro.anio}"
}
