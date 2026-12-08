package com.example.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza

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
 * Tarjeta de solo lectura que despliega los contadores globales del sistema.
 */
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

/**
 * Formulario con estado local para el ingreso de cliente, selección de producto y cantidad.
 * Delega la validación y persistencia al callback onRegistrar (state hoisting).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioPedido(
    productos: List<Pizza>,
    mensajeEstado: String,
    onRegistrar: (String, String, String, String, Pizza?, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }

    // Estado del selector desplegable de productos
    var menuProductosExpandido by remember { mutableStateOf(false) }
    var pizzaSeleccionada by remember(productos) { mutableStateOf(productos.firstOrNull()) }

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

            // Selector desplegable de pizzas del catálogo
            ExposedDropdownMenuBox(
                expanded = menuProductosExpandido,
                onExpandedChange = { menuProductosExpandido = !menuProductosExpandido },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = pizzaSeleccionada?.let { "${it.nombrePizza} ($${it.precioUnitario})" }
                        ?: "Seleccionar pizza",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Producto") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuProductosExpandido) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuProductosExpandido,
                    onDismissRequest = { menuProductosExpandido = false }
                ) {
                    productos.forEach { pizza ->
                        DropdownMenuItem(
                            text = { Text("${pizza.nombrePizza} - $${pizza.precioUnitario}") },
                            onClick = {
                                pizzaSeleccionada = pizza
                                menuProductosExpandido = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = cantidad,
                onValueChange = { cantidad = it },
                label = { Text("Cantidad de Pizzas (1-100)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onRegistrar(nombre, rut, email, telefono, pizzaSeleccionada, cantidad) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar Pedido")
            }

            // Retroalimentación visual diferenciada para errores de validación y éxito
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

/**
 * Representación visual de un registro individual dentro del historial de pedidos.
 */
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