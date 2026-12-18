package com.example.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeria.data.Pedido

/**
 * Tarjeta individual de despacho para iniciar el seguimiento de un pedido mediante Foreground Service.
 */
@Composable
fun PedidoDespachoCard(
    pedido: Pedido,
    onDespachar: (String, String) -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Pedido #${pedido.idPedido} - ${pedido.cliente.nombre}",
                fontWeight = FontWeight.Bold
            )
            Text("Dirección: ${pedido.cliente.direccion}")
            Text(
                text = "${pedido.cantidadPizzas}x ${pedido.tipoPizza.nombrePizza} | Estado: ${pedido.estado}",
                style = MaterialTheme.typography.bodySmall
            )
            Button(
                onClick = { onDespachar(pedido.idPedido, pedido.cliente.nombre) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Despachar y Notificar (Service)")
            }
        }
    }
}