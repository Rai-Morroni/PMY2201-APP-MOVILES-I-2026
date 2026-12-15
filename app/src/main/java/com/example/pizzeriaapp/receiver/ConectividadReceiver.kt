package com.example.pizzeriaapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast

/**
 * Broadcast Receiver que monitorea la conectividad del dispositivo y notifica
 * cuando existe conexión Wi-Fi disponible para sincronizar pedidos.
 */
class ConectividadReceiver(
    private val onEstadoRedCambiado: ((Boolean, String) -> Unit)? = null
) : BroadcastReceiver() {

    // Constructor vacío requerido por Android si se instancia desde el Manifest
    constructor() : this(null)

    override fun onReceive(context: Context, intent: Intent) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val redActiva = connectivityManager.activeNetwork
        val capacidades = connectivityManager.getNetworkCapabilities(redActiva)

        val conectadoWifi = capacidades?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val conectadoDatos = capacidades?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val mensaje = when {
            conectadoWifi -> "Wi-Fi conectado: listo para sincronizar pedidos."
            conectadoDatos -> "Conectado por datos móviles."
            else -> "Sin conexión a Internet."
        }

        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
        onEstadoRedCambiado?.invoke(conectadoWifi || conectadoDatos, mensaje)
    }
}