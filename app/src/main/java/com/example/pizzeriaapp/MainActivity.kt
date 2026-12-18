package com.example.pizzeriaapp

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import com.example.pizzeriaapp.receiver.ConectividadReceiver
import com.example.pizzeriaapp.ui.PizzeriaScreen

/**
 * Actividad principal. Gestiona el BroadcastReceiver dinámico de conectividad,
 * permisos de notificación, Deep Links y navegación explícita hacia otras Activities.
 */
class MainActivity : ComponentActivity() {

    private lateinit var conectividadReceiver: ConectividadReceiver
    private val estadoRed = mutableStateOf("Verificando conectividad...")
    private val mensajeDeepLink = mutableStateOf("")

    // Solicitud de permiso de notificaciones en tiempo de ejecución (Android 13+)
    private val solicitarPermisoNotificaciones = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permiso gestionado por el sistema */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            solicitarPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // Procesa enlace externo si la app fue abierta desde pizzeria://confirmar
        intent?.data?.let { uri ->
            if (uri.scheme == "pizzeria" && uri.host == "confirmar") {
                val idPedido = uri.getQueryParameter("id") ?: "N/A"
                mensajeDeepLink.value = "Confirmación recibida desde enlace externo (Pedido #$idPedido)."
            }
        }

        conectividadReceiver = ConectividadReceiver { _, mensaje ->
            estadoRed.value = mensaje
        }

        setContent {
            MaterialTheme {
                PizzeriaScreen(
                    estadoRed = estadoRed.value,
                    mensajeDeepLink = mensajeDeepLink.value,
                    onAbrirPedidos = {
                        startActivity(Intent(this, PedidosActivity::class.java))
                    },
                    onAbrirRepartidores = {
                        startActivity(Intent(this, RepartidoresActivity::class.java))
                    },
                    onCerrarSesion = {
                        // Limpia y retorna a LoginActivity para cambiar de usuario
                        val intentLogin = Intent(this, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        startActivity(intentLogin)
                        finish()
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filtro = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(conectividadReceiver, filtro, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(conectividadReceiver, filtro)
        }
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(conectividadReceiver)
    }
}