package com.example.pizzeriaapp.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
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
 * Foreground Service encargado de ejecutar el seguimiento del reparto en segundo plano
 * y emitir notificaciones independientes por cada pedido sin sobrescribirlas.
 */
class NotificacionPedidoService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val CHANNEL_ID = "pizzeria_pedidos_channel"
        const val EXTRA_ID_PEDIDO = "extra_id_pedido"
        const val EXTRA_CLIENTE = "extra_cliente"
        private const val FOREGROUND_ID = 9001
        private const val TAG = "NotificacionPedidoSvc"
    }

    override fun onCreate() {
        super.onCreate()
        crearCanalNotificaciones()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val idPedido = intent?.getStringExtra(EXTRA_ID_PEDIDO) ?: "1001"
        val nombreCliente = intent?.getStringExtra(EXTRA_CLIENTE) ?: "Cliente"

        // ID único asociado al pedido para evitar superposición entre clientes
        val idNotificacion = idPedido.hashCode().let { if (it == 0) 1 else it }

        // Inicia el servicio en primer plano inmediatamente (obligatorio en Android 8+)
        val notificacionServicio = construirNotificacion(
            titulo = "Kotlin Pizza - Despacho activo",
            contenido = "Gestionando entrega del Pedido #$idPedido..."
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                FOREGROUND_ID,
                notificacionServicio,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(FOREGROUND_ID, notificacionServicio)
        }

        serviceScope.launch {
            Log.d(TAG, "Seguimiento iniciado para Pedido #$idPedido (Notif ID: $idNotificacion)")
            mostrarNotificacion(
                idNotificacion = idNotificacion,
                titulo = "Kotlin Pizza - Pedido #$idPedido en camino",
                contenido = "Hola $nombreCliente, tu pedido salió del local con nuestro repartidor."
            )

            delay(4000)

            mostrarNotificacion(
                idNotificacion = idNotificacion,
                titulo = "Kotlin Pizza - Pedido #$idPedido entregado",
                contenido = "$nombreCliente, tu pedido ha llegado a destino. ¡Buen provecho!"
            )
            Log.d(TAG, "Seguimiento finalizado para Pedido #$idPedido")

            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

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

    private fun construirNotificacion(titulo: String, contenido: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(contenido)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
    }

    private fun mostrarNotificacion(idNotificacion: Int, titulo: String, contenido: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(idNotificacion, construirNotificacion(titulo, contenido))
    }
}