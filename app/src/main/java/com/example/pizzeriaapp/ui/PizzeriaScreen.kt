package com.example.pizzeriaapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeria.data.repository.RepositoryProvider
import com.example.pizzeriaapp.R
import com.example.pizzeriaapp.ui.components.IndicadorProgreso
import com.example.pizzeriaapp.ui.screens.VistaClientes
import com.example.pizzeriaapp.ui.screens.VistaProductos
import com.example.pizzeriaapp.ui.screens.VistaResumen
import com.example.pizzeriaapp.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModelFactory
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Secciones internas gestionadas dentro de la pantalla principal.
 */
enum class SeccionApp(val titulo: String) {
    RESUMEN("Inicio"),
    CLIENTES("Clientes"),
    PRODUCTOS("Productos")
}

/**
 * Pantalla principal con Material Theme 3, logotipo, acceso a Activities mediante Intents explícitos,
 * menú desplegable completo, animaciones Fade In/Out y estado de conectividad.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaScreen(
    estadoRed: String,
    mensajeDeepLink: String,
    onAbrirPedidos: () -> Unit,
    onAbrirRepartidores: () -> Unit,
    onCerrarSesion: () -> Unit,
    factory: PizzeriaViewModelFactory = remember {
        PizzeriaViewModelFactory(RepositoryProvider.pizzeriaRepository)
    }
) {
    val mainViewModel: MainViewModel = viewModel(factory = factory)
    val consultaViewModel: ConsultaViewModel = viewModel(factory = factory)

    // Observación reactiva de estados desde los ViewModels
    val clientes by mainViewModel.clientes.observeAsState(emptyList())
    val pedidos by mainViewModel.pedidos.observeAsState(emptyList())
    val isLoading by mainViewModel.isLoading.observeAsState(false)
    val mensajeProgreso by mainViewModel.mensajeProgreso.observeAsState("")
    val productos by consultaViewModel.productos.observeAsState(emptyList())

    // Estado de navegación persistente ante rotación de pantalla
    var seccionActual by rememberSaveable { mutableStateOf(SeccionApp.RESUMEN) }
    var menuExpandido by remember { mutableStateOf(false) }
    var pantallaVisible by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                mainViewModel.sincronizarDatos()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        pantallaVisible = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kotlin Pizza - ${seccionActual.titulo}") },
                actions = {
                    // Botón para refrescar manualmente los datos del resumen
                    IconButton(onClick = { mainViewModel.generarResumenActualizado() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar resumen")
                    }

                    // Menú desplegable unificado con todas las secciones y cierre de sesión
                    Box {
                        IconButton(onClick = { menuExpandido = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menú de navegación")
                        }
                        DropdownMenu(
                            expanded = menuExpandido,
                            onDismissRequest = { menuExpandido = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Inicio / Resumen") },
                                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                                onClick = {
                                    seccionActual = SeccionApp.RESUMEN
                                    menuExpandido = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Gestión de Clientes") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                onClick = {
                                    seccionActual = SeccionApp.CLIENTES
                                    menuExpandido = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Catálogo de Productos") },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.List,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    seccionActual = SeccionApp.PRODUCTOS
                                    menuExpandido = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Gestión de Pedidos") },
                                leadingIcon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                                onClick = {
                                    menuExpandido = false
                                    onAbrirPedidos()
                                }
                            )

                            HorizontalDivider()

                            // Cierre de sesión ubicado al final del menú para evitar duplicidad en la barra
                            DropdownMenuItem(
                                text = { Text("Cerrar Sesión") },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpandido = false
                                    onCerrarSesion()
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(
                visible = pantallaVisible && !isLoading,
                enter = fadeIn(animationSpec = tween(500)),
                exit = fadeOut(animationSpec = tween(300))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Encabezado con logotipo, estado de red y accesos rápidos a Activities
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = "Logotipo Kotlin Pizza",
                                modifier = Modifier.size(56.dp)
                            )
                            Column {
                                Text(
                                    text = "Kotlin Pizza",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = estadoRed,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        // Banner visible únicamente cuando la app se abre mediante Deep Link externo
                        if (mensajeDeepLink.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            ) {
                                Text(
                                    text = mensajeDeepLink,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        // Accesos rápidos mediante Intents explícitos y cambio de sección
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onAbrirPedidos,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Pedidos")
                            }
                            OutlinedButton(
                                onClick = onAbrirRepartidores,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reparto")
                            }
                            OutlinedButton(
                                onClick = { seccionActual = SeccionApp.CLIENTES },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Clientes")
                            }
                        }
                    }

                    // Contenido dinámico con transiciones Fade In / Fade Out
                    Box(modifier = Modifier.weight(1f)) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = seccionActual == SeccionApp.RESUMEN,
                            enter = fadeIn(tween(400)),
                            exit = fadeOut(tween(250))
                        ) {
                            VistaResumen(clientes = clientes, pedidos = pedidos)
                        }
                        androidx.compose.animation.AnimatedVisibility(
                            visible = seccionActual == SeccionApp.CLIENTES,
                            enter = fadeIn(tween(400)),
                            exit = fadeOut(tween(250))
                        ) {
                            VistaClientes(
                                clientes = clientes,
                                onAgregarCliente = { mainViewModel.agregarCliente(it) },
                                onActualizarCliente = { rut, actualizado ->
                                    mainViewModel.actualizarCliente(rut, actualizado)
                                },
                                onEliminarCliente = { mainViewModel.eliminarCliente(it) }
                            )
                        }
                        androidx.compose.animation.AnimatedVisibility(
                            visible = seccionActual == SeccionApp.PRODUCTOS,
                            enter = fadeIn(tween(400)),
                            exit = fadeOut(tween(250))
                        ) {
                            VistaProductos(productos = productos)
                        }
                    }
                }
            }

            // Indicador de carga centrado durante operaciones asíncronas
            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                IndicadorProgreso(mensaje = mensajeProgreso)
            }
        }
    }
}