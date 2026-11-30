package mx.uv.catalogo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

private data class SedeBiblioteca(
    val nombre: String,
    val direccion: String,
    val telefono: String,
    val horario: String,
)

private val sedesBibliotecas = listOf(
    SedeBiblioteca(
        nombre = "USBI Xalapa",
        direccion = "Av. Cultura Veracruzana 1, Zona Universitaria, Xalapa, Ver.",
        telefono = "(228) 842 1700 ext. 11300",
        horario = "Lunes a viernes de 08:00 a 20:00 h; sábados de 09:00 a 14:00 h",
    ),
    SedeBiblioteca(
        nombre = "USBI Veracruz",
        direccion = "Calz. Juan Pablo II s/n, Fracc. Costa Verde, Boca del Río, Ver.",
        telefono = "(229) 775 2000 ext. 22100",
        horario = "Lunes a viernes de 08:00 a 20:00 h; sábados de 09:00 a 14:00 h",
    ),
    SedeBiblioteca(
        nombre = "Biblioteca Central",
        direccion = "Sebastián Camacho 5, Zona Centro, Xalapa, Ver.",
        telefono = "(228) 817 4120",
        horario = "Lunes a viernes de 08:00 a 19:00 h",
    ),
    SedeBiblioteca(
        nombre = "Facultad de Medicina",
        direccion = "Médicos y Odontólogos s/n, Unidad del Bosque, Xalapa, Ver.",
        telefono = "(228) 841 8900 ext. 13120",
        horario = "Lunes a viernes de 07:30 a 19:30 h",
    ),
    SedeBiblioteca(
        nombre = "Facultad de Derecho",
        direccion = "Circuito Gonzalo Aguirre Beltrán s/n, Zona Universitaria, Xalapa, Ver.",
        telefono = "(228) 842 1700 ext. 11410",
        horario = "Lunes a viernes de 08:00 a 19:00 h",
    ),
    SedeBiblioteca(
        nombre = "Instituto de Antropología",
        direccion = "Av. Xalapa esq. Museo de Antropología s/n, Xalapa, Ver.",
        telefono = "(228) 815 0920",
        horario = "Lunes a viernes de 09:00 a 17:00 h",
    ),
)

@Composable
fun DirectorioBibliotecasScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = sedesBibliotecas,
            key = { it.nombre },
        ) { sede ->
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = sede.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    DatoSede(icono = Icons.Filled.LocationOn, texto = sede.direccion)
                    DatoSede(icono = Icons.Filled.Phone, texto = sede.telefono)
                    DatoSede(icono = Icons.Filled.Schedule, texto = sede.horario)
                }
            }
        }
    }
}

@Composable
private fun DatoSede(
    icono: ImageVector,
    texto: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}
