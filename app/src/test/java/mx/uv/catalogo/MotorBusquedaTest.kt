package mx.uv.catalogo

import mx.uv.catalogo.domain.model.Ejemplar
import mx.uv.catalogo.domain.model.Registro
import mx.uv.catalogo.domain.model.RegistroCompleto
import mx.uv.catalogo.domain.search.CampoBusqueda
import mx.uv.catalogo.domain.search.FilaConsulta
import mx.uv.catalogo.domain.search.FiltrosBusqueda
import mx.uv.catalogo.domain.search.Operador
import mx.uv.catalogo.domain.search.Orden
import mx.uv.catalogo.domain.search.RangoAnios
import mx.uv.catalogo.domain.search.calcularFacetas
import mx.uv.catalogo.domain.search.ejecutarBusqueda
import mx.uv.catalogo.domain.search.evaluarConsulta
import mx.uv.catalogo.domain.search.parsearRango
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorBusquedaTest {

    private val catalogoPrueba: List<RegistroCompleto> = listOf(
        RegistroCompleto(
            registro = Registro(
                id = 1,
                titulo = "Álgebra lineal aplicada",
                autor = "García López, Ana",
                editorial = "Editorial UV",
                anio = 2020,
                tipoItem = "Libro",
                signatura = "QA184 .G37 2020",
                isbn = "978-607-100-001-1",
                issn = "",
                serie = "Textos Universitarios",
                idioma = "Español",
                resumen = "Introducción a espacios vectoriales y matrices en ingeniería.",
                temas = listOf("Matemáticas", "Álgebra", "Ingeniería"),
                fechaAdquisicion = "2023-05-10",
                popularidad = 70
            ),
            ejemplares = listOf(
                Ejemplar(1, 1, "USBI Xalapa", "General", "Ej. 1", "Disponible"),
                Ejemplar(2, 1, "Biblioteca Central", "Reserva", "Ej. 2", "Prestado")
            )
        ),
        RegistroCompleto(
            registro = Registro(
                id = 2,
                titulo = "Ética y legislación médica",
                autor = "Pérez Soto, Carlos",
                editorial = "Porrúa",
                anio = 1987,
                tipoItem = "Libro",
                signatura = "R724 .P47 1987",
                isbn = "978-607-100-002-8",
                issn = "",
                serie = "",
                idioma = "Español",
                resumen = "Bioética y responsabilidad profesional en medicina.",
                temas = listOf("Bioética", "Medicina", "Derecho"),
                fechaAdquisicion = "2020-02-14",
                popularidad = 95
            ),
            ejemplares = listOf(
                Ejemplar(3, 2, "Facultad de Medicina", "Reserva", "Ej. 1", "Solo consulta"),
                Ejemplar(4, 2, "USBI Xalapa", "General", "Ej. 2", "Prestado")
            )
        ),
        RegistroCompleto(
            registro = Registro(
                id = 3,
                titulo = "Diseño de compiladores en Kotlin",
                autor = "García López, Ana",
                editorial = "McGraw-Hill",
                anio = 2008,
                tipoItem = "Recurso electrónico",
                signatura = "QA76.76 .C65 G37 2008",
                isbn = "978-607-100-003-5",
                issn = "",
                serie = "",
                idioma = "Español",
                resumen = "Análisis léxico, sintáctico y generación de código.",
                temas = listOf("Compiladores", "Kotlin", "Programación"),
                fechaAdquisicion = "2024-01-20",
                popularidad = 85
            ),
            ejemplares = listOf(
                Ejemplar(5, 3, "USBI Xalapa", "General", "Acceso 1", "Disponible")
            )
        ),
        RegistroCompleto(
            registro = Registro(
                id = 4,
                titulo = "Historia del puerto de Veracruz",
                autor = "Alonso Méndez, Beatriz",
                editorial = "Editorial UV",
                anio = 2000,
                tipoItem = "Tesis",
                signatura = "F1391 .V4 A46 2000",
                isbn = "",
                issn = "",
                serie = "",
                idioma = "Español",
                resumen = "Evolución portuaria y comercio marítimo en el siglo XIX.",
                temas = listOf("Historia", "Veracruz", "Comercio"),
                fechaAdquisicion = "2021-09-01",
                popularidad = 60
            ),
            ejemplares = listOf(
                Ejemplar(6, 4, "USBI Veracruz", "Tesis", "Ej. 1", "Prestado")
            )
        ),
        RegistroCompleto(
            registro = Registro(
                id = 5,
                titulo = "Revista de Antropología Mexicana",
                autor = "Instituto de Antropología UV",
                editorial = "Editorial UV",
                anio = 2005,
                tipoItem = "Publicación periódica",
                signatura = "GN1 .R48 2005",
                isbn = "",
                issn = "0185-9999",
                serie = "",
                idioma = "Español",
                resumen = "Artículos sobre etnografía y arqueología regional.",
                temas = listOf("Antropología", "Etnografía", "Veracruz"),
                fechaAdquisicion = "2022-03-11",
                popularidad = 50
            ),
            ejemplares = listOf(
                Ejemplar(7, 5, "Instituto de Antropología", "Consulta", "Núm. 12", "Solo consulta"),
                Ejemplar(8, 5, "USBI Veracruz", "Consulta", "Núm. 12", "Disponible")
            )
        ),
        RegistroCompleto(
            registro = Registro(
                id = 6,
                titulo = "Bases de datos distribuidas",
                autor = "Zapata Ruiz, Elena",
                editorial = "Alfaomega",
                anio = 2024,
                tipoItem = "Libro",
                signatura = "QA76.9 .D3 Z37 2024",
                isbn = "978-607-100-006-6",
                issn = "",
                serie = "",
                idioma = "Español",
                resumen = "Replicación, particionamiento y consistencia en sistemas modernos.",
                temas = listOf("Bases de datos", "Sistemas distribuidos", "Programación"),
                fechaAdquisicion = "2026-11-01",
                popularidad = 80
            ),
            ejemplares = listOf(
                Ejemplar(9, 6, "USBI Xalapa", "General", "Ej. 1", "Prestado"),
                Ejemplar(10, 6, "Biblioteca Central", "General", "Ej. 2", "Prestado")
            )
        )
    )

    @Test
    fun motorBooleano_autorYTema_conOperadorY() {
        val filas = listOf(
            FilaConsulta(CampoBusqueda.AUTOR, "García López", Operador.NO), // primer operador ignorado
            FilaConsulta(CampoBusqueda.TEMA, "Kotlin", Operador.Y)
        )
        val ids = catalogoPrueba.filter { evaluarConsulta(it.registro, filas) }.map { it.registro.id }
        assertEquals(listOf(3), ids)
    }

    @Test
    fun motorBooleano_tituloOTitulo_conOperadorO() {
        val filas = listOf(
            FilaConsulta(CampoBusqueda.TITULO, "Álgebra", Operador.Y),
            FilaConsulta(CampoBusqueda.TITULO, "compiladores", Operador.O)
        )
        val ids = catalogoPrueba.filter { evaluarConsulta(it.registro, filas) }.map { it.registro.id }
        assertEquals(listOf(1, 3), ids)
    }

    @Test
    fun motorBooleano_palabraClaveNoTema_conOperadorNo() {
        val filas = listOf(
            FilaConsulta(CampoBusqueda.PALABRA_CLAVE, "Veracruz", Operador.Y),
            FilaConsulta(CampoBusqueda.TEMA, "Etnografía", Operador.NO)
        )
        val ids = catalogoPrueba.filter { evaluarConsulta(it.registro, filas) }.map { it.registro.id }
        assertEquals(listOf(4), ids)
    }

    @Test
    fun motorBooleano_combinacionIzquierdaADerecha() {
        // (Editorial UV) Y (Veracruz) O (Kotlin) NO (Antropología)
        // Registro 1: F && F || F && !F -> false
        // Registro 3: F && F || T && !F -> true
        // Registro 4: T && T || F && !F -> true
        // Registro 5: T && T || F && !T -> false
        val filas = listOf(
            FilaConsulta(CampoBusqueda.EDITOR, "Editorial UV", Operador.Y),
            FilaConsulta(CampoBusqueda.PALABRA_CLAVE, "Veracruz", Operador.Y),
            FilaConsulta(CampoBusqueda.TEMA, "Kotlin", Operador.O),
            FilaConsulta(CampoBusqueda.TEMA, "Antropología", Operador.NO)
        )
        val ids = catalogoPrueba.filter { evaluarConsulta(it.registro, filas) }.map { it.registro.id }
        assertEquals(listOf(3, 4), ids)
    }

    @Test
    fun motorBooleano_sinDistinguirAcentosNiMayusculas() {
        val libroAlgebra = catalogoPrueba[0].registro
        val libroEtica = catalogoPrueba[1].registro

        assertTrue(
            evaluarConsulta(
                libroAlgebra,
                listOf(FilaConsulta(CampoBusqueda.TITULO, "ALGEBRA", Operador.Y))
            )
        )
        assertTrue(
            evaluarConsulta(
                libroAlgebra,
                listOf(FilaConsulta(CampoBusqueda.AUTOR, "garcia lopez", Operador.Y))
            )
        )
        assertTrue(
            evaluarConsulta(
                libroEtica,
                listOf(FilaConsulta(CampoBusqueda.TITULO, "etica", Operador.Y))
            )
        )
        assertFalse(
            evaluarConsulta(
                libroEtica,
                listOf(
                    FilaConsulta(CampoBusqueda.PALABRA_CLAVE, "medicina", Operador.Y),
                    FilaConsulta(CampoBusqueda.TEMA, "bioetica", Operador.NO)
                )
            )
        )
    }

    @Test
    fun motorBooleano_todasLasFilasVacias_devuelveTrue() {
        val filasVacias = listOf(
            FilaConsulta(CampoBusqueda.TITULO, "", Operador.Y),
            FilaConsulta(CampoBusqueda.AUTOR, "   ", Operador.NO)
        )
        assertTrue(catalogoPrueba.all { evaluarConsulta(it.registro, filasVacias) })
        assertTrue(catalogoPrueba.all { evaluarConsulta(it.registro, emptyList()) })
    }

    @Test
    fun parserRangos_casosValidosEInvalidos() {
        assertEquals(RangoAnios(1999, 2001), parsearRango("1999-2001"))
        assertEquals(RangoAnios(null, 1987), parsearRango("-1987"))
        assertEquals(RangoAnios(2008, null), parsearRango("2008-"))
        assertEquals(RangoAnios(2005, 2005), parsearRango("2005"))

        assertNull(parsearRango(""))
        assertNull(parsearRango("   "))
        assertNull(parsearRango("abc"))
        assertNull(parsearRango("2001-1999"))
        assertNull(parsearRango("-"))
        assertNull(parsearRango("1999-2000-2001"))
    }

    @Test
    fun filtros_disponibilidadConYSinBiblioteca() {
        val disponiblesGlobal = ejecutarBusqueda(
            catalogo = catalogoPrueba,
            filtros = FiltrosBusqueda(soloDisponibles = true),
            orden = Orden.TITULO_AZ
        )
        // Incluyen Disponible y Solo consulta: 1, 3, 2, 5 (ordenados por Título A-Z: 1, 3, 2, 5)
        assertEquals(listOf(1, 3, 2, 5), disponiblesGlobal.map { it.registro.id })

        val disponiblesXalapa = ejecutarBusqueda(
            catalogo = catalogoPrueba,
            filtros = FiltrosBusqueda(
                biblioteca = "USBI Xalapa",
                soloDisponibles = true
            ),
            orden = Orden.TITULO_AZ
        )
        // En USBI Xalapa, el registro 2 y 6 están "Prestado", solo quedan 1 y 3
        assertEquals(listOf(1, 3), disponiblesXalapa.map { it.registro.id })

        val todosXalapa = ejecutarBusqueda(
            catalogo = catalogoPrueba,
            filtros = FiltrosBusqueda(
                biblioteca = "USBI Xalapa",
                soloDisponibles = false
            ),
            orden = Orden.TITULO_AZ
        )
        assertEquals(listOf(1, 6, 3, 2), todosXalapa.map { it.registro.id })
    }

    @Test
    fun filtros_tipoItemYRangoAnios() {
        val resultados = ejecutarBusqueda(
            catalogo = catalogoPrueba,
            filtros = FiltrosBusqueda(
                tiposItem = setOf("Libro", "Tesis"),
                rangoTexto = "1987-2020"
            )
        )
        assertEquals(setOf(1, 2, 4), resultados.map { it.registro.id }.toSet())

        val hasta1987 = ejecutarBusqueda(
            catalogo = catalogoPrueba,
            filtros = FiltrosBusqueda(rangoTexto = "-1987")
        )
        assertEquals(listOf(2), hasta1987.map { it.registro.id })

        val desde2008 = ejecutarBusqueda(
            catalogo = catalogoPrueba,
            filtros = FiltrosBusqueda(rangoTexto = "2008-")
        )
        assertEquals(setOf(1, 3, 6), desde2008.map { it.registro.id }.toSet())

        val exacto2005 = ejecutarBusqueda(
            catalogo = catalogoPrueba,
            filtros = FiltrosBusqueda(rangoTexto = "2005")
        )
        assertEquals(listOf(5), exacto2005.map { it.registro.id })
    }

    @Test
    fun ordenamiento_cuatroReglas() {
        val porRelevancia = ejecutarBusqueda(catalogoPrueba, orden = Orden.RELEVANCIA)
        assertEquals(listOf(2, 3, 6, 1, 4, 5), porRelevancia.map { it.registro.id })

        val porTituloAz = ejecutarBusqueda(catalogoPrueba, orden = Orden.TITULO_AZ)
        assertEquals(listOf(1, 6, 3, 2, 4, 5), porTituloAz.map { it.registro.id })

        val porAutorAz = ejecutarBusqueda(catalogoPrueba, orden = Orden.AUTOR_AZ)
        assertEquals(listOf(4, 1, 3, 5, 2, 6), porAutorAz.map { it.registro.id })

        val porPublicacionNuevos = ejecutarBusqueda(catalogoPrueba, orden = Orden.PUBLICACION_NUEVOS)
        assertEquals(listOf(6, 1, 3, 5, 4, 2), porPublicacionNuevos.map { it.registro.id })
    }

    @Test
    fun facetas_cuentanSobreResultadosFiltrados() {
        val filtrados = ejecutarBusqueda(
            catalogo = catalogoPrueba,
            filtros = FiltrosBusqueda(tiposItem = setOf("Libro"))
        )
        assertEquals(3, filtrados.size)

        val facetas = calcularFacetas(filtrados)

        assertEquals(mapOf("Libro" to 3), facetas.tiposItem)
        assertEquals(
            mapOf(
                "García López, Ana" to 1,
                "Pérez Soto, Carlos" to 1,
                "Zapata Ruiz, Elena" to 1
            ),
            facetas.autores
        )
        assertEquals(
            mapOf(
                "USBI Xalapa" to 3,
                "Biblioteca Central" to 2,
                "Facultad de Medicina" to 1
            ),
            facetas.bibliotecas
        )
        // Verificar orden descendente por conteo en bibliotecas
        assertEquals(listOf(3, 2, 1), facetas.bibliotecas.values.toList())
    }
}
