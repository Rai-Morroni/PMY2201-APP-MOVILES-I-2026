package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza
import com.example.pizzeriaapp.ui.components.ClienteFormDialog
import com.example.pizzeriaapp.ui.components.FormularioPedido
import com.example.pizzeriaapp.ui.components.ItemPedidoCard
import com.example.pizzeriaapp.ui.components.ResumenSistemaCard
import com.example.pizzeriaapp.viewmodel.EstadoRegistro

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
        items(pedidos, key = { it.idPedido }) { pedido ->
            ItemPedidoCard(pedido = pedido)
        }
    }
}

/**
 * Gestión completa de clientes (CRUD): búsqueda en vivo, alta, edición y eliminación confirmada.
 */
@Composable
fun VistaClientes(
    clientes: List<Cliente>,
    onAgregarCliente: (Cliente) -> Boolean,
    onActualizarCliente: (String, Cliente) -> Boolean,
    onEliminarCliente: (String) -> Unit
) {
    var consultaBusqueda by remember { mutableStateOf("") }
    var mostrarDialogoCrear by remember { mutableStateOf(false) }
    var clienteAEditar by remember { mutableStateOf<Cliente?>(null) }
    var clienteAEliminar by remember { mutableStateOf<Cliente?>(null) }

    // Filtrado en vivo por nombre, RUT o correo electrónico
    val clientesFiltrados = remember(clientes, consultaBusqueda) {
        if (consultaBusqueda.isBlank()) {
            clientes
        } else {
            val texto = consultaBusqueda.trim()
            clientes.filter {
                it.nombre.contains(texto, ignoreCase = true) ||
                        it.rut.contains(texto, ignoreCase = true) ||
                        it.email.contains(texto, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Clientes (${clientesFiltrados.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(onClick = { mostrarDialogoCrear = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text(" Nuevo")
                }
            }
        }
        item {
            OutlinedTextField(
                value = consultaBusqueda,
                onValueChange = { consultaBusqueda = it },
                label = { Text("Buscar por nombre, RUT o correo") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (clientesFiltrados.isEmpty()) {
            item {
                Text(
                    text = "No se encontraron clientes para la búsqueda actual.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(clientesFiltrados, key = { it.rut }) { cliente ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = cliente.nombre, fontWeight = FontWeight.Bold)
                        Text(text = "RUT: ${cliente.rut}")
                        Text(text = "Email: ${cliente.email}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Tel: ${cliente.telefono}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Dirección: ${cliente.direccion}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Preferencias: ${cliente.preferenciasCompra}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { clienteAEditar = cliente },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null)
                                Text(" Editar")
                            }
                            OutlinedButton(
                                onClick = { clienteAEliminar = cliente },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Text(" Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo para agregar un nuevo cliente
    if (mostrarDialogoCrear) {
        ClienteFormDialog(
            clienteInicial = null,
            onDismiss = { mostrarDialogoCrear = false },
            onGuardar = onAgregarCliente
        )
    }

    // Diálogo para editar el cliente seleccionado
    clienteAEditar?.let { cliente ->
        ClienteFormDialog(
            clienteInicial = cliente,
            onDismiss = { clienteAEditar = null },
            onGuardar = { actualizado -> onActualizarCliente(cliente.rut, actualizado) }
        )
    }

    // Confirmación previa antes de eliminar un cliente
    clienteAEliminar?.let { cliente ->
        AlertDialog(
            onDismissRequest = { clienteAEliminar = null },
            title = { Text("Eliminar Cliente") },
            text = {
                Text(
                    "¿Seguro que deseas eliminar a ${cliente.nombre} (${cliente.rut})? " +
                            "Sus pedidos registrados se conservarán en el historial."
                )
            },            confirmButton = {
                Button(
                    onClick = {
                        onEliminarCliente(cliente.rut)
                        clienteAEliminar = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { clienteAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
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
        items(productos, key = { it.nombrePizza }) { pizza ->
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
 * Pantalla de pedidos con formulario validado, buscador, filtros por estado
 * y ordenamiento dinámico del historial.
 */
@Composable
fun VistaRegistroPedidos(
    productos: List<Pizza>,
    estadoRegistro: EstadoRegistro,
    pedidos: List<Pedido>,
    onRegistrar: (String, String, String, String, Pizza?, String, String, String) -> Unit,
    onCompartir: ((Pedido) -> Unit)? = null,
    onCancelar: ((String) -> Unit)? = null,
    onCambiarEstado: ((String, String) -> Unit)? = null
) {
    var busquedaPedido by remember { mutableStateOf("") }
    var filtroEstado by remember { mutableStateOf("TODOS") }
    var criterioOrden by remember { mutableStateOf("RECIENTES") }

    val opcionesEstado = listOf(
        "TODOS" to "Todos",
        "EN_PREPARACION" to "En preparación",
        "EN_CAMINO" to "En camino",
        "ENTREGADO" to "Entregado"
    )
    val opcionesOrden = listOf(
        "RECIENTES" to "Más recientes",
        "TOTAL_DESC" to "Mayor total",
        "CLIENTE_AZ" to "Cliente A-Z"
    )

    // Aplicación encadenada de filtro por estado, búsqueda y ordenamiento
    val pedidosProcesados = remember(pedidos, busquedaPedido, filtroEstado, criterioOrden) {
        val filtrados = pedidos.filter { pedido ->
            val coincideEstado = filtroEstado == "TODOS" || pedido.estadoEntrega == filtroEstado
            val texto = busquedaPedido.trim()
            val coincideTexto = texto.isEmpty() ||
                    pedido.idPedido.contains(texto, ignoreCase = true) ||
                    pedido.cliente.nombre.contains(texto, ignoreCase = true) ||
                    pedido.tipoPizza.nombrePizza.contains(texto, ignoreCase = true)
            coincideEstado && coincideTexto
        }

        when (criterioOrden) {
            "TOTAL_DESC" -> filtrados.sortedByDescending { it.calcularTotal() }
            "CLIENTE_AZ" -> filtrados.sortedBy { it.cliente.nombre.lowercase() }
            else -> filtrados.reversed()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FormularioPedido(
                productos = productos,
                estadoRegistro = estadoRegistro,
                onRegistrar = onRegistrar
            )
        }
        item {
            HorizontalDivider()
            Text(
                text = "Historial de Pedidos (${pedidosProcesados.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        item {
            OutlinedTextField(
                value = busquedaPedido,
                onValueChange = { busquedaPedido = it },
                label = { Text("Buscar por ID, cliente o pizza") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                opcionesEstado.forEach { (clave, etiqueta) ->
                    FilterChip(
                        selected = filtroEstado == clave,
                        onClick = { filtroEstado = clave },
                        label = { Text(etiqueta) }
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                opcionesOrden.forEach { (clave, etiqueta) ->
                    FilterChip(
                        selected = criterioOrden == clave,
                        onClick = { criterioOrden = clave },
                        label = { Text("Orden: $etiqueta") }
                    )
                }
            }
        }

        if (pedidosProcesados.isEmpty()) {
            item {
                Text(
                    text = "No hay pedidos que coincidan con el filtro aplicado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(pedidosProcesados, key = { it.idPedido }) { pedido ->
                ItemPedidoCard(
                    pedido = pedido,
                    onCompartir = onCompartir,
                    onCancelar = onCancelar,
                    onCambiarEstado = onCambiarEstado
                )
            }
        }
    }
}