package mx.uv.catalogo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import mx.uv.catalogo.domain.model.HistorialBusqueda
import mx.uv.catalogo.domain.model.RegistroCompleto
import mx.uv.catalogo.domain.repository.CatalogoRepository
import mx.uv.catalogo.domain.search.CampoBusqueda
import mx.uv.catalogo.domain.search.Facetas
import mx.uv.catalogo.domain.search.FilaConsulta
import mx.uv.catalogo.domain.search.FiltrosBusqueda
import mx.uv.catalogo.domain.search.Operador
import mx.uv.catalogo.domain.search.Orden
import mx.uv.catalogo.domain.search.TipoFaceta
import mx.uv.catalogo.domain.search.calcularFacetas
import mx.uv.catalogo.domain.search.ejecutarBusqueda

data class ConsultaActual(
    val filas: List<FilaConsulta> = listOf(FilaConsulta()),
    val filtros: FiltrosBusqueda = FiltrosBusqueda(),
    val orden: Orden = Orden.RELEVANCIA,
    val facetasActivas: Map<TipoFaceta, String> = emptyMap()
)

data class EstadoAvanzada(
    val filas: List<FilaConsulta> = List(3) { FilaConsulta() },
    val filtros: FiltrosBusqueda = FiltrosBusqueda(),
    val orden: Orden = Orden.RELEVANCIA
)

data class BusquedaUiState(
    val consultaActual: ConsultaActual = ConsultaActual(),
    val estadoAvanzada: EstadoAvanzada = EstadoAvanzada(),
    val resultados: List<RegistroCompleto> = emptyList(),
    val facetas: Facetas = Facetas(emptyMap(), emptyMap(), emptyMap()),
    val conteosPorTipo: Map<String, Int> = emptyMap(),
    val nuevasAdquisiciones: List<RegistroCompleto> = emptyList(),
    val historial: List<HistorialBusqueda> = emptyList(),
    val registroDetalle: RegistroCompleto? = null,
    val cargandoDetalle: Boolean = false,
    val resaltadoActivo: Boolean = true,
    val cargando: Boolean = true
)

@Serializable
data class FilaConsultaDto(
    val campo: String,
    val texto: String,
    val operador: String
)

@Serializable
data class ConsultaSerializada(
    val filas: List<FilaConsultaDto>,
    val tiposItem: List<String>,
    val rangoTexto: String,
    val biblioteca: String?,
    val soloDisponibles: Boolean,
    val orden: String,
    val facetasActivas: Map<String, String>
)

class BusquedaViewModel(
    private val repository: CatalogoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BusquedaUiState())
    val uiState: StateFlow<BusquedaUiState> = _uiState.asStateFlow()

    private var catalogoCompleto: List<RegistroCompleto> = emptyList()
    private var hayBusquedaActiva: Boolean = false

    init {
        viewModelScope.launch {
            repository.observarCatalogo().collect { lista ->
                catalogoCompleto = lista
                val recientes = lista
                    .sortedWith(
                        compareByDescending<RegistroCompleto> { it.registro.fechaAdquisicion }
                            .thenByDescending { it.registro.popularidad }
                    )
                    .take(8)

                val conteosTipo = TIPOS_ITEM_UV.associateWith { tipo ->
                    lista.count { it.registro.tipoItem == tipo }
                }

                _uiState.update { estado ->
                    val resultadosActualizados = if (hayBusquedaActiva) {
                        ejecutarBusqueda(
                            catalogo = lista,
                            filas = estado.consultaActual.filas,
                            filtros = estado.consultaActual.filtros,
                            orden = estado.consultaActual.orden,
                            facetasActivas = estado.consultaActual.facetasActivas
                        )
                    } else {
                        estado.resultados
                    }
                    val facetasActualizadas = if (hayBusquedaActiva) {
                        calcularFacetas(resultadosActualizados)
                    } else {
                        estado.facetas
                    }
                    estado.copy(
                        conteosPorTipo = conteosTipo,
                        nuevasAdquisiciones = recientes,
                        resultados = resultadosActualizados,
                        facetas = facetasActualizadas,
                        cargando = false
                    )
                }
            }
        }

        viewModelScope.launch {
            repository.observarHistorial().collect { listaHistorial ->
                _uiState.update { it.copy(historial = listaHistorial) }
            }
        }
    }

    fun buscarDesdeInicio(
        texto: String,
        campo: CampoBusqueda,
        biblioteca: String?
    ) {
        val consulta = ConsultaActual(
            filas = listOf(
                FilaConsulta(
                    campo = campo,
                    texto = texto,
                    operador = Operador.Y
                )
            ),
            filtros = FiltrosBusqueda(
                biblioteca = biblioteca?.takeIf { it.isNotBlank() }
            ),
            orden = Orden.RELEVANCIA,
            facetasActivas = emptyMap()
        )
        ejecutarYGuardar(consulta)
    }

    fun buscarPorEnlace(campo: CampoBusqueda, texto: String) {
        val consulta = ConsultaActual(
            filas = listOf(
                FilaConsulta(
                    campo = campo,
                    texto = texto,
                    operador = Operador.Y
                )
            ),
            filtros = FiltrosBusqueda(),
            orden = Orden.RELEVANCIA,
            facetasActivas = emptyMap()
        )
        ejecutarYGuardar(consulta)
    }

    fun buscarPorTipoMaterial(tipoItem: String) {
        val consulta = ConsultaActual(
            filas = listOf(FilaConsulta()),
            filtros = FiltrosBusqueda(tiposItem = setOf(tipoItem)),
            orden = Orden.RELEVANCIA,
            facetasActivas = emptyMap()
        )
        ejecutarYGuardar(consulta)
    }

    fun cargarDetalle(id: Int) {
        _uiState.update { it.copy(cargandoDetalle = true, registroDetalle = null) }
        viewModelScope.launch {
            val registro = repository.obtenerPorId(id)
            _uiState.update {
                it.copy(
                    registroDetalle = registro,
                    cargandoDetalle = false
                )
            }
        }
    }

    fun repetirBusquedaDesdeHistorial(item: HistorialBusqueda) {
        val consulta = runCatching {
            Json.decodeFromString<ConsultaSerializada>(item.consultaJson).toDomain()
        }.getOrElse {
            ConsultaActual(
                filas = listOf(
                    FilaConsulta(
                        campo = CampoBusqueda.PALABRA_CLAVE,
                        texto = item.descripcion,
                        operador = Operador.Y
                    )
                )
            )
        }
        _uiState.update { it.copy(resaltadoActivo = true) }
        recalcularResultados(consulta)
    }

    fun limpiarHistorial() {
        viewModelScope.launch {
            repository.eliminarHistorial()
        }
    }

    // --- Búsqueda avanzada ---

    fun actualizarFilaAvanzada(indice: Int, fila: FilaConsulta) {
        _uiState.update { estado ->
            val filas = estado.estadoAvanzada.filas.toMutableList()
            if (indice in filas.indices) {
                filas[indice] = fila
            }
            estado.copy(estadoAvanzada = estado.estadoAvanzada.copy(filas = filas))
        }
    }

    fun agregarFilaAvanzada() {
        _uiState.update { estado ->
            val filas = estado.estadoAvanzada.filas
            if (filas.size >= MAX_FILAS_AVANZADA) return@update estado
            estado.copy(
                estadoAvanzada = estado.estadoAvanzada.copy(
                    filas = filas + FilaConsulta()
                )
            )
        }
    }

    fun quitarFilaAvanzada(indice: Int = -1) {
        _uiState.update { estado ->
            val filas = estado.estadoAvanzada.filas
            if (filas.size <= MIN_FILAS_AVANZADA) return@update estado
            val indiceAEliminar = if (indice in filas.indices) indice else filas.lastIndex
            val nuevasFilas = filas.toMutableList().apply { removeAt(indiceAEliminar) }
            estado.copy(
                estadoAvanzada = estado.estadoAvanzada.copy(filas = nuevasFilas)
            )
        }
    }

    fun alternarTipoItemAvanzada(tipoItem: String) {
        _uiState.update { estado ->
            val actuales = estado.estadoAvanzada.filtros.tiposItem
            val nuevos = if (tipoItem in actuales) actuales - tipoItem else actuales + tipoItem
            estado.copy(
                estadoAvanzada = estado.estadoAvanzada.copy(
                    filtros = estado.estadoAvanzada.filtros.copy(tiposItem = nuevos)
                )
            )
        }
    }

    fun actualizarBibliotecaAvanzada(biblioteca: String?) {
        _uiState.update { estado ->
            estado.copy(
                estadoAvanzada = estado.estadoAvanzada.copy(
                    filtros = estado.estadoAvanzada.filtros.copy(
                        biblioteca = biblioteca?.takeIf { it.isNotBlank() }
                    )
                )
            )
        }
    }

    fun actualizarSoloDisponiblesAvanzada(soloDisponibles: Boolean) {
        _uiState.update { estado ->
            estado.copy(
                estadoAvanzada = estado.estadoAvanzada.copy(
                    filtros = estado.estadoAvanzada.filtros.copy(soloDisponibles = soloDisponibles)
                )
            )
        }
    }

    fun actualizarRangoAvanzada(rangoTexto: String) {
        _uiState.update { estado ->
            estado.copy(
                estadoAvanzada = estado.estadoAvanzada.copy(
                    filtros = estado.estadoAvanzada.filtros.copy(rangoTexto = rangoTexto)
                )
            )
        }
    }

    fun actualizarOrdenAvanzada(orden: Orden) {
        _uiState.update { estado ->
            estado.copy(
                estadoAvanzada = estado.estadoAvanzada.copy(orden = orden)
            )
        }
    }

    fun limpiarBusquedaAvanzada() {
        _uiState.update { estado ->
            estado.copy(estadoAvanzada = EstadoAvanzada())
        }
    }

    fun buscarDesdeAvanzada() {
        val avanzada = _uiState.value.estadoAvanzada
        val consulta = ConsultaActual(
            filas = avanzada.filas.map { it.copy() },
            filtros = avanzada.filtros.copy(
                biblioteca = avanzada.filtros.biblioteca?.takeIf { it.isNotBlank() },
                rangoTexto = avanzada.filtros.rangoTexto.trim()
            ),
            orden = avanzada.orden,
            facetasActivas = emptyMap()
        )
        ejecutarYGuardar(consulta)
    }

    // --- Refinamiento y orden en Resultados ---

    fun cambiarOrdenResultados(orden: Orden) {
        val nuevaConsulta = _uiState.value.consultaActual.copy(orden = orden)
        recalcularResultados(nuevaConsulta)
    }

    fun aplicarFaceta(tipo: TipoFaceta, valor: String) {
        val actuales = _uiState.value.consultaActual.facetasActivas.toMutableMap()
        if (actuales[tipo] == valor) {
            actuales.remove(tipo)
        } else {
            actuales[tipo] = valor
        }
        recalcularResultados(_uiState.value.consultaActual.copy(facetasActivas = actuales))
    }

    fun quitarFaceta(tipo: TipoFaceta) {
        val actuales = _uiState.value.consultaActual.facetasActivas - tipo
        recalcularResultados(_uiState.value.consultaActual.copy(facetasActivas = actuales))
    }

    fun quitarTipoItemFiltro(tipoItem: String) {
        val actual = _uiState.value.consultaActual
        val nuevosTipos = actual.filtros.tiposItem - tipoItem
        recalcularResultados(actual.copy(filtros = actual.filtros.copy(tiposItem = nuevosTipos)))
    }

    fun quitarBibliotecaFiltro() {
        val actual = _uiState.value.consultaActual
        recalcularResultados(actual.copy(filtros = actual.filtros.copy(biblioteca = null)))
    }

    fun quitarRangoFiltro() {
        val actual = _uiState.value.consultaActual
        recalcularResultados(actual.copy(filtros = actual.filtros.copy(rangoTexto = "")))
    }

    fun alternarSoloDisponiblesResultados(soloDisponibles: Boolean) {
        val actual = _uiState.value.consultaActual
        recalcularResultados(
            actual.copy(filtros = actual.filtros.copy(soloDisponibles = soloDisponibles))
        )
    }

    fun alternarResaltado() {
        _uiState.update { it.copy(resaltadoActivo = !it.resaltadoActivo) }
    }

    private fun recalcularResultados(consulta: ConsultaActual) {
        hayBusquedaActiva = true
        val encontrados = ejecutarBusqueda(
            catalogo = catalogoCompleto,
            filas = consulta.filas,
            filtros = consulta.filtros,
            orden = consulta.orden,
            facetasActivas = consulta.facetasActivas
        )
        val nuevasFacetas = calcularFacetas(encontrados)

        _uiState.update {
            it.copy(
                consultaActual = consulta,
                resultados = encontrados,
                facetas = nuevasFacetas,
                cargando = false
            )
        }
    }

    private fun ejecutarYGuardar(consulta: ConsultaActual) {
        hayBusquedaActiva = true
        val encontrados = ejecutarBusqueda(
            catalogo = catalogoCompleto,
            filas = consulta.filas,
            filtros = consulta.filtros,
            orden = consulta.orden,
            facetasActivas = consulta.facetasActivas
        )
        val nuevasFacetas = calcularFacetas(encontrados)

        _uiState.update {
            it.copy(
                consultaActual = consulta,
                resultados = encontrados,
                facetas = nuevasFacetas,
                resaltadoActivo = true,
                cargando = false
            )
        }

        val descripcion = construirDescripcionLegible(consulta)
        val json = Json.encodeToString(consulta.toSerializada())

        viewModelScope.launch {
            repository.insertarHistorial(
                HistorialBusqueda(
                    fechaHora = System.currentTimeMillis(),
                    descripcion = descripcion,
                    consultaJson = json,
                    totalResultados = encontrados.size
                )
            )
        }
    }

    private fun construirDescripcionLegible(consulta: ConsultaActual): String {
        val filasActivas = consulta.filas.filter { it.texto.isNotBlank() }
        val parteTexto = if (filasActivas.isEmpty()) {
            "Catálogo completo"
        } else {
            buildString {
                filasActivas.forEachIndexed { indice, fila ->
                    if (indice > 0) {
                        append(" ${fila.operador.etiqueta} ")
                    }
                    append("${fila.campo.etiqueta}: ${fila.texto.trim()}")
                }
            }
        }

        val partes = mutableListOf(parteTexto)
        consulta.filtros.biblioteca?.takeIf { it.isNotBlank() }?.let {
            partes.add(it)
        }
        if (consulta.filtros.tiposItem.isNotEmpty()) {
            partes.add(consulta.filtros.tiposItem.joinToString(", "))
        }
        if (consulta.filtros.rangoTexto.isNotBlank()) {
            partes.add("Años: ${consulta.filtros.rangoTexto.trim()}")
        }
        if (consulta.filtros.soloDisponibles) {
            partes.add("Solo disponibles")
        }
        return partes.joinToString(" • ")
    }

    private fun ConsultaActual.toSerializada(): ConsultaSerializada = ConsultaSerializada(
        filas = filas.map {
            FilaConsultaDto(
                campo = it.campo.name,
                texto = it.texto,
                operador = it.operador.name
            )
        },
        tiposItem = filtros.tiposItem.toList(),
        rangoTexto = filtros.rangoTexto,
        biblioteca = filtros.biblioteca,
        soloDisponibles = filtros.soloDisponibles,
        orden = orden.name,
        facetasActivas = facetasActivas.mapKeys { it.key.name }
    )

    private fun ConsultaSerializada.toDomain(): ConsultaActual {
        val filasDominio = filas.map { dto ->
            FilaConsulta(
                campo = enumValueOrDefault(dto.campo, CampoBusqueda.PALABRA_CLAVE),
                texto = dto.texto,
                operador = enumValueOrDefault(dto.operador, Operador.Y)
            )
        }.ifEmpty { listOf(FilaConsulta()) }

        val facetasDominio = facetasActivas.mapNotNull { (clave, valor) ->
            val tipo = runCatching { TipoFaceta.valueOf(clave) }.getOrNull()
            tipo?.let { it to valor }
        }.toMap()

        return ConsultaActual(
            filas = filasDominio,
            filtros = FiltrosBusqueda(
                tiposItem = tiposItem.toSet(),
                rangoTexto = rangoTexto,
                biblioteca = biblioteca,
                soloDisponibles = soloDisponibles
            ),
            orden = enumValueOrDefault(orden, Orden.RELEVANCIA),
            facetasActivas = facetasDominio
        )
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(
        nombre: String,
        predeterminado: T
    ): T {
        return runCatching { enumValueOf<T>(nombre) }.getOrDefault(predeterminado)
    }

    companion object {
        const val MIN_FILAS_AVANZADA = 1
        const val MAX_FILAS_AVANZADA = 6

        val TIPOS_ITEM_UV = listOf(
            "Libro",
            "Tesis",
            "Recurso electrónico",
            "Publicación periódica"
        )

        val BIBLIOTECAS_UV = listOf(
            "USBI Xalapa",
            "USBI Veracruz",
            "Biblioteca Central",
            "Facultad de Medicina",
            "Facultad de Derecho",
            "Instituto de Antropología"
        )
    }
}

class BusquedaViewModelFactory(
    private val repository: CatalogoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BusquedaViewModel::class.java)) {
            return BusquedaViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
