package mx.uv.catalogo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ManageSearch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mx.uv.catalogo.domain.model.RegistroCompleto
import mx.uv.catalogo.domain.search.Operador
import mx.uv.catalogo.domain.search.Orden
import mx.uv.catalogo.domain.search.TipoFaceta
import mx.uv.catalogo.domain.search.parsearRango
import mx.uv.catalogo.ui.components.resaltarTerminos
import mx.uv.catalogo.ui.viewmodel.BusquedaUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultadosScreen(
    uiState: BusquedaUiState,
    onCambiarOrden: (Orden) -> Unit,
    onAplicarFaceta: (TipoFaceta, String) -> Unit,
    onQuitarFaceta: (TipoFaceta) -> Unit,
    onQuitarTipoItem: (String) -> Unit,
    onQuitarBiblioteca: () -> Unit,
    onQuitarRango: () -> Unit,
    onAlternarSoloDisponibles: (Boolean) -> Unit,
    onAlternarResaltado: () -> Unit,
    onRegresarABusquedaAvanzada: () -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarPanelRefinar by remember { mutableStateOf(false) }
    var menuOrdenAbierto by remember { mutableStateOf(false) }

    val consulta = uiState.consultaActual
    val terminosResaltado = remember(consulta.filas) {
        consulta.filas
            .filterIndexed { indice, fila ->
                fila.texto.isNotBlank() && (indice == 0 || fila.operador != Operador.NO)
            }
            .map { it.texto.trim() }
    }

    val hayFiltrosActivos = consulta.filtros.tiposItem.isNotEmpty() ||
        !consulta.filtros.biblioteca.isNullOrBlank() ||
        (consulta.filtros.rangoTexto.isNotBlank() && parsearRango(consulta.filtros.rangoTexto) != null) ||
        consulta.filtros.soloDisponibles ||
        consulta.facetasActivas.isNotEmpty()

    if (mostrarPanelRefinar) {
        ModalBottomSheet(
            onDismissRequest = { mostrarPanelRefinar = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ContenidoRefinarBusqueda(
                uiState = uiState,
                onAlternarSoloDisponibles = onAlternarSoloDisponibles,
                onAplicarFaceta = onAplicarFaceta,
                onCerrar = { mostrarPanelRefinar = false }
            )
        }
    }

    when {
        uiState.cargando -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Encabezado con conteo, filtros, orden y acciones
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val total = uiState.resultados.size
                        val textoConteo = if (total == 1) {
                            "1 resultado encontrado"
                        } else {
                            "$total resultados encontrados"
                        }
                        Text(
                            text = textoConteo,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        AnimatedVisibility(visible = hayFiltrosActivos) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                consulta.filtros.tiposItem.forEach { tipo ->
                                    ChipFiltroActivo(
                                        etiqueta = tipo,
                                        onQuitar = { onQuitarTipoItem(tipo) }
                                    )
                                }
                                consulta.filtros.biblioteca?.takeIf { it.isNotBlank() }?.let { bib ->
                                    ChipFiltroActivo(
                                        etiqueta = bib,
                                        onQuitar = onQuitarBiblioteca
                                    )
                                }
                                if (consulta.filtros.rangoTexto.isNotBlank() &&
                                    parsearRango(consulta.filtros.rangoTexto) != null
                                ) {
                                    ChipFiltroActivo(
                                        etiqueta = "Años: ${consulta.filtros.rangoTexto}",
                                        onQuitar = onQuitarRango
                                    )
                                }
                                if (consulta.filtros.soloDisponibles) {
                                    ChipFiltroActivo(
                                        etiqueta = "Solo disponibles",
                                        onQuitar = { onAlternarSoloDisponibles(false) }
                                    )
                                }
                                consulta.facetasActivas.forEach { (tipoFaceta, valor) ->
                                    ChipFiltroActivo(
                                        etiqueta = "${tipoFaceta.etiqueta}: $valor",
                                        onQuitar = { onQuitarFaceta(tipoFaceta) }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = menuOrdenAbierto,
                                onExpandedChange = { menuOrdenAbierto = !menuOrdenAbierto },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = consulta.orden.etiqueta,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Ordenar por") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = menuOrdenAbierto
                                        )
                                    },
                                    modifier = Modifier
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = menuOrdenAbierto,
                                    onDismissRequest = { menuOrdenAbierto = false }
                                ) {
                                    Orden.entries.forEach { orden ->
                                        DropdownMenuItem(
                                            text = { Text(orden.etiqueta) },
                                            onClick = {
                                                onCambiarOrden(orden)
                                                menuOrdenAbierto = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { mostrarPanelRefinar = true },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Refinar su búsqueda")
                            }

                            if (terminosResaltado.isNotEmpty()) {
                                FilterChip(
                                    selected = uiState.resaltadoActivo,
                                    onClick = onAlternarResaltado,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Highlight,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            if (uiState.resaltadoActivo) "De-resaltar" else "Resaltar"
                                        )
                                    }
                                )
                            }

                            OutlinedButton(
                                onClick = onRegresarABusquedaAvanzada,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ManageSearch,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Regresar a la última búsqueda avanzada")
                            }
                        }
                    }
                }

                if (uiState.resultados.isEmpty()) {
                    item {
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "No se encontraron resultados",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Prueba quitar algún filtro o realizar una nueva búsqueda.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(onClick = onRegresarABusquedaAvanzada) {
                                    Text("Ir a búsqueda avanzada")
                                }
                            }
                        }
                    }
                } else {
                    items(
                        items = uiState.resultados,
                        key = { it.registro.id }
                    ) { item ->
                        TarjetaResultado(
                            item = item,
                            terminosResaltado = if (uiState.resaltadoActivo) terminosResaltado else emptyList(),
                            onClick = { onAbrirDetalle(item.registro.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipFiltroActivo(
    etiqueta: String,
    onQuitar: () -> Unit
) {
    InputChip(
        selected = true,
        onClick = onQuitar,
        label = { Text(etiqueta) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Quitar filtro",
                modifier = Modifier.size(16.dp)
            )
        }
    )
}

@Composable
private fun TarjetaResultado(
    item: RegistroCompleto,
    terminosResaltado: List<String>,
    onClick: () -> Unit
) {
    val registro = item.registro
    val esOscuro = isSystemInDarkTheme()
    val colorFondoResaltado = if (esOscuro) Color(0xFF6B5900) else Color(0xFFFFE082)
    val colorTextoResaltado = if (esOscuro) Color.White else Color(0xFF191C20)

    val disponibles = item.ejemplares.count {
        it.estado == "Disponible" || it.estado == "Solo consulta"
    }
    val totalEjemplares = item.ejemplares.size

    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = resaltarTerminos(
                    texto = registro.titulo,
                    terminos = terminosResaltado,
                    colorFondo = colorFondoResaltado,
                    colorTexto = colorTextoResaltado
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = resaltarTerminos(
                    texto = registro.autor,
                    terminos = terminosResaltado,
                    colorFondo = colorFondoResaltado,
                    colorTexto = colorTextoResaltado
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = resaltarTerminos(
                    texto = "${registro.editorial}, ${registro.anio}",
                    terminos = terminosResaltado,
                    colorFondo = colorFondoResaltado,
                    colorTexto = colorTextoResaltado
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = registro.tipoItem,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Signatura: ${registro.signatura}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "$disponibles de $totalEjemplares ejemplares disponibles",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = if (disponibles > 0) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}

@Composable
private fun ContenidoRefinarBusqueda(
    uiState: BusquedaUiState,
    onAlternarSoloDisponibles: (Boolean) -> Unit,
    onAplicarFaceta: (TipoFaceta, String) -> Unit,
    onCerrar: () -> Unit
) {
    val facetas = uiState.facetas
    val activas = uiState.consultaActual.facetasActivas

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Refinar su búsqueda",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(onClick = onCerrar) {
                Text("Listo")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(role = Role.Checkbox) {
                    onAlternarSoloDisponibles(!uiState.consultaActual.filtros.soloDisponibles)
                }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = uiState.consultaActual.filtros.soloDisponibles,
                onCheckedChange = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Limitar a registros con ítems disponibles",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        HorizontalDivider()

        SeccionFaceta(
            titulo = "Autores",
            conteos = facetas.autores,
            valorSeleccionado = activas[TipoFaceta.AUTOR],
            onSeleccionar = { onAplicarFaceta(TipoFaceta.AUTOR, it) }
        )

        HorizontalDivider()

        SeccionFaceta(
            titulo = "Tipos de ítem",
            conteos = facetas.tiposItem,
            valorSeleccionado = activas[TipoFaceta.TIPO_ITEM],
            onSeleccionar = { onAplicarFaceta(TipoFaceta.TIPO_ITEM, it) }
        )

        HorizontalDivider()

        SeccionFaceta(
            titulo = "Bibliotecas depositarias",
            conteos = facetas.bibliotecas,
            valorSeleccionado = activas[TipoFaceta.BIBLIOTECA],
            onSeleccionar = { onAplicarFaceta(TipoFaceta.BIBLIOTECA, it) }
        )
    }
}

@Composable
private fun SeccionFaceta(
    titulo: String,
    conteos: Map<String, Int>,
    valorSeleccionado: String?,
    onSeleccionar: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        if (conteos.isEmpty()) {
            Text(
                text = "Sin opciones disponibles",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            conteos.forEach { (valor, conteo) ->
                val seleccionado = valor == valorSeleccionado
                Surface(
                    onClick = { onSeleccionar(valor) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (seleccionado) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (seleccionado) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Seleccionado",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = valor,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (seleccionado) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                        Text(
                            text = "($conteo)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (seleccionado) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
            }
        }
    }
}
