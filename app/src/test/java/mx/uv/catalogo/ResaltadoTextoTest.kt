package mx.uv.catalogo

import androidx.compose.ui.graphics.Color
import mx.uv.catalogo.ui.components.resaltarTerminos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResaltadoTextoTest {

    @Test
    fun resaltarTerminos_ignoraMayusculasYAcentos() {
        val resultado = resaltarTerminos(
            texto = "Ética y legislación médica",
            terminos = listOf("etica", "MEDICA"),
            colorFondo = Color.Yellow,
            colorTexto = Color.Black
        )

        assertEquals("Ética y legislación médica", resultado.text)
        assertEquals(2, resultado.spanStyles.size)

        val primerSpan = resultado.spanStyles[0]
        assertEquals("Ética", resultado.text.substring(primerSpan.start, primerSpan.end))

        val segundoSpan = resultado.spanStyles[1]
        assertEquals("médica", resultado.text.substring(segundoSpan.start, segundoSpan.end))
    }

    @Test
    fun resaltarTerminos_sinTerminosDevuelveTextoSinEstilos() {
        val resultado = resaltarTerminos(
            texto = "Programación con Kotlin",
            terminos = listOf("   ", ""),
            colorFondo = Color.Yellow,
            colorTexto = Color.Black
        )
        assertTrue(resultado.spanStyles.isEmpty())
    }
}
