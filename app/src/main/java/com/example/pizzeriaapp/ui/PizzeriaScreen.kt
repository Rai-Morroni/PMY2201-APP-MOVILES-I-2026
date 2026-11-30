package com.example.pizzeriaapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeria.data.Pedido
import com.example.pizzeriaapp.PizzeriaViewModel

/**
 * Pantalla principal. Suscribe la interfaz a los LiveData del ViewModel
 * y coordina el scroll unificado mediante LazyColumn.
 */
@Composable
fun PizzeriaScreen(
    modifier: Modifier = Modifier,
    pizzeriaViewModel: PizzeriaViewModel = viewModel()
) {
    // Suscripción reactiva al estado expuesto por el ViewModel
    val clientes by pizzeriaViewModel.clientes.observeAsState(emptyList())
    val pedidos by pizzeriaViewModel.pedidos.observeAsState(emptyList())
    val mensajeEstado by pizzeriaViewModel.mensajeEstado.observeAsState("")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado de la aplicación
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Kotlin Pizza",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Bienvenidos a la mejor pizzería de la ciudad",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Indicadores dinámicos del sistema
        item {
            ResumenSistemaCard(
                totalClientes = clientes.size,
                totalPedidos = pedidos.size,
                ultimoCliente = clientes.lastOrNull()?.nombre ?: "Sin registros"
            )
        }

        // Formulario de captura de datos
        item {
            FormularioPedido(
                mensajeEstado = mensajeEstado,
                onRegistrar = { nombre, rut, email, telefono, cantidad ->
                    pizzeriaViewModel.registrarNuevoPedido(nombre, rut, email, telefono, cantidad)
                }
            )
        }

        // Separador y título del historial
        item {
            HorizontalDivider()
            Text(
                text = "Historial de Pedidos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Renderizado eficiente de la lista de pedidos
        items(pedidos) { pedido ->
            ItemPedidoCard(pedido = pedido)
        }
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
 * Formulario con estado local (remember) para el ingreso de cliente y pedido.
 * Delega la validación y persistencia al callback onRegistrar (state hoisting).
 */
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