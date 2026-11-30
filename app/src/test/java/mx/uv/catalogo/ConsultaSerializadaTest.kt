package mx.uv.catalogo

import kotlinx.serialization.json.Json
import mx.uv.catalogo.domain.search.CampoBusqueda
import mx.uv.catalogo.domain.search.FiltrosBusqueda
import mx.uv.catalogo.domain.search.Operador
import mx.uv.catalogo.domain.search.Orden
import mx.uv.catalogo.domain.search.TipoFaceta
import mx.uv.catalogo.ui.viewmodel.ConsultaActual
import mx.uv.catalogo.ui.viewmodel.FilaConsultaDto
import mx.uv.catalogo.ui.viewmodel.ConsultaSerializada
import mx.uv.catalogo.domain.search.FilaConsulta
import org.junit.Assert.assertEquals
import org.junit.Test

class ConsultaSerializadaTest {

    @Test
    fun consultaSerializada_conservaCamposFiltrosYOrden() {
        val original = ConsultaActual(
            filas = listOf(
                FilaConsulta(CampoBusqueda.AUTOR, "García", Operador.Y),
                FilaConsulta(CampoBusqueda.TEMA, "Kotlin", Operador.NO)
            ),
            filtros = FiltrosBusqueda(
                tiposItem = setOf("Libro", "Tesis"),
                rangoTexto = "2010-2024",
                biblioteca = "USBI Xalapa",
                soloDisponibles = true
            ),
            orden = Orden.PUBLICACION_NUEVOS,
            facetasActivas = mapOf(TipoFaceta.AUTOR to "García")
        )

        val dto = ConsultaSerializada(
            filas = original.filas.map {
                FilaConsultaDto(it.campo.name, it.texto, it.operador.name)
            },
            tiposItem = original.filtros.tiposItem.toList(),
            rangoTexto = original.filtros.rangoTexto,
            biblioteca = original.filtros.biblioteca,
            soloDisponibles = original.filtros.soloDisponibles,
            orden = original.orden.name,
            facetasActivas = original.facetasActivas.mapKeys { it.key.name }
        )

        val json = Json.encodeToString(dto)
        val decodificado = Json.decodeFromString<ConsultaSerializada>(json)

        assertEquals(2, decodificado.filas.size)
        assertEquals("AUTOR", decodificado.filas[0].campo)
        assertEquals("NO", decodificado.filas[1].operador)
        assertEquals(listOf("Libro", "Tesis"), decodificado.tiposItem)
        assertEquals("2010-2024", decodificado.rangoTexto)
        assertEquals("USBI Xalapa", decodificado.biblioteca)
        assertEquals(true, decodificado.soloDisponibles)
        assertEquals("PUBLICACION_NUEVOS", decodificado.orden)
        assertEquals(mapOf("AUTOR" to "García"), decodificado.facetasActivas)
    }
}
