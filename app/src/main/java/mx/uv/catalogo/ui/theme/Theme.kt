package mx.uv.catalogo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AzulClaroOscuro,
    onPrimary = AzulOnPrimaryOscuro,
    primaryContainer = AzulContenedorOscuro,
    onPrimaryContainer = AzulContenedorTextoOscuro,
    secondary = AzulPizarraSuave,
    onSecondary = AzulPizarraOnSecondaryOscuro,
    secondaryContainer = AzulPizarraContenedorOscuro,
    onSecondaryContainer = AzulPizarraContenedorTextoOscuro,
    tertiary = VerdeSuaveOscuro,
    onTertiary = VerdeOnTertiaryOscuro,
    tertiaryContainer = VerdeContenedorOscuro,
    onTertiaryContainer = VerdeContenedorTextoOscuro,
    background = FondoOscuro,
    onBackground = TextoPrincipalOscuro,
    surface = SuperficieOscura,
    onSurface = TextoPrincipalOscuro,
    surfaceContainerLow = SuperficieContenedorBajoOscuro,
    surfaceContainer = SuperficieContenedorOscuro,
    surfaceContainerHigh = SuperficieContenedorAltoOscuro,
    surfaceVariant = SuperficieVarianteOscura,
    onSurfaceVariant = TextoSecundarioOscuro,
    outline = BordeOscuro,
    outlineVariant = BordeSuaveOscuro,
)

private val LightColorScheme = lightColorScheme(
    primary = AzulInstitucional,
    onPrimary = BlancoPuro,
    primaryContainer = AzulContenedorClaro,
    onPrimaryContainer = AzulMarinoProfundo,
    secondary = AzulPizarra,
    onSecondary = BlancoPuro,
    secondaryContainer = AzulPizarraContenedorClaro,
    onSecondaryContainer = AzulPizarraOscuro,
    tertiary = VerdeInstitucional,
    onTertiary = BlancoPuro,
    tertiaryContainer = VerdeContenedorClaro,
    onTertiaryContainer = VerdeOscuro,
    background = FondoClaro,
    onBackground = TextoPrincipalClaro,
    surface = SuperficieClara,
    onSurface = TextoPrincipalClaro,
    surfaceContainerLow = SuperficieContenedorBajoClaro,
    surfaceContainer = SuperficieContenedorClaro,
    surfaceContainerHigh = SuperficieContenedorAltoClaro,
    surfaceVariant = SuperficieVarianteClara,
    onSurfaceVariant = TextoSecundarioClaro,
    outline = BordeClaro,
    outlineVariant = BordeSuaveClaro,
)

@Composable
fun CatalogoUvTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
