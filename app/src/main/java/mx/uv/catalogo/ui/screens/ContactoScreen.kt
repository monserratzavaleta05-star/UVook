package mx.uv.catalogo.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri

private const val CORREO_BIBLIOTECA = "biblioteca@uv.mx"

@Composable
fun ContactoScreen(
    onMostrarSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val controladorTeclado = LocalSoftwareKeyboardController.current

    var asunto by rememberSaveable { mutableStateOf("") }
    var mensaje by rememberSaveable { mutableStateOf("") }
    var errorAsunto by rememberSaveable { mutableStateOf<String?>(null) }
    var errorMensaje by rememberSaveable { mutableStateOf<String?>(null) }

    var calificacion by rememberSaveable { mutableIntStateOf(0) }

    fun enviarCorreo() {
        controladorTeclado?.hide()
        errorAsunto = if (asunto.isBlank()) "El asunto es obligatorio" else null
        errorMensaje = if (mensaje.isBlank()) "El mensaje es obligatorio" else null

        if (errorAsunto != null || errorMensaje != null) return

        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:".toUri()
            putExtra(Intent.EXTRA_EMAIL, arrayOf(CORREO_BIBLIOTECA))
            putExtra(Intent.EXTRA_SUBJECT, asunto.trim())
            putExtra(Intent.EXTRA_TEXT, mensaje.trim())
        }

        try {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            } else {
                onMostrarSnackbar("No hay una aplicación de correo instalada")
            }
        } catch (_: ActivityNotFoundException) {
            onMostrarSnackbar("No hay una aplicación de correo instalada")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            text = "Contacto",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        // 1. Formulario de correo
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Enviar mensaje",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )

                OutlinedTextField(
                    value = asunto,
                    onValueChange = {
                        asunto = it
                        if (errorAsunto != null) errorAsunto = null
                    },
                    label = { Text("Asunto") },
                    singleLine = true,
                    isError = errorAsunto != null,
                    supportingText = errorAsunto?.let { texto -> { Text(texto) } },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )

                OutlinedTextField(
                    value = mensaje,
                    onValueChange = {
                        mensaje = it
                        if (errorMensaje != null) errorMensaje = null
                    },
                    label = { Text("Mensaje") },
                    minLines = 4,
                    maxLines = 6,
                    isError = errorMensaje != null,
                    supportingText = errorMensaje?.let { texto -> { Text(texto) } },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )

                Button(
                    onClick = { enviarCorreo() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enviar por correo")
                }
            }
        }

        // 2. Calificación con 5 estrellas
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Califica el catálogo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (estrella in 1..5) {
                        val seleccionada = estrella <= calificacion
                        IconButton(
                            onClick = { calificacion = estrella },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = if (seleccionada) {
                                    Icons.Filled.Star
                                } else {
                                    Icons.Filled.StarBorder
                                },
                                contentDescription = "$estrella estrellas",
                                tint = if (seleccionada) {
                                    Color(0xFFF5A623)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = calificacion > 0) {
                    Text(
                        text = "Seleccionaste $calificacion de 5",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (calificacion == 0) {
                            onMostrarSnackbar("Selecciona de 1 a 5 estrellas antes de enviar")
                        } else {
                            val textoEstrellas = if (calificacion == 1) "estrella" else "estrellas"
                            onMostrarSnackbar(
                                "¡Gracias por tu calificación de $calificacion $textoEstrellas!"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Enviar calificación")
                }
            }
        }
    }
}
