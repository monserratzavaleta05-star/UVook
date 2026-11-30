package mx.uv.catalogo

import mx.uv.catalogo.domain.export.generarBibTeX
import mx.uv.catalogo.domain.model.Registro
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BibTexGeneratorTest {

    @Test
    fun generarBibTeX_libroGeneraEntradaBook() {
        val libro = Registro(
            id = 1,
            titulo = "Programación con Kotlin",
            autor = "Jiménez Hernández, Carlos Alberto",
            editorial = "Editorial Universidad Veracruzana",
            anio = 2023,
            tipoItem = "Libro",
            signatura = "QA76.73 .J56 2023",
            isbn = "978-607-502-912-2",
            issn = "",
            serie = "Serie Ingeniería",
            idioma = "Español",
            resumen = "Manual de Kotlin.",
            temas = listOf("Kotlin", "Android", "Programación"),
            fechaAdquisicion = "2026-11-12",
            popularidad = 95
        )

        val bibtex = generarBibTeX(libro)

        assertTrue(bibtex.startsWith("@book{jimenez2023,"))
        assertTrue(bibtex.contains("author = {Jiménez Hernández, Carlos Alberto}"))
        assertTrue(bibtex.contains("title = {Programación con Kotlin}"))
        assertTrue(bibtex.contains("publisher = {Editorial Universidad Veracruzana}"))
        assertTrue(bibtex.contains("year = {2023}"))
        assertTrue(bibtex.contains("series = {Serie Ingeniería}"))
        assertTrue(bibtex.contains("isbn = {978-607-502-912-2}"))
        assertTrue(bibtex.contains("note = {Signatura: QA76.73 .J56 2023}"))
        assertFalse(bibtex.contains("school ="))
        assertTrue(bibtex.endsWith("}"))
    }

    @Test
    fun generarBibTeX_tesisGeneraEntradaPhdThesis() {
        val tesis = Registro(
            id = 11,
            titulo = "Arquitectura móvil offline-first",
            autor = "Mendoza Vázquez, Laura Patricia",
            editorial = "Universidad Veracruzana",
            anio = 2024,
            tipoItem = "Tesis",
            signatura = "QA76.76 .A65 M46 2024",
            isbn = "",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Tesis de licenciatura.",
            temas = listOf("Android", "Offline", "Tesis"),
            fechaAdquisicion = "2026-11-19",
            popularidad = 82
        )

        val bibtex = generarBibTeX(tesis)

        assertTrue(bibtex.startsWith("@phdthesis{mendoza2024,"))
        assertTrue(bibtex.contains("author = {Mendoza Vázquez, Laura Patricia}"))
        assertTrue(bibtex.contains("school = {Universidad Veracruzana}"))
        assertTrue(bibtex.contains("year = {2024}"))
        assertFalse(bibtex.contains("publisher ="))
        assertFalse(bibtex.contains("isbn ="))
        assertFalse(bibtex.contains("series ="))
    }
}
