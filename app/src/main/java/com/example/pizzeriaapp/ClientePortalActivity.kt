package com.example.pizzeriaapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeria.data.repository.RepositoryProvider
import com.example.pizzeriaapp.service.NotificacionesHelper
import com.example.pizzeriaapp.ui.screens.ClientePortalScreen
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModelFactory

/**
 * Actividad exclusiva para clientes autenticados.
 * Filtra sus pedidos, muestra promociones y dispara alertas automáticas de entrega y descuentos.
 */
class ClientePortalActivity : ComponentActivity() {

    private var nombreClienteActual: String = "Cliente"

    // Solicitud de permiso en tiempo de ejecución para Android 13+ (API 33+)
    private val solicitarPermisoNotificaciones = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            emitirNotificacionesCliente(nombreClienteActual)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        nombreClienteActual = intent.getStringExtra("extra_nombre_cliente") ?: "Cliente"
        val factory = PizzeriaViewModelFactory(RepositoryProvider.pizzeriaRepository)

        // Evita reenviar alertas en cada rotación de pantalla
        if (savedInstanceState == null) {
            if (NotificacionesHelper.tienePermisoNotificaciones(this)) {
                emitirNotificacionesCliente(nombreClienteActual)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                solicitarPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            MaterialTheme {
                val mainViewModel: MainViewModel = viewModel(factory = factory)
                val todosPedidos by mainViewModel.pedidos.observeAsState(emptyList())

                // Filtra para que el cliente solo visualice sus propios pedidos
                val pedidosCliente = todosPedidos.filter {
                    it.cliente.nombre.equals(nombreClienteActual, ignoreCase = true)
                }

                ClientePortalScreen(
                    nombreCliente = nombreClienteActual,
                    pedidos = pedidosCliente,
                    onCerrarSesion = { finish() }
                )
            }
        }
    }

    /**
     * Consulta los pedidos del cliente y dispara notificaciones de promoción y recordatorio.
     */
    private fun emitirNotificacionesCliente(nombreCliente: String) {
        val pedidosCliente = RepositoryProvider.pizzeriaRepository.obtenerPedidos().filter {
            it.cliente.nombre.equals(nombreCliente, ignoreCase = true)
        }
        NotificacionesHelper.notificarPromocion(this, nombreCliente)
        NotificacionesHelper.notificarRecordatoriosPedidos(this, pedidosCliente)
    }
}