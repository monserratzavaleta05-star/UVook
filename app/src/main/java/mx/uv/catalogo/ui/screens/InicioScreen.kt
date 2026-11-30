package mx.uv.catalogo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ManageSearch
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import mx.uv.catalogo.domain.model.RegistroCompleto
import mx.uv.catalogo.domain.search.CampoBusqueda
import mx.uv.catalogo.ui.components.PortadaRecurso
import mx.uv.catalogo.ui.viewmodel.BusquedaUiState
import mx.uv.catalogo.ui.viewmodel.BusquedaViewModel

private data class OpcionIndice(
    val etiqueta: String,
    val campo: CampoBusqueda
)

private val opcionesIndiceInicio = listOf(
    OpcionIndice("Catálogo de biblioteca", CampoBusqueda.PALABRA_CLAVE),
    OpcionIndice("Título", CampoBusqueda.TITULO),
    OpcionIndice("Autor", CampoBusqueda.AUTOR),
    OpcionIndice("Tema", CampoBusqueda.TEMA),
    OpcionIndice("ISBN", CampoBusqueda.ISBN)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    uiState: BusquedaUiState,
    onBuscar: (texto: String, campo: CampoBusqueda, biblioteca: String?) -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    onIrABusquedaAvanzada: () -> Unit,
    onIrAHistorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    var textoBusqueda by rememberSaveable { mutableStateOf("") }
    var campoSeleccionado by rememberSaveable { mutableStateOf(CampoBusqueda.PALABRA_CLAVE) }
    var bibliotecaSeleccionada by rememberSaveable { mutableStateOf<String?>(null) }

    var menuIndiceAbierto by rememberSaveable { mutableStateOf(false) }
    var menuBibliotecaAbierto by rememberSaveable { mutableStateOf(false) }

    val controladorTeclado = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()

    val etiquetaIndiceActual = opcionesIndiceInicio
        .firstOrNull { it.campo == campoSeleccionado }
        ?.etiqueta
        ?: "Catálogo de biblioteca"

    val etiquetaBibliotecaActual = bibliotecaSeleccionada ?: "Todas las bibliotecas"

    fun lanzarBusqueda() {
        controladorTeclado?.hide()
        onBuscar(textoBusqueda, campoSeleccionado, bibliotecaSeleccionada)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 16.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Tarjeta de búsqueda principal
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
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
                    text = "Consulta del acervo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar en el catálogo") },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Buscar"
                        )
                    },
                    trailingIcon = {
                        AnimatedVisibility(visible = textoBusqueda.isNotEmpty()) {
                            IconButton(onClick = { textoBusqueda = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Limpiar búsqueda"
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { lanzarBusqueda() }),
                    shape = RoundedCornerShape(12.dp)
                )

                ExposedDropdownMenuBox(
                    expanded = menuIndiceAbierto,
                    onExpandedChange = { menuIndiceAbierto = !menuIndiceAbierto }
                ) {
                    OutlinedTextField(
                        value = etiquetaIndiceActual,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Índice de búsqueda") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuIndiceAbierto)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = menuIndiceAbierto,
                        onDismissRequest = { menuIndiceAbierto = false }
                    ) {
                        opcionesIndiceInicio.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion.etiqueta) },
                                onClick = {
                                    campoSeleccionado = opcion.campo
                                    menuIndiceAbierto = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = menuBibliotecaAbierto,
                    onExpandedChange = { menuBibliotecaAbierto = !menuBibliotecaAbierto }
                ) {
                    OutlinedTextField(
                        value = etiquetaBibliotecaActual,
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
                                bibliotecaSeleccionada = null
                                menuBibliotecaAbierto = false
                            }
                        )
                        BusquedaViewModel.BIBLIOTECAS_UV.forEach { biblioteca ->
                            DropdownMenuItem(
                                text = { Text(biblioteca) },
                                onClick = {
                                    bibliotecaSeleccionada = biblioteca
                                    menuBibliotecaAbierto = false
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = { lanzarBusqueda() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buscar")
                }
            }
        }

        // Carrusel horizontal de Nuevas adquisiciones
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Nuevas adquisiciones",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            when {
                uiState.cargando -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.nuevasAdquisiciones.isEmpty() -> {
                    Text(
                        text = "No hay nuevas adquisiciones disponibles.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                else -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.nuevasAdquisiciones,
                            key = { it.registro.id }
                        ) { item ->
                            TarjetaAdquisicion(
                                item = item,
                                onClick = { onAbrirDetalle(item.registro.id) }
                            )
                        }
                    }
                }
            }
        }

        // Accesos directos
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Accesos rápidos",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaAccesoDirecto(
                    titulo = "Búsqueda avanzada",
                    icono = Icons.AutoMirrored.Filled.ManageSearch,
                    onClick = onIrABusquedaAvanzada,
                    modifier = Modifier.weight(1f)
                )
                TarjetaAccesoDirecto(
                    titulo = "Historial de búsqueda",
                    icono = Icons.Filled.History,
                    onClick = onIrAHistorial,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TarjetaAdquisicion(
    item: RegistroCompleto,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.width(168.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PortadaRecurso(
                titulo = item.registro.titulo,
                tipoItem = item.registro.tipoItem,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            )
            Text(
                text = item.registro.titulo,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.registro.autor,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.registro.anio.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TarjetaAccesoDirecto(
    titulo: String,
    icono: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icono,
                contentDescription = titulo,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
