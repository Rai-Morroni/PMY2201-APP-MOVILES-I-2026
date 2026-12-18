package com.example.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeria.data.repository.RepositoryProvider
import com.example.pizzeriaapp.provider.PizzeriaContentProvider
import com.example.pizzeriaapp.service.NotificacionPedidoService
import com.example.pizzeriaapp.ui.screens.RepartidoresScreen
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModelFactory

/**
 * Actividad coordinadora de despachos: delega la UI a RepartidoresScreen
 * e integra el Foreground Service y el Content Provider.
 */
class RepartidoresActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = PizzeriaViewModelFactory(RepositoryProvider.pizzeriaRepository)

        setContent {
            MaterialTheme {
                val mainViewModel: MainViewModel = viewModel(factory = factory)
                val pedidos by mainViewModel.pedidos.observeAsState(emptyList())
                val repartidores by mainViewModel.repartidores.observeAsState(emptyList())
                var resultadoProvider by remember { mutableStateOf("") }

                RepartidoresScreen(
                    pedidos = pedidos,
                    repartidores = repartidores,
                    resultadoProvider = resultadoProvider,
                    onVolver = { finish() },
                    onConsultarProvider = { resultadoProvider = consultarContentProvider() },
                    onAsignarRepartidor = { idPedido, repartidor ->
                        mainViewModel.asignarRepartidor(idPedido, repartidor)
                    },
                    onCambiarEstado = { idPedido, nuevoEstado ->
                        mainViewModel.actualizarEstadoPedido(idPedido, nuevoEstado)
                    },
                    onDespachar = { idPedido, nombreCliente ->
                        mainViewModel.actualizarEstadoPedido(idPedido, "EN_CAMINO")
                        iniciarSeguimientoReparto(idPedido, nombreCliente)
                    }
                )
            }
        }
    }

    /**
     * Inicia NotificacionPedidoService como Foreground Service para garantizar continuidad.
     */
    private fun iniciarSeguimientoReparto(idPedido: String, nombreCliente: String) {
        val intentServicio = Intent(this, NotificacionPedidoService::class.java).apply {
            putExtra(NotificacionPedidoService.EXTRA_ID_PEDIDO, idPedido)
            putExtra(NotificacionPedidoService.EXTRA_CLIENTE, nombreCliente)
        }
        ContextCompat.startForegroundService(this, intentServicio)
        Toast.makeText(
            this,
            "Foreground Service iniciado para Pedido #$idPedido.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun consultarContentProvider(): String {
        return try {
            val registros = mutableListOf<String>()
            contentResolver.query(PizzeriaContentProvider.CONTENT_URI, null, null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getString(0)
                    val cliente = cursor.getString(1)
                    val producto = cursor.getString(2)
                    registros.add("• #$id | $cliente ($producto)")
                }
            }
            if (registros.isEmpty()) {
                "Sin registros en ContentProvider."
            } else {
                "Registros expuestos (${registros.size}):\n" + registros.joinToString("\n")
            }
        } catch (e: SecurityException) {
            "Error de permisos: ${e.message}"
        } catch (e: Exception) {
            "Error al consultar ContentProvider: ${e.message}"
        }
    }
}