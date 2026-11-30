package mx.uv.catalogo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class SeccionGuia(
    val titulo: String,
    val contenido: String,
)

private val seccionesGuia = listOf(
    SeccionGuia(
        titulo = "1. Cómo buscar",
        contenido = "Desde Inicio escribe palabras clave y elige un índice (Catálogo de biblioteca, Título, Autor, Tema o ISBN) y, si lo deseas, una biblioteca específica. No necesitas escribir acentos ni distinguir entre mayúsculas y minúsculas.",
    ),
    SeccionGuia(
        titulo = "2. Operadores y / o / no",
        contenido = "En Búsqueda avanzada puedes combinar hasta 6 filas de izquierda a derecha:\n• y: exige que se cumplan ambas condiciones.\n• o: incluye registros que cumplan cualquiera de las condiciones.\n• no: excluye registros que contengan el término indicado.",
    ),
    SeccionGuia(
        titulo = "3. Qué es una signatura",
        contenido = "La signatura (clasificación LC, por ejemplo QA76.73 .J56 2023) es el código alfanumérico que identifica la ubicación física exacta de un libro o material dentro de los estantes de cada biblioteca.",
    ),
    SeccionGuia(
        titulo = "4. Qué significa la disponibilidad",
        contenido = "• Disponible: puedes solicitar el ejemplar en préstamo a domicilio o consulta interna.\n• Solo consulta: únicamente puede revisarse dentro de la sala de la biblioteca.\n• Prestado: el ejemplar está actualmente asignado a otro usuario.",
    ),
)

@Composable
fun GuiaCatalogoScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        seccionesGuia.forEach { seccion ->
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = seccion.titulo,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = seccion.contenido,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
