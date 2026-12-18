package com.example.pizzeriaapp.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.utils.Validaciones
import com.example.pizzeriaapp.viewmodel.EstadoRegistro

/**
 * Etiqueta legible para los estados de entrega del pedido.
 */
fun formatearEstadoPedido(estado: String): String = when (estado) {
    "EN_PREPARACION" -> "En preparación"
    "EN_CAMINO" -> "En camino"
    "ENTREGADO" -> "Entregado"
    else -> estado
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
 * Formulario de pedido con validaciones en tiempo real, selector de pizza, tamaño,
 * preferencias de entrega y manejo de estado tipado (EstadoRegistro).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioPedido(
    productos: List<Pizza>,
    estadoRegistro: EstadoRegistro,
    onRegistrar: (String, String, String, String, Pizza?, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }
    var tamanoSeleccionado by remember { mutableStateOf("Familiar") }
    var preferenciasEntrega by remember { mutableStateOf("") }

    var menuProductosExpandido by remember { mutableStateOf(false) }
    var pizzaSeleccionada by remember(productos) { mutableStateOf(productos.firstOrNull()) }

    val tamanosDisponibles = listOf("Mediana", "Familiar", "XL")

    // Validaciones reactivas en tiempo real mientras el usuario escribe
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
                // Quita el prefijo si el usuario pega el número completo para evitar duplicar "+56"
                onValueChange = { telefono = it.removePrefix("+56").trimStart() },
                label = { Text("Teléfono (ej: 9 1234 5678)") },
                placeholder = { Text("9 1234 5678") },
                prefix = { Text("+56 ") },
                isError = telefonoInvalido,
                supportingText = {
                    if (telefonoInvalido) Text("Ingresa 9 dígitos (ej: 9 1234 5678)")
                },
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
                            text = { Text("${pizza.nombrePizza} - $${pizza.precioUnitario}") },
                            onClick = {
                                pizzaSeleccionada = pizza
                                menuProductosExpandido = false
                            }
                        )
                    }
                }
            }

            // Selección de tamaño con FilterChips
            Text(
                text = "Tamaño de la pizza",
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tamanosDisponibles.forEach { tamano ->
                    FilterChip(
                        selected = tamanoSeleccionado == tamano,
                        onClick = { tamanoSeleccionado = tamano },
                        label = { Text(tamano) }
                    )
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

            OutlinedTextField(
                value = preferenciasEntrega,
                onValueChange = { preferenciasEntrega = it },
                label = { Text("Preferencias de entrega (opcional)") },
                placeholder = { Text("Ej: Sin timbre, dejar en conserjería") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onRegistrar(
                        nombre,
                        rut,
                        email,
                        telefono,
                        pizzaSeleccionada,
                        cantidad,
                        tamanoSeleccionado,
                        preferenciasEntrega
                    )
                },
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
 * Tarjeta individual de pedido con detalle completo, etiqueta de estado en tiempo real
 * y acciones opcionales para avanzar estado, compartir (Intent implícito) y cancelar.
 */
@Composable
fun ItemPedidoCard(
    pedido: Pedido,
    onCompartir: ((Pedido) -> Unit)? = null,
    onCancelar: ((String) -> Unit)? = null,
    onCambiarEstado: ((String, String) -> Unit)? = null
) {
    val (colorFondoEstado, colorTextoEstado) = when (pedido.estadoEntrega) {
        "ENTREGADO" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "EN_CAMINO" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }

    val siguienteEstado = when (pedido.estadoEntrega) {
        "EN_PREPARACION" -> "EN_CAMINO" to "Marcar En Camino"
        "EN_CAMINO" -> "ENTREGADO" to "Marcar Entregado"
        else -> null
    }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pedido #${pedido.idPedido} - ${pedido.cliente.nombre}",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = colorFondoEstado,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = formatearEstadoPedido(pedido.estadoEntrega),
                        color = colorTextoEstado,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text("${pedido.cantidadPizzas}x ${pedido.tipoPizza.nombrePizza} (${pedido.tamano}) | Total: $${pedido.calcularTotal()}")
            Text(
                text = "Entrega: ${pedido.preferenciasEntrega}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Repartidor: ${pedido.repartidorAsignado}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )

            // Botón rápido para avanzar el estado de seguimiento del pedido
            if (onCambiarEstado != null && siguienteEstado != null) {
                OutlinedButton(
                    onClick = { onCambiarEstado(pedido.idPedido, siguienteEstado.first) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Text(siguienteEstado.second)
                }
            }

            if (onCompartir != null || onCancelar != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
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

/**
 * Diálogo modal reutilizable para crear o editar un cliente con validaciones en tiempo real.
 *
 * @param clienteInicial Cliente a editar, o null cuando se crea un nuevo registro.
 * @param onGuardar Retorna true si la operación tuvo éxito o false si el RUT ya existía.
 */
@Composable
fun ClienteFormDialog(
    clienteInicial: Cliente?,
    onDismiss: () -> Unit,
    onGuardar: (Cliente) -> Boolean
) {
    val esEdicion = clienteInicial != null

    var nombre by remember { mutableStateOf(clienteInicial?.nombre ?: "") }
    var rut by remember { mutableStateOf(clienteInicial?.rut ?: "") }
    var email by remember { mutableStateOf(clienteInicial?.email ?: "") }
    // Precarga solo los 9 dígitos locales ("9 1234 5678") al editar un cliente existente
    var telefono by remember {
        mutableStateOf(
            clienteInicial?.let { Validaciones.obtenerNumeroSinPrefijo(it.telefono) } ?: ""
        )
    }
    var direccion by remember { mutableStateOf(clienteInicial?.direccion ?: "") }
    var preferencias by remember { mutableStateOf(clienteInicial?.preferenciasCompra ?: "Sin preferencias") }
    var errorFormulario by remember { mutableStateOf("") }

    val telefonoInvalido = telefono.isNotEmpty() && !Validaciones.esTelefonoValido(telefono)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (esEdicion) "Editar Cliente" else "Nuevo Cliente") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rut,
                    onValueChange = { rut = it },
                    label = { Text("RUT (ej: 12345678-9)") },
                    enabled = !esEdicion, // El RUT identifica al cliente y no se edita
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
                    // Si el usuario ingresa "+56 9 1234 5678", quita el prefijo para no duplicarlo
                    onValueChange = { telefono = it.removePrefix("+56").trimStart() },
                    label = { Text("Teléfono (ej: 9 1234 5678)") },
                    placeholder = { Text("9 1234 5678") },
                    prefix = { Text("+56 ") },
                    isError = telefonoInvalido,
                    supportingText = {
                        Text(
                            if (telefonoInvalido) "Ingresa 9 dígitos (ej: 9 1234 5678)"
                            else "Se guardará automáticamente con +56"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = direccion,
                    onValueChange = { direccion = it },
                    label = { Text("Dirección") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = preferencias,
                    onValueChange = { preferencias = it },
                    label = { Text("Preferencias de compra") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorFormulario.isNotEmpty()) {
                    Text(
                        text = errorFormulario,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        nombre.isBlank() -> errorFormulario = "Ingresa el nombre del cliente."
                        !esEdicion && !Validaciones.esRutValido(rut) -> errorFormulario = "RUT inválido (ej: 12345678-9)."
                        !Validaciones.esEmailValido(email) -> errorFormulario = "Correo electrónico inválido."
                        !Validaciones.esTelefonoValido(telefono) -> errorFormulario = "Ingresa un teléfono válido de 9 dígitos (ej: 9 1234 5678)."
                        direccion.isBlank() -> errorFormulario = "Ingresa una dirección de referencia."
                        else -> {
                            val rutFinal = if (esEdicion) clienteInicial.rut else Validaciones.normalizarRut(rut)
                            val clienteResultante = Cliente(
                                nombre = nombre.trim(),
                                telefono = Validaciones.formatearTelefono(telefono),
                                email = email.trim(),
                                rut = rutFinal,
                                direccion = direccion.trim(),
                                preferenciasCompra = preferencias.trim().ifEmpty { "Sin preferencias" }
                            )
                            val guardado = onGuardar(clienteResultante)
                            if (guardado) {
                                onDismiss()
                            } else {
                                errorFormulario = "Ya existe un cliente registrado con ese RUT."
                            }
                        }
                    }
                }
            ) {
                Text(if (esEdicion) "Guardar Cambios" else "Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}