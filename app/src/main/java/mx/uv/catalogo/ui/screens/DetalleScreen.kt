package mx.uv.catalogo.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import mx.uv.catalogo.domain.model.Ejemplar
import mx.uv.catalogo.domain.model.RegistroCompleto
import mx.uv.catalogo.domain.search.CampoBusqueda
import mx.uv.catalogo.ui.components.PortadaRecurso

@Composable
fun DetalleScreen(
    id: Int,
    registroDetalle: RegistroCompleto?,
    cargandoDetalle: Boolean,
    onCargarDetalle: (Int) -> Unit,
    onBuscarPorEnlace: (CampoBusqueda, String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(id) {
        onCargarDetalle(id)
    }

    when {
        cargandoDetalle -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        registroDetalle == null -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se encontró el registro solicitado.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        else -> {
            val registro = registroDetalle.registro
            val scrollState = rememberScrollState()

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Cabecera con portada generada, título y autor
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        PortadaRecurso(
                            titulo = registro.titulo,
                            tipoItem = registro.tipoItem,
                            modifier = Modifier
                                .width(100.dp)
                                .height(136.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                text = registro.titulo,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = registro.autor,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clickable {
                                        onBuscarPorEnlace(CampoBusqueda.AUTOR, registro.autor)
                                    }
                                    .padding(vertical = 12.dp)
                            )
                        }
                    }
                }

                // Ficha bibliográfica (vista normal)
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
                            text = "Ficha bibliográfica",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        CampoEnlace(
                            etiqueta = "Autor",
                            valor = registro.autor,
                            onClick = { onBuscarPorEnlace(CampoBusqueda.AUTOR, registro.autor) }
                        )
                        CampoFicha(etiqueta = "Editorial", valor = registro.editorial)
                        CampoFicha(etiqueta = "Año", valor = registro.anio.toString())
                        CampoFicha(etiqueta = "Tipo de ítem", valor = registro.tipoItem)
                        CampoFicha(etiqueta = "Idioma", valor = registro.idioma)
                        CampoFicha(etiqueta = "Signatura", valor = registro.signatura)

                        if (registro.isbn.isNotBlank()) {
                            CampoFicha(etiqueta = "ISBN", valor = registro.isbn)
                        }
                        if (registro.issn.isNotBlank()) {
                            CampoFicha(etiqueta = "ISSN", valor = registro.issn)
                        }
                        if (registro.isbn.isBlank() && registro.issn.isBlank()) {
                            CampoFicha(etiqueta = "ISBN/ISSN", valor = "No registrado")
                        }

                        if (registro.serie.isNotBlank()) {
                            CampoEnlace(
                                etiqueta = "Serie",
                                valor = registro.serie,
                                onClick = {
                                    onBuscarPorEnlace(CampoBusqueda.PALABRA_CLAVE, registro.serie)
                                }
                            )
                        }

                        if (registro.resumen.isNotBlank()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "Resumen",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = registro.resumen,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (registro.temas.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "Temas",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                registro.temas.forEach { tema ->
                                    AssistChip(
                                        onClick = { onBuscarPorEnlace(CampoBusqueda.TEMA, tema) },
                                        label = { Text(tema) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Sección Existencias
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Existencias",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (registroDetalle.ejemplares.isEmpty()) {
                        Text(
                            text = "No hay ejemplares registrados.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        registroDetalle.ejemplares.forEach { ejemplar ->
                            TarjetaEjemplar(
                                ejemplar = ejemplar,
                                signatura = registro.signatura
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampoFicha(
    etiqueta: String,
    valor: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "$etiqueta:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CampoEnlace(
    etiqueta: String,
    valor: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$etiqueta:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TarjetaEjemplar(
    ejemplar: Ejemplar,
    signatura: String
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ejemplar.biblioteca,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                ChipEstadoEjemplar(estado = ejemplar.estado)
            }
            Text(
                text = "Colección: ${ejemplar.coleccion} • ${ejemplar.numeroEjemplar}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Clasificación: $signatura",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ChipEstadoEjemplar(estado: String) {
    val esOscuro = isSystemInDarkTheme()
    val (fondo, texto) = when (estado) {
        "Disponible" -> {
            if (esOscuro) Color(0xFF144D2E) to Color(0xFFB7F0CD)
            else Color(0xFFD5F5E3) to Color(0xFF145A32)
        }
        "Solo consulta" -> {
            if (esOscuro) Color(0xFF5C3D00) to Color(0xFFFFDFA0)
            else Color(0xFFFFECC7) to Color(0xFF7D4E00)
        }
        "Prestado" -> {
            if (esOscuro) Color(0xFF691815) to Color(0xFFFFDAD6)
            else Color(0xFFFADBD8) to Color(0xFF922B21)
        }
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = fondo,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = estado,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = texto,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
