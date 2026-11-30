package mx.uv.catalogo

import mx.uv.catalogo.data.local.mapper.toDomain
import mx.uv.catalogo.data.seed.SeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedDataTest {

    @Test
    fun datosSemillaCumplenRestricciones() {
        val registros = SeedData.registros
        val ejemplares = SeedData.ejemplares

        assertEquals(20, registros.size)
        assertEquals(10, registros.count { it.tipoItem == "Libro" })
        assertEquals(4, registros.count { it.tipoItem == "Tesis" })
        assertEquals(3, registros.count { it.tipoItem == "Recurso electrónico" })
        assertEquals(3, registros.count { it.tipoItem == "Publicación periódica" })

        val idiomas = registros.map { it.idioma }.toSet()
        assertTrue(idiomas.containsAll(listOf("Español", "Inglés", "Francés")))

        registros.forEach { r ->
            assertTrue("Año fuera de rango en ${r.id}", r.anio in 1985..2024)
            val temas = r.toDomain().temas
            assertTrue("Cantidad de temas inválida en ${r.id}", temas.size in 3..4)
            val cantEjemplares = ejemplares.count { it.registroId == r.id }
            assertTrue("Cantidad de ejemplares inválida en ${r.id}", cantEjemplares in 1..3)
        }

        val bibliotecasPermitidas = setOf(
            "USBI Xalapa",
            "USBI Veracruz",
            "Biblioteca Central",
            "Facultad de Medicina",
            "Facultad de Derecho",
            "Instituto de Antropología"
        )
        val coleccionesPermitidas = setOf("General", "Consulta", "Reserva", "Tesis")
        val estadosPermitidos = setOf("Disponible", "Prestado", "Solo consulta")

        assertEquals(bibliotecasPermitidas, ejemplares.map { it.biblioteca }.toSet())
        ejemplares.forEach { e ->
            assertTrue(e.coleccion in coleccionesPermitidas)
            assertTrue(e.estado in estadosPermitidos)
        }
    }
}
