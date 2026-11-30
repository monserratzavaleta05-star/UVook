package mx.uv.catalogo

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ContactSupport
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import mx.uv.catalogo.domain.export.generarBibTeX
import mx.uv.catalogo.ui.navigation.Rutas
import mx.uv.catalogo.ui.screens.BusquedaAvanzadaScreen
import mx.uv.catalogo.ui.screens.ContactoScreen
import mx.uv.catalogo.ui.screens.DetalleScreen
import mx.uv.catalogo.ui.screens.DirectorioBibliotecasScreen
import mx.uv.catalogo.ui.screens.ExplorarTiposScreen
import mx.uv.catalogo.ui.screens.GuiaCatalogoScreen
import mx.uv.catalogo.ui.screens.HistorialScreen
import mx.uv.catalogo.ui.screens.InicioScreen
import mx.uv.catalogo.ui.screens.LoginScreen
import mx.uv.catalogo.ui.screens.RecursosScreen
import mx.uv.catalogo.ui.screens.ResultadosScreen
import mx.uv.catalogo.ui.screens.SplashScreen
import mx.uv.catalogo.ui.theme.CatalogoUvTheme
import mx.uv.catalogo.ui.viewmodel.BusquedaUiState
import mx.uv.catalogo.ui.viewmodel.BusquedaViewModel
import mx.uv.catalogo.ui.viewmodel.BusquedaViewModelFactory

private data class DestinoBarra(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
)

private val destinosBarraInferior = listOf(
    DestinoBarra(
        ruta = Rutas.INICIO,
        etiqueta = "Inicio",
        icono = Icons.Filled.Home
    ),
    DestinoBarra(
        ruta = Rutas.RECURSOS,
        etiqueta = "Recursos",
        icono = Icons.AutoMirrored.Filled.MenuBook
    ),
    DestinoBarra(
        ruta = Rutas.HISTORIAL,
        etiqueta = "Historial",
        icono = Icons.Filled.History
    ),
    DestinoBarra(
        ruta = Rutas.CONTACTO,
        etiqueta = "Contacto",
        icono = Icons.AutoMirrored.Filled.ContactSupport
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatalogoUvTheme {
                CatalogoUvApp()
            }
        }
    }
}

@Composable
fun CatalogoUvApp() {
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = Rutas.SPLASH,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Rutas.SPLASH) {
            SplashScreen(
                onFinalizarSplash = {
                    rootNavController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.LOGIN) {
            LoginScreen(
                onInicioSesionExitoso = {
                    rootNavController.navigate(Rutas.PRINCIPAL) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.PRINCIPAL) {
            PantallaPrincipal(
                onCerrarSesion = {
                    rootNavController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.PRINCIPAL) { inclusive = true }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    onCerrarSesion: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as CatalogoApp
    val viewModel: BusquedaViewModel = viewModel(
        factory = BusquedaViewModelFactory(app.repository)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val mostrarBarraInferior = currentDestination == null ||
        destinosBarraInferior.any { destino ->
            currentDestination.hierarchy.any { it.route == destino.ruta }
        }
    val enDetalle = currentDestination?.route == Rutas.DETALLE
    var menuGuardarAbierto by remember { mutableStateOf(false) }
    var menuOverflowAbierto by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            val tituloTopBar = when (currentDestination?.route) {
                Rutas.RECURSOS_TIPOS -> "Explorar por tipo de material"
                Rutas.RECURSOS_DIRECTORIO -> "Directorio de bibliotecas"
                Rutas.RECURSOS_GUIA -> "Guía de uso del catálogo"
                else -> "Catálogo Bibliotecario UV"
            }
            TopAppBar(
                title = {
                    Text(
                        text = tituloTopBar,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    if (!mostrarBarraInferior) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    }
                },
                actions = {
                    val registro = uiState.registroDetalle?.registro
                    if (enDetalle && registro != null) {
                        Box {
                            IconButton(onClick = { menuGuardarAbierto = true }) {
                                Icon(
                                    imageVector = Icons.Filled.BookmarkAdd,
                                    contentDescription = "Guardar registro"
                                )
                            }
                            DropdownMenu(
                                expanded = menuGuardarAbierto,
                                onDismissRequest = { menuGuardarAbierto = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Compartir referencia (BibTeX)") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        menuGuardarAbierto = false
                                        val bibtex = generarBibTeX(registro)
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, registro.titulo)
                                            putExtra(Intent.EXTRA_TEXT, bibtex)
                                        }
                                        val chooser = Intent.createChooser(
                                            sendIntent,
                                            "Compartir referencia (BibTeX)"
                                        )
                                        context.startActivity(chooser)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Copiar al portapapeles") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        menuGuardarAbierto = false
                                        val bibtex = generarBibTeX(registro)
                                        val clipboard = context.getSystemService(
                                            Context.CLIPBOARD_SERVICE
                                        ) as ClipboardManager
                                        clipboard.setPrimaryClip(
                                            ClipData.newPlainText("Referencia BibTeX", bibtex)
                                        )
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Referencia BibTeX copiada al portapapeles"
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Box {
                        IconButton(onClick = { menuOverflowAbierto = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = "Más opciones"
                            )
                        }
                        DropdownMenu(
                            expanded = menuOverflowAbierto,
                            onDismissRequest = { menuOverflowAbierto = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Cerrar sesión") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuOverflowAbierto = false
                                    onCerrarSesion()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            if (mostrarBarraInferior) {
                NavigationBar {
                    destinosBarraInferior.forEach { destino ->
                        val seleccionado = currentDestination?.hierarchy?.any {
                            it.route == destino.ruta
                        } ?: (destino.ruta == Rutas.INICIO)
                        NavigationBarItem(
                            selected = seleccionado,
                            onClick = { navController.navegarAPestana(destino.ruta) },
                            icon = {
                                Icon(
                                    imageVector = destino.icono,
                                    contentDescription = destino.etiqueta
                                )
                            },
                            label = {
                                Text(
                                    text = destino.etiqueta,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.INICIO,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rutas.INICIO) {
                InicioScreen(
                    uiState = uiState,
                    onBuscar = { texto, campo, biblioteca ->
                        viewModel.buscarDesdeInicio(texto, campo, biblioteca)
                        navController.navigate(Rutas.RESULTADOS)
                    },
                    onAbrirDetalle = { id ->
                        navController.navigate(Rutas.detalle(id))
                    },
                    onIrABusquedaAvanzada = {
                        navController.navigate(Rutas.AVANZADA)
                    },
                    onIrAHistorial = {
                        navController.navegarAPestana(Rutas.HISTORIAL)
                    }
                )
            }
            composable(Rutas.RECURSOS) {
                RecursosScreen(
                    onIrATiposMaterial = {
                        navController.navigate(Rutas.RECURSOS_TIPOS)
                    },
                    onIrADirectorio = {
                        navController.navigate(Rutas.RECURSOS_DIRECTORIO)
                    },
                    onIrAGuiaUso = {
                        navController.navigate(Rutas.RECURSOS_GUIA)
                    }
                )
            }
            composable(Rutas.RECURSOS_TIPOS) {
                ExplorarTiposScreen(
                    conteosPorTipo = uiState.conteosPorTipo,
                    onSeleccionarTipo = { tipo ->
                        viewModel.buscarPorTipoMaterial(tipo)
                        navController.navigate(Rutas.RESULTADOS)
                    }
                )
            }
            composable(Rutas.RECURSOS_DIRECTORIO) {
                DirectorioBibliotecasScreen()
            }
            composable(Rutas.RECURSOS_GUIA) {
                GuiaCatalogoScreen()
            }
            composable(Rutas.AVANZADA) {
                BusquedaAvanzadaScreen(
                    estado = uiState.estadoAvanzada,
                    onActualizarFila = viewModel::actualizarFilaAvanzada,
                    onAgregarFila = viewModel::agregarFilaAvanzada,
                    onQuitarFila = { viewModel.quitarFilaAvanzada() },
                    onAlternarTipoItem = viewModel::alternarTipoItemAvanzada,
                    onActualizarBiblioteca = viewModel::actualizarBibliotecaAvanzada,
                    onActualizarSoloDisponibles = viewModel::actualizarSoloDisponiblesAvanzada,
                    onActualizarRango = viewModel::actualizarRangoAvanzada,
                    onActualizarOrden = viewModel::actualizarOrdenAvanzada,
                    onLimpiar = viewModel::limpiarBusquedaAvanzada,
                    onBuscar = {
                        viewModel.buscarDesdeAvanzada()
                        navController.navigate(Rutas.RESULTADOS)
                    }
                )
            }
            composable(Rutas.HISTORIAL) {
                HistorialScreen(
                    historial = uiState.historial,
                    onRepetirBusqueda = { item ->
                        viewModel.repetirBusquedaDesdeHistorial(item)
                        navController.navigate(Rutas.RESULTADOS)
                    },
                    onLimpiarHistorial = viewModel::limpiarHistorial
                )
            }
            composable(Rutas.CONTACTO) {
                ContactoScreen(
                    onMostrarSnackbar = { mensaje ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(mensaje)
                        }
                    }
                )
            }
            composable(Rutas.RESULTADOS) {
                ResultadosScreen(
                    uiState = uiState,
                    onCambiarOrden = viewModel::cambiarOrdenResultados,
                    onAplicarFaceta = viewModel::aplicarFaceta,
                    onQuitarFaceta = viewModel::quitarFaceta,
                    onQuitarTipoItem = viewModel::quitarTipoItemFiltro,
                    onQuitarBiblioteca = viewModel::quitarBibliotecaFiltro,
                    onQuitarRango = viewModel::quitarRangoFiltro,
                    onAlternarSoloDisponibles = viewModel::alternarSoloDisponiblesResultados,
                    onAlternarResaltado = viewModel::alternarResaltado,
                    onRegresarABusquedaAvanzada = {
                        navController.navigate(Rutas.AVANZADA) {
                            launchSingleTop = true
                        }
                    },
                    onAbrirDetalle = { id ->
                        navController.navigate(Rutas.detalle(id))
                    }
                )
            }
            composable(
                route = Rutas.DETALLE,
                arguments = listOf(
                    navArgument("id") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                DetalleScreen(
                    id = id,
                    registroDetalle = uiState.registroDetalle,
                    cargandoDetalle = uiState.cargandoDetalle,
                    onCargarDetalle = viewModel::cargarDetalle,
                    onBuscarPorEnlace = { campo, texto ->
                        viewModel.buscarPorEnlace(campo, texto)
                        navController.navigate(Rutas.RESULTADOS)
                    }
                )
            }
        }
    }
}

private fun NavHostController.navegarAPestana(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Preview(name = "Inicio Claro", showBackground = true)
@Preview(name = "Inicio Oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun InicioScreenPreview() {
    CatalogoUvTheme {
        InicioScreen(
            uiState = BusquedaUiState(cargando = false),
            onBuscar = { _, _, _ -> },
            onAbrirDetalle = {},
            onIrABusquedaAvanzada = {},
            onIrAHistorial = {}
        )
    }
}
