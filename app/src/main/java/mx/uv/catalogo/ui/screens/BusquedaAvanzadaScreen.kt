package mx.uv.catalogo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import mx.uv.catalogo.domain.search.CampoBusqueda
import mx.uv.catalogo.domain.search.FilaConsulta
import mx.uv.catalogo.domain.search.Operador
import mx.uv.catalogo.domain.search.Orden
import mx.uv.catalogo.domain.search.parsearRango
import mx.uv.catalogo.ui.viewmodel.BusquedaViewModel
import mx.uv.catalogo.ui.viewmodel.EstadoAvanzada

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusquedaAvanzadaScreen(
    estado: EstadoAvanzada,
    onActualizarFila: (Int, FilaConsulta) -> Unit,
    onAgregarFila: () -> Unit,
    onQuitarFila: () -> Unit,
    onAlternarTipoItem: (String) -> Unit,
    onActualizarBiblioteca: (String?) -> Unit,
    onActualizarSoloDisponibles: (Boolean) -> Unit,
    onActualizarRango: (String) -> Unit,
    onActualizarOrden: (Orden) -> Unit,
    onLimpiar: () -> Unit,
    onBuscar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val rangoInvalido = estado.filtros.rangoTexto.isNotBlank() &&
        parsearRango(estado.filtros.rangoTexto) == null

    var menuBibliotecaAbierto by remember { mutableStateOf(false) }
    var menuOrdenAbierto by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Búsqueda avanzada",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        // 1. Constructor "Buscar por:"
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Buscar por:",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                estado.filas.forEachIndexed { indice, fila ->
                    FilaConsultaAvanzada(
                        indice = indice,
                        fila = fila,
                        onChange = { onActualizarFila(indice, it) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onAgregarFila,
                        enabled = estado.filas.size < BusquedaViewModel.MAX_FILAS_AVANZADA,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Agregar otro campo")
                    }
                    OutlinedButton(
                        onClick = onQuitarFila,
                        enabled = estado.filas.size > BusquedaViewModel.MIN_FILAS_AVANZADA,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Remove, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Quitar campo")
                    }
                }
            }
        }

        // 2. Tipo de ítem
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Tipo de ítem",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BusquedaViewModel.TIPOS_ITEM_UV.forEach { tipo ->
                        val seleccionado = tipo in estado.filtros.tiposItem
                        FilterChip(
                            selected = seleccionado,
                            onClick = { onAlternarTipoItem(tipo) },
                            label = { Text(tipo) }
                        )
                    }
                }
            }
        }

        // 3. Ubicación y disponibilidad
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ubicación y disponibilidad",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                ExposedDropdownMenuBox(
                    expanded = menuBibliotecaAbierto,
                    onExpandedChange = { menuBibliotecaAbierto = !menuBibliotecaAbierto }
                ) {
                    OutlinedTextField(
                        value = estado.filtros.biblioteca ?: "Todas las bibliotecas",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Biblioteca") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuBibliotecaAbierto)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = menuBibliotecaAbierto,
                        onDismissRequest = { menuBibliotecaAbierto = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todas las bibliotecas") },
                            onClick = {
                                onActualizarBiblioteca(null)
                                menuBibliotecaAbierto = false
                            }
                        )
                        BusquedaViewModel.BIBLIOTECAS_UV.forEach { biblioteca ->
                            DropdownMenuItem(
                                text = { Text(biblioteca) },
                                onClick = {
                                    onActualizarBiblioteca(biblioteca)
                                    menuBibliotecaAbierto = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Checkbox) {
                            onActualizarSoloDisponibles(!estado.filtros.soloDisponibles)
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = estado.filtros.soloDisponibles,
                        onCheckedChange = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sólo ítems disponibles para préstamo o referencia",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 4. Rango de fecha de publicación y orden
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Rango de fecha de publicación",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = estado.filtros.rangoTexto,
                    onValueChange = onActualizarRango,
                    label = { Text("Año o rango") },
                    placeholder = { Text("Ej.: 1999-2001") },
                    singleLine = true,
                    isError = rangoInvalido,
                    supportingText = {
                        Text(
                            text = if (rangoInvalido) {
                                "Rango inválido. Usa formatos como 1999-2001, -1987, 2008- o 2005."
                            } else {
                                "Ej.: 1999-2001, -1987 o 2008-"
                            }
                        )
                    },
                    trailingIcon = {
                        if (estado.filtros.rangoTexto.isNotEmpty()) {
                            IconButton(onClick = { onActualizarRango("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Limpiar rango"
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = "Ordenar por",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                ExposedDropdownMenuBox(
                    expanded = menuOrdenAbierto,
                    onExpandedChange = { menuOrdenAbierto = !menuOrdenAbierto }
                ) {
                    OutlinedTextField(
                        value = estado.orden.etiqueta,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Criterio de orden") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOrdenAbierto)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = menuOrdenAbierto,
                        onDismissRequest = { menuOrdenAbierto = false }
                    ) {
                        Orden.entries.forEach { orden ->
                            DropdownMenuItem(
                                text = { Text(orden.etiqueta) },
                                onClick = {
                                    onActualizarOrden(orden)
                                    menuOrdenAbierto = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // 5. Acciones principales
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onLimpiar,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Nueva búsqueda")
            }
            Button(
                onClick = onBuscar,
                enabled = !rangoInvalido,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Buscar")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilaConsultaAvanzada(
    indice: Int,
    fila: FilaConsulta,
    onChange: (FilaConsulta) -> Unit
) {
    var menuOperadorAbierto by remember { mutableStateOf(false) }
    var menuCampoAbierto by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (indice > 0) {
                ExposedDropdownMenuBox(
                    expanded = menuOperadorAbierto,
                    onExpandedChange = { menuOperadorAbierto = !menuOperadorAbierto },
                    modifier = Modifier.width(96.dp)
                ) {
                    OutlinedTextField(
                        value = fila.operador.etiqueta,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Op.") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOperadorAbierto)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = menuOperadorAbierto,
                        onDismissRequest = { menuOperadorAbierto = false }
                    ) {
                        Operador.entries.forEach { operador ->
                            DropdownMenuItem(
                                text = { Text(operador.etiqueta) },
                                onClick = {
                                    onChange(fila.copy(operador = operador))
                                    menuOperadorAbierto = false
                                }
                            )
                        }
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = menuCampoAbierto,
                onExpandedChange = { menuCampoAbierto = !menuCampoAbierto },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = fila.campo.etiqueta,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Campo ${indice + 1}") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuCampoAbierto)
                    },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                ExposedDropdownMenu(
                    expanded = menuCampoAbierto,
                    onDismissRequest = { menuCampoAbierto = false }
                ) {
                    CampoBusqueda.entries.forEach { campo ->
                        DropdownMenuItem(
                            text = { Text(campo.etiqueta) },
                            onClick = {
                                onChange(fila.copy(campo = campo))
                                menuCampoAbierto = false
                            }
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = fila.texto,
            onValueChange = { onChange(fila.copy(texto = it)) },
            placeholder = { Text("Término de búsqueda") },
            singleLine = true,
            trailingIcon = {
                AnimatedVisibility(visible = fila.texto.isNotEmpty()) {
                    IconButton(onClick = { onChange(fila.copy(texto = "")) }) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = "Limpiar campo"
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )
    }
}
