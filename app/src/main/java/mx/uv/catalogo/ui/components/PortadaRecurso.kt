package mx.uv.catalogo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PortadaRecurso(
    titulo: String,
    tipoItem: String,
    modifier: Modifier = Modifier
) {
    val esOscuro = isSystemInDarkTheme()
    val colorFondo = colorPorTipoItem(tipoItem, esOscuro)
    val icono = iconoPorTipoItem(tipoItem)
    val iniciales = extraerIniciales(titulo)
    val forma = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .clip(forma)
            .background(colorFondo)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (esOscuro) 0.16f else 0.10f),
                shape = forma
            )
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icono,
                contentDescription = tipoItem,
                tint = Color.White.copy(alpha = 0.94f),
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = iniciales,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

fun colorPorTipoItem(tipoItem: String, esOscuro: Boolean = false): Color = if (esOscuro) {
    when (tipoItem) {
        "Libro" -> Color(0xFF1F4E8C)
        "Tesis" -> Color(0xFF205742)
        "Recurso electrónico" -> Color(0xFF334199)
        "Publicación periódica" -> Color(0xFF5D4037)
        else -> Color(0xFF37474F)
    }
} else {
    when (tipoItem) {
        "Libro" -> Color(0xFF18529D)
        "Tesis" -> Color(0xFF28664E)
        "Recurso electrónico" -> Color(0xFF3949AB)
        "Publicación periódica" -> Color(0xFF6D4C41)
        else -> Color(0xFF455A64)
    }
}

fun iconoPorTipoItem(tipoItem: String): ImageVector = when (tipoItem) {
    "Libro" -> Icons.AutoMirrored.Filled.MenuBook
    "Tesis" -> Icons.Filled.School
    "Recurso electrónico" -> Icons.Filled.Devices
    "Publicación periódica" -> Icons.AutoMirrored.Filled.Article
    else -> Icons.AutoMirrored.Filled.MenuBook
}

private fun extraerIniciales(titulo: String): String {
    val palabras = titulo
        .trim()
        .split("\\s+".toRegex())
        .map { palabra -> palabra.filter { it.isLetterOrDigit() } }
        .filter { it.isNotEmpty() }

    if (palabras.isEmpty()) return "UV"
    return palabras
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
}
