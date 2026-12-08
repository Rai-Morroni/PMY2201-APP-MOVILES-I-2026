package com.example.pizzeriaapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.components.IndicadorProgreso
import com.example.pizzeriaapp.ui.screens.VistaClientes
import com.example.pizzeriaapp.ui.screens.VistaProductos
import com.example.pizzeriaapp.ui.screens.VistaRegistroPedidos
import com.example.pizzeriaapp.ui.screens.VistaResumen
import com.example.pizzeriaapp.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.RegistroViewModel

// Secciones disponibles para la navegación desde el DropdownMenu
enum class SeccionApp(val titulo: String) {
    RESUMEN("Resumen"),
    CLIENTES("Clientes"),
    PRODUCTOS("Productos"),
    PEDIDOS("Nuevo Pedido")
}

/**
 * Pantalla raíz de la aplicación. Conecta los tres ViewModels (MVVM)
 * con las vistas independientes manteniendo los Composables libres de lógica de negocio (KISS).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaScreen(
    mainViewModel: MainViewModel = viewModel(),
    registroViewModel: RegistroViewModel = viewModel(),
    consultaViewModel: ConsultaViewModel = viewModel()
) {
    // Estados observados desde MainViewModel
    val clientes by mainViewModel.clientes.observeAsState(emptyList())
    val pedidos by mainViewModel.pedidos.observeAsState(emptyList())
    val isLoadingMain by mainViewModel.isLoading.observeAsState(false)
    val mensajeProgresoMain by mainViewModel.mensajeProgreso.observeAsState("")

    // Estados observados desde RegistroViewModel
    val isLoadingRegistro by registroViewModel.isLoading.observeAsState(false)
    val mensajeProgresoRegistro by registroViewModel.mensajeProgreso.observeAsState("")
    val mensajeEstado by registroViewModel.mensajeEstado.observeAsState("")

    // Estados observados desde ConsultaViewModel
    val productos by consultaViewModel.productos.observeAsState(emptyList())

    // Estado unificado de carga para la notificación de progreso
    val isLoading = isLoadingMain || isLoadingRegistro
    val mensajeProgreso = if (isLoadingRegistro) mensajeProgresoRegistro else mensajeProgresoMain

    // Control de navegación persistente ante cambios de configuración (rotación)
    var seccionActual by rememberSaveable { mutableStateOf(SeccionApp.RESUMEN) }
    var menuExpandido by remember { mutableStateOf(false) }

    // Control de animación Fade In inicial al montar la pantalla principal
    var pantallaVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        pantallaVisible = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kotlin Pizza - ${seccionActual.titulo}") },
                actions = {
                    IconButton(onClick = { mainViewModel.generarResumenActualizado() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar resumen")
                    }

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
                                leadingIcon = { Icon(Icons.Default.List, contentDescription = null) },
                                onClick = {
                                    seccionActual = SeccionApp.PRODUCTOS
                                    menuExpandido = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Registrar Pedido") },
                                leadingIcon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                                onClick = {
                                    seccionActual = SeccionApp.PEDIDOS
                                    menuExpandido = false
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
                enter = fadeIn(animationSpec = tween(durationMillis = 600)),
                exit = fadeOut(animationSpec = tween(durationMillis = 400))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedVisibility(
                        visible = seccionActual == SeccionApp.RESUMEN,
                        enter = fadeIn(tween(500)),
                        exit = fadeOut(tween(300))
                    ) {
                        VistaResumen(clientes = clientes, pedidos = pedidos)
                    }

                    AnimatedVisibility(
                        visible = seccionActual == SeccionApp.CLIENTES,
                        enter = fadeIn(tween(500)),
                        exit = fadeOut(tween(300))
                    ) {
                        VistaClientes(clientes = clientes)
                    }

                    AnimatedVisibility(
                        visible = seccionActual == SeccionApp.PRODUCTOS,
                        enter = fadeIn(tween(500)),
                        exit = fadeOut(tween(300))
                    ) {
                        VistaProductos(productos = productos)
                    }

                    AnimatedVisibility(
                        visible = seccionActual == SeccionApp.PEDIDOS,
                        enter = fadeIn(tween(500)),
                        exit = fadeOut(tween(300))
                    ) {
                        VistaRegistroPedidos(
                            productos = productos,
                            mensajeEstado = mensajeEstado,
                            pedidos = pedidos,
                            onRegistrar = { nombre, rut, email, telefono, pizza, cantidad ->
                                registroViewModel.registrarNuevoPedido(
                                    nombre = nombre,
                                    rut = rut,
                                    email = email,
                                    telefono = telefono,
                                    pizzaSeleccionada = pizza,
                                    cantidadTexto = cantidad,
                                    onRegistroExitoso = { mainViewModel.sincronizarDatos() }
                                )
                            }
                        )
                    }
                }
            }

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