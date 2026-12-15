package com.example.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeria.data.repository.RepositoryProvider
import com.example.pizzeriaapp.provider.PizzeriaContentProvider
import com.example.pizzeriaapp.service.NotificacionPedidoService
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModelFactory

/**
 * Actividad para seguimiento de despachos, disparo del Service en segundo plano
 * y consulta del Content Provider de pedidos.
 */
class RepartidoresActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = PizzeriaViewModelFactory(RepositoryProvider.pizzeriaRepository)

        setContent {
            MaterialTheme {
                val mainViewModel: MainViewModel = viewModel(factory = factory)
                val pedidos by mainViewModel.pedidos.observeAsState(emptyList())
                var resultadoProvider by remember { mutableStateOf("") }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Repartidores y Despacho") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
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
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Exportación vía Content Provider",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    OutlinedButton(
                                        onClick = { resultadoProvider = consultarContentProvider() },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Consultar Pedidos (ContentProvider)")
                                    }
                                    if (resultadoProvider.isNotEmpty()) {
                                        Text(
                                            text = resultadoProvider,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Pedidos para Despacho (${pedidos.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        items(pedidos) { pedido ->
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
                                        text = "${pedido.cantidadPizzas}x ${pedido.tipoPizza.nombrePizza}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Button(
                                        onClick = { iniciarSeguimientoReparto(pedido.idPedido, pedido.cliente.nombre) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Despachar y Notificar (Service)")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Inicia NotificacionPedidoService mediante un Intent explícito para enviar alertas en segundo plano.
     */
    private fun iniciarSeguimientoReparto(idPedido: String, nombreCliente: String) {
        val intentServicio = Intent(this, NotificacionPedidoService::class.java).apply {
            putExtra(NotificacionPedidoService.EXTRA_ID_PEDIDO, idPedido)
            putExtra(NotificacionPedidoService.EXTRA_CLIENTE, nombreCliente)
        }
        startService(intentServicio)
        Toast.makeText(
            this,
            "Servicio iniciado para Pedido #$idPedido. Revisa tus notificaciones.",
            Toast.LENGTH_SHORT
        ).show()
    }

    /**
     * Consulta la URI pública de PizzeriaContentProvider y formatea los registros retornados.
     */
    private fun consultarContentProvider(): String {
        val registros = mutableListOf<String>()
        contentResolver.query(PizzeriaContentProvider.CONTENT_URI, null, null, null, null)?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(0)
                val cliente = cursor.getString(1)
                val producto = cursor.getString(2)
                registros.add("• #$id | $cliente ($producto)")
            }
        }
        return if (registros.isEmpty()) {
            "Sin registros en ContentProvider."
        } else {
            "Registros expuestos (${registros.size}):\n" + registros.joinToString("\n")
        }
    }
}