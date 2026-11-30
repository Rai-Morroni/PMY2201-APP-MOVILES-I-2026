package com.example.pizzeriaapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza
import com.example.pizzeriaapp.PizzeriaViewModel

// Secciones disponibles para la navegación desde el DropdownMenu
enum class SeccionApp(val titulo: String) {
    RESUMEN("Resumen"),
    CLIENTES("Clientes"),
    PRODUCTOS("Productos"),
    PEDIDOS("Nuevo Pedido")
}

/**
 * Pantalla raíz de la aplicación. Integra TopAppBar con DropdownMenu,
 * notificaciones de progreso y transiciones Fade In / Fade Out con AnimatedVisibility.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaScreen(
    pizzeriaViewModel: PizzeriaViewModel = viewModel()
) {
    // Suscripción reactiva a los estados del ViewModel
    val clientes by pizzeriaViewModel.clientes.observeAsState(emptyList())
    val pedidos by pizzeriaViewModel.pedidos.observeAsState(emptyList())
    val productos by pizzeriaViewModel.productos.observeAsState(emptyList())
    val isLoading by pizzeriaViewModel.isLoading.observeAsState(false)
    val mensajeProgreso by pizzeriaViewModel.mensajeProgreso.observeAsState("")
    val mensajeEstado by pizzeriaViewModel.mensajeEstado.observeAsState("")

    // Control de navegación y visibilidad del menú desplegable
    var seccionActual by remember { mutableStateOf(SeccionApp.RESUMEN) }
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
                    // Botón de actualización manual para disparar la notificación de progreso
                    IconButton(onClick = { pizzeriaViewModel.generarResumenActualizado() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar resumen")
                    }

                    // Contenedor del menú desplegable interactivo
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
            // Animación Fade In/Out al iniciar la app y al alternar con el estado de carga
            AnimatedVisibility(
                visible = pantallaVisible && !isLoading,
                enter = fadeIn(animationSpec = tween(durationMillis = 600)),
                exit = fadeOut(animationSpec = tween(durationMillis = 400))
            ) {
                // Transiciones suaves Fade In/Out al navegar entre las secciones del menú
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
                            mensajeEstado = mensajeEstado,
                            pedidos = pedidos,
                            onRegistrar = { nombre, rut, email, telefono, cantidad ->
                                pizzeriaViewModel.registrarNuevoPedido(nombre, rut, email, telefono, cantidad)
                            }
                        )
                    }
                }
            }

            // Notificación de progreso centrada con transición suave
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

/**
 * Notificación visual de carga con CircularProgressIndicator y mensaje contextual.
 */
@Composable
fun IndicadorProgreso(mensaje: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(24.dp)
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = mensaje.ifEmpty { "Cargando datos..." },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Vista principal con saludo, tarjeta de resumen dinámico e historial de pedidos.
 */
@Composable
fun VistaResumen(clientes: List<Cliente>, pedidos: List<Pedido>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Bienvenidos a la mejor pizzería de la ciudad",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        item {
            ResumenSistemaCard(
                totalClientes = clientes.size,
                totalPedidos = pedidos.size,
                ultimoCliente = clientes.lastOrNull()?.nombre ?: "Sin registros"
            )
        }
        item {
            HorizontalDivider()
            Text(
                text = "Últimos Pedidos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        items(pedidos) { pedido ->
            ItemPedidoCard(pedido = pedido)
        }
    }
}

/**
 * Listado de clientes registrados provenientes del módulo :data.
 */
@Composable
fun VistaClientes(clientes: List<Cliente>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Clientes Registrados (${clientes.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(clientes) { cliente ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = cliente.nombre, fontWeight = FontWeight.Bold)
                    Text(text = "RUT: ${cliente.rut}")
                    Text(text = "Email: ${cliente.email}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "Tel: ${cliente.telefono}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/**
 * Catálogo de pizzas disponibles en el sistema.
 */
@Composable
fun VistaProductos(productos: List<Pizza>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Catálogo de Pizzas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(productos) { pizza ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = pizza.nombrePizza, fontWeight = FontWeight.Bold)
                    Text(text = "Precio unitario: $${pizza.precioUnitario}")
                    Text(
                        text = "Ingredientes: ${pizza.recetaPizza.keys.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/**
 * Pantalla de ingreso de pedidos con formulario validado e historial actualizado.
 */
@Composable
fun VistaRegistroPedidos(
    mensajeEstado: String,
    pedidos: List<Pedido>,
    onRegistrar: (String, String, String, String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FormularioPedido(
                mensajeEstado = mensajeEstado,
                onRegistrar = onRegistrar
            )
        }
        item {
            HorizontalDivider()
            Text(
                text = "Historial de Pedidos (${pedidos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        items(pedidos) { pedido ->
            ItemPedidoCard(pedido = pedido)
        }
    }
}

@Composable
fun ResumenSistemaCard(
    totalClientes: Int,
    totalPedidos: Int,
    ultimoCliente: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Resumen del Sistema",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text("Total de Clientes registrados: $totalClientes")
            Text("Total de Pedidos realizados: $totalPedidos")
            Text("Último Cliente registrado: $ultimoCliente")
        }
    }
}

@Composable
fun FormularioPedido(
    mensajeEstado: String,
    onRegistrar: (String, String, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Nuevo Pedido",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del Cliente") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = rut,
                onValueChange = { rut = it },
                label = { Text("RUT (ej: 12345678-9)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono (9 a 11 dígitos)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = cantidad,
                onValueChange = { cantidad = it },
                label = { Text("Cantidad de Pizzas (1-100)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onRegistrar(nombre, rut, email, telefono, cantidad) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar Pedido")
            }

            if (mensajeEstado.isNotEmpty()) {
                val esError = mensajeEstado.startsWith("Error")
                Text(
                    text = mensajeEstado,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ItemPedidoCard(pedido: Pedido) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Pedido #${pedido.idPedido} - ${pedido.cliente.nombre}",
                fontWeight = FontWeight.Bold
            )
            Text("${pedido.cantidadPizzas}x ${pedido.tipoPizza.nombrePizza} | Total: $${pedido.calcularTotal()}")
            Text("Estado: ${pedido.estado}", style = MaterialTheme.typography.bodySmall)
        }
    }
}