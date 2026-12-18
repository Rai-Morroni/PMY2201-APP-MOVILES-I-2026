package com.example.pizzeriaapp.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeria.data.Pedido

/**
 * Tarjeta individual de despacho con asignación de repartidor,
 * cambio de estado en tiempo real y disparo del Foreground Service.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidoDespachoCard(
    pedido: Pedido,
    repartidores: List<String>,
    onAsignarRepartidor: (String, String) -> Unit,
    onCambiarEstado: (String, String) -> Unit,
    onDespachar: (String, String) -> Unit
) {
    var menuRepartidorExpandido by remember { mutableStateOf(false) }

    val estados = listOf(
        "EN_PREPARACION" to "En preparación",
        "EN_CAMINO" to "En camino",
        "ENTREGADO" to "Entregado"
    )

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Pedido #${pedido.idPedido} - ${pedido.cliente.nombre}",
                fontWeight = FontWeight.Bold
            )
            Text("Dirección: ${pedido.cliente.direccion}")
            Text(
                text = "${pedido.cantidadPizzas}x ${pedido.tipoPizza.nombrePizza} (${pedido.tamano}) | ${pedido.preferenciasEntrega}",
                style = MaterialTheme.typography.bodySmall
            )

            // Selector desplegable para asignar repartidor al pedido
            ExposedDropdownMenuBox(
                expanded = menuRepartidorExpandido,
                onExpandedChange = { menuRepartidorExpandido = !menuRepartidorExpandido },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = pedido.repartidorAsignado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Repartidor asignado") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuRepartidorExpandido) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuRepartidorExpandido,
                    onDismissRequest = { menuRepartidorExpandido = false }
                ) {
                    repartidores.forEach { repartidor ->
                        DropdownMenuItem(
                            text = { Text(repartidor) },
                            onClick = {
                                onAsignarRepartidor(pedido.idPedido, repartidor)
                                menuRepartidorExpandido = false
                            }
                        )
                    }
                }
            }

            // Chips para actualizar el estado de entrega en tiempo real
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                estados.forEach { (clave, etiqueta) ->
                    FilterChip(
                        selected = pedido.estadoEntrega == clave,
                        onClick = { onCambiarEstado(pedido.idPedido, clave) },
                        label = { Text(etiqueta) }
                    )
                }
            }

            Button(
                onClick = { onDespachar(pedido.idPedido, pedido.cliente.nombre) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Despachar y Notificar (Service)")
            }
        }
    }
}