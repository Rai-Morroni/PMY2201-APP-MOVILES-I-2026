package com.example.pizzeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeria.data.Pedido
import com.example.pizzeriaapp.ui.components.ConsultaProviderCard
import com.example.pizzeriaapp.ui.components.PedidoDespachoCard

/**
 * Pantalla desacoplada para la gestión de despachos y consulta del Content Provider.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepartidoresScreen(
    pedidos: List<Pedido>,
    resultadoProvider: String,
    onVolver: () -> Unit,
    onConsultarProvider: () -> Unit,
    onDespachar: (String, String) -> Unit
) {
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
                    text = "Pedidos para Despacho (${pedidos.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            items(pedidos, key = { it.idPedido }) { pedido ->
                PedidoDespachoCard(
                    pedido = pedido,
                    onDespachar = onDespachar
                )
            }
        }
    }
}