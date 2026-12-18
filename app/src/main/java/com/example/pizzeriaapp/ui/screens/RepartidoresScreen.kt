package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeria.data.Pedido
import com.example.pizzeriaapp.ui.components.ConsultaProviderCard
import com.example.pizzeriaapp.ui.components.PedidoDespachoCard

/**
 * Pantalla desacoplada para la coordinación de despachos, asignación de repartidores,
 * filtrado por estado y consulta del Content Provider.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepartidoresScreen(
    pedidos: List<Pedido>,
    repartidores: List<String>,
    resultadoProvider: String,
    onVolver: () -> Unit,
    onConsultarProvider: () -> Unit,
    onAsignarRepartidor: (String, String) -> Unit,
    onCambiarEstado: (String, String) -> Unit,
    onDespachar: (String, String) -> Unit
) {
    var filtroEstado by remember { mutableStateOf("TODOS") }
    val opcionesEstado = listOf(
        "TODOS" to "Todos",
        "EN_PREPARACION" to "En preparación",
        "EN_CAMINO" to "En camino",
        "ENTREGADO" to "Entregado"
    )

    val pedidosFiltrados = remember(pedidos, filtroEstado) {
        if (filtroEstado == "TODOS") pedidos else pedidos.filter { it.estadoEntrega == filtroEstado }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Repartidores y Despacho") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ConsultaProviderCard(
                    resultadoProvider = resultadoProvider,
                    onConsultar = onConsultarProvider
                )
            }
            item {
                Text(
                    text = "Pedidos para Despacho (${pedidosFiltrados.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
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
            items(pedidosFiltrados, key = { it.idPedido }) { pedido ->
                PedidoDespachoCard(
                    pedido = pedido,
                    repartidores = repartidores,
                    onAsignarRepartidor = onAsignarRepartidor,
                    onCambiarEstado = onCambiarEstado,
                    onDespachar = onDespachar
                )
            }
        }
    }
}