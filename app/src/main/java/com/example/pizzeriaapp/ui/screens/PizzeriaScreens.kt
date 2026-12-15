package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza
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
 * Pantalla de ingreso de pedidos con formulario validado, selector de productos e historial.
 */
@Composable
fun VistaRegistroPedidos(
    productos: List<Pizza>,
    estadoRegistro: EstadoRegistro,
    pedidos: List<Pedido>,
    onRegistrar: (String, String, String, String, Pizza?, String) -> Unit,
    onCompartir: ((Pedido) -> Unit)? = null,
    onCancelar: ((String) -> Unit)? = null
) {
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
                text = "Historial de Pedidos (${pedidos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        items(pedidos) { pedido ->
            ItemPedidoCard(
                pedido = pedido,
                onCompartir = onCompartir,
                onCancelar = onCancelar
            )
        }
    }
}