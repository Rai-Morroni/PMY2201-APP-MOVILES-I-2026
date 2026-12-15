package com.example.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import cl.duoc.pizzeria.utils.Validaciones
import com.example.pizzeriaapp.viewmodel.EstadoRegistro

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
 * Formulario con validaciones en tiempo real y manejo de estado tipado (EstadoRegistro).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioPedido(
    productos: List<Pizza>,
    estadoRegistro: EstadoRegistro,
    onRegistrar: (String, String, String, String, Pizza?, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }

    var menuProductosExpandido by remember { mutableStateOf(false) }
    var pizzaSeleccionada by remember(productos) { mutableStateOf(productos.firstOrNull()) }

    // Validaciones reactivas en tiempo real (se activan cuando el usuario comienza a escribir)
    val rutInvalido = rut.isNotEmpty() && !Validaciones.esRutValido(rut)
    val emailInvalido = email.isNotEmpty() && !Validaciones.esEmailValido(email)
    val telefonoInvalido = telefono.isNotEmpty() && !Validaciones.esTelefonoValido(telefono)
    val cantidadInvalida = cantidad.isNotEmpty() && !Validaciones.esCantidadValida(cantidad.toIntOrNull() ?: 0)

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
                isError = rutInvalido,
                supportingText = { if (rutInvalido) Text("Formato esperado: 12345678-9") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                isError = emailInvalido,
                supportingText = { if (emailInvalido) Text("Ingresa un correo válido") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono (9 a 11 dígitos)") },
                isError = telefonoInvalido,
                supportingText = { if (telefonoInvalido) Text("Debe contener entre 9 y 11 dígitos") },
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
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuProductosExpandido,
                    onDismissRequest = { menuProductosExpandido = false }
                ) {
                    productos.forEach { pizza ->
                        DropdownMenuItem(
                            text = { Text("${pizza.nombrePizza} -$${pizza.precioUnitario}") },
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
                isError = cantidadInvalida,
                supportingText = { if (cantidadInvalida) Text("Rango permitido: 1 a 100") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onRegistrar(nombre, rut, email, telefono, pizzaSeleccionada, cantidad) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirmar Pedido")
            }

            // Renderizado seguro según el estado tipado EstadoRegistro
            when (estadoRegistro) {
                is EstadoRegistro.Exito -> {
                    Text(
                        text = estadoRegistro.mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                is EstadoRegistro.Error -> {
                    Text(
                        text = estadoRegistro.mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                EstadoRegistro.Inicial -> Unit
            }
        }
    }
}

/**
 * Tarjeta individual de pedido con acciones opcionales para compartir (Intent implícito) y cancelar.
 */
@Composable
fun ItemPedidoCard(
    pedido: Pedido,
    onCompartir: ((Pedido) -> Unit)? = null,
    onCancelar: ((String) -> Unit)? = null
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Pedido #${pedido.idPedido} -${pedido.cliente.nombre}",
                fontWeight = FontWeight.Bold
            )
            Text("${pedido.cantidadPizzas}x ${pedido.tipoPizza.nombrePizza} | Total:$${pedido.calcularTotal()}")
            Text("Estado: ${pedido.estado}", style = MaterialTheme.typography.bodySmall)

            if (onCompartir != null || onCancelar != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onCompartir != null) {
                        OutlinedButton(
                            onClick = { onCompartir(pedido) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Text(" Compartir")
                        }
                    }
                    if (onCancelar != null) {
                        OutlinedButton(
                            onClick = { onCancelar(pedido.idPedido) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Text(" Cancelar")
                        }
                    }
                }
            }
        }
    }
}