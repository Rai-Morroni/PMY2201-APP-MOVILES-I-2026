package com.example.pizzeriaapp.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Servicio en segundo plano (Started Service) encargado de simular el seguimiento
 * del reparto y emitir notificaciones automáticas al cliente.
 */
class NotificacionPedidoService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val CHANNEL_ID = "pizzeria_pedidos_channel"
        const val EXTRA_ID_PEDIDO = "extra_id_pedido"
        const val EXTRA_CLIENTE = "extra_cliente"
        private const val TAG = "NotificacionPedidoSvc"
    }

    override fun onCreate() {
        super.onCreate()
        crearCanalNotificaciones()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val idPedido = intent?.getStringExtra(EXTRA_ID_PEDIDO) ?: "1001"
        val nombreCliente = intent?.getStringExtra(EXTRA_CLIENTE) ?: "Cliente"

        // Ejecución asíncrona en segundo plano para no bloquear el hilo principal
        serviceScope.launch {
            Log.d(TAG, "Iniciando seguimiento en segundo plano para Pedido #$idPedido")
            mostrarNotificacion(
                idNotificacion = 101,
                titulo = "Kotlin Pizza - Pedido #$idPedido en camino",
                contenido = "Hola $nombreCliente, tu pedido salió del local con nuestro repartidor."
            )

            delay(4000)

            mostrarNotificacion(
                idNotificacion = 102,
                titulo = "Kotlin Pizza - Pedido #$idPedido entregado",
                contenido = "$nombreCliente, tu pedido ha llegado a destino. ¡Buen provecho!"
            )
            Log.d(TAG, "Seguimiento finalizado para Pedido #$idPedido")

            // Detiene el servicio automáticamente al concluir la tarea
            stopSelf(startId)
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    /**
     * Registra el canal de notificaciones requerido a partir de Android 8.0 (API 26).
     */
    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CHANNEL_ID,
                "Seguimiento de Pedidos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones automáticas sobre el estado del reparto."
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    /**
     * Construye y despacha la notificación en la barra de estado del dispositivo.
     */
    private fun mostrarNotificacion(idNotificacion: Int, titulo: String, contenido: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificacion = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(contenido)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        manager.notify(idNotificacion, notificacion)
    }
}