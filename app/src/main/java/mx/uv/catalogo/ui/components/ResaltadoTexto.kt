package mx.uv.catalogo.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import mx.uv.catalogo.domain.search.normalizarTexto

fun resaltarTerminos(
    texto: String,
    terminos: List<String>,
    colorFondo: Color,
    colorTexto: Color
): AnnotatedString {
    val terminosNormalizados = terminos
        .map { normalizarTexto(it) }
        .filter { it.isNotEmpty() }
        .distinct()

    if (texto.isEmpty() || terminosNormalizados.isEmpty()) {
        return AnnotatedString(texto)
    }

    val normBuilder = StringBuilder()
    val mapaIndiceOriginal = mutableListOf<Int>()

    for (i in texto.indices) {
        val fragmentoNorm = normalizarTexto(texto[i].toString())
        for (ch in fragmentoNorm) {
            normBuilder.append(ch)
            mapaIndiceOriginal.add(i)
        }
    }

    val textoNorm = normBuilder.toString()
    if (textoNorm.isEmpty()) return AnnotatedString(texto)

    val rangos = mutableListOf<IntRange>()
    for (termino in terminosNormalizados) {
        var inicio = 0
        while (inicio <= textoNorm.length - termino.length) {
            val indiceMatch = textoNorm.indexOf(termino, startIndex = inicio)
            if (indiceMatch < 0) break
            val finMatch = indiceMatch + termino.length - 1
            val origInicio = mapaIndiceOriginal[indiceMatch]
            val origFin = mapaIndiceOriginal[finMatch] + 1
            rangos.add(origInicio until origFin)
            inicio = indiceMatch + termino.length
        }
    }

    if (rangos.isEmpty()) return AnnotatedString(texto)

    val rangosOrdenados = rangos.sortedBy { it.first }
    val rangosFusionados = mutableListOf<IntRange>()
    for (rango in rangosOrdenados) {
        val ultimo = rangosFusionados.lastOrNull()
        if (ultimo != null && rango.first <= ultimo.last + 1) {
            rangosFusionados[rangosFusionados.lastIndex] =
                ultimo.first..maxOf(ultimo.last, rango.last)
        } else {
            rangosFusionados.add(rango)
        }
    }

    return buildAnnotatedString {
        append(texto)
        for (rango in rangosFusionados) {
            addStyle(
                style = SpanStyle(
                    background = colorFondo,
                    color = colorTexto,
                    fontWeight = FontWeight.SemiBold
                ),
                start = rango.first,
                end = rango.last + 1
            )
        }
    }
}
