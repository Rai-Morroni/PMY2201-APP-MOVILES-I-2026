package com.example.pizzeriaapp.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import cl.duoc.pizzeria.data.Pedido

/**
 * Helper centralizado (SRP) para emitir notificaciones automáticas de promociones
 * y recordatorios sobre pedidos activos, verificando permisos en tiempo de ejecución.
 */
object NotificacionesHelper {

    const val CHANNEL_PROMOCIONES_ID = "pizzeria_promociones_channel"
    private const val ID_NOTIF_PROMOCION = 8001
    private const val TAG = "NotificacionesHelper"

    /**
     * Registra los canales de notificación requeridos en Android 8.0+ (API 26+).
     * Se asegura de que existan tanto el canal de promociones como el de pedidos.
     */
    fun crearCanales(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val canalPromos = NotificationChannel(
                CHANNEL_PROMOCIONES_ID,
                "Promociones y Recordatorios",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alertas de descuentos especiales y avisos para clientes."
            }

            val canalPedidos = NotificationChannel(
                NotificacionPedidoService.CHANNEL_ID,
                "Seguimiento de Pedidos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones automáticas sobre el estado del reparto."
            }

            manager.createNotificationChannel(canalPromos)
            manager.createNotificationChannel(canalPedidos)
        }
    }

    /**
     * Comprueba si la aplicación posee permiso para mostrar notificaciones en Android 13+.
     */
    fun tienePermisoNotificaciones(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Envía una notificación automática con la promoción vigente para el cliente autenticado.
     */
    fun notificarPromocion(context: Context, nombreCliente: String) {
        if (!tienePermisoNotificaciones(context)) return
        crearCanales(context)

        val mensaje = "Hola $nombreCliente, usa el código KOTLIN20 y obtén 20% de descuento en tu segunda Pizza Pepperoni Familiar. Menciona el código al realizar tu pedido en local o por teléfono."
        val notificacion = NotificationCompat.Builder(context, CHANNEL_PROMOCIONES_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Kotlin Pizza - Promoción Especial")
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        enviarDeFormaSegura(context, ID_NOTIF_PROMOCION, notificacion)
    }

    /**
     * Evalúa los pedidos del cliente y dispara alertas automáticas cuando existe un pedido
     * en preparación o próximo a ser entregado (en camino).
     */
    fun notificarRecordatoriosPedidos(context: Context, pedidosCliente: List<Pedido>) {
        if (!tienePermisoNotificaciones(context)) return
        crearCanales(context)

        pedidosCliente.forEach { pedido ->
            val (titulo, mensaje) = when (pedido.estadoEntrega) {
                "EN_CAMINO" -> {
                    "¡Pedido #${pedido.idPedido} próximo a llegar!" to
                            "Tu pedido (${pedido.cantidadPizzas}x ${pedido.tipoPizza.nombrePizza}) está en camino con ${pedido.repartidorAsignado}."
                }
                "EN_PREPARACION" -> {
                    "Pedido #${pedido.idPedido} en preparación" to
                            "Estamos horneando tus pizzas (${pedido.tamano}). Te avisaremos cuando salga a reparto."
                }
                else -> return@forEach // No genera alerta para pedidos ya entregados
            }

            // ID único independiente del servicio de despacho para evitar sobrescrituras
            val idNotificacion = "recordatorio_${pedido.idPedido}".hashCode().let {
                if (it == 0) 8002 else it
            }

            val notificacion = NotificationCompat.Builder(context, NotificacionPedidoService.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            enviarDeFormaSegura(context, idNotificacion, notificacion)
        }
    }

    /**
     * Encapsula la publicación de la notificación capturando SecurityException si el usuario
     * revoca el permiso desde los ajustes del sistema.
     */
    private fun enviarDeFormaSegura(
        context: Context,
        idNotificacion: Int,
        notificacion: android.app.Notification
    ) {
        try {
            NotificationManagerCompat.from(context).notify(idNotificacion, notificacion)
        } catch (e: SecurityException) {
            Log.w(TAG, "Permiso de notificaciones denegado al emitir ID $idNotificacion: ${e.message}")
        }
    }
}