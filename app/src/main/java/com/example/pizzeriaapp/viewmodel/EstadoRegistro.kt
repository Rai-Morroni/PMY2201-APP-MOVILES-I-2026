package com.example.pizzeriaapp.viewmodel

/**
 * Representa los estados tipados del proceso de registro de pedidos,
 * evitando validaciones frágiles basadas en prefijos de texto.
 */
sealed class EstadoRegistro {
    data object Inicial : EstadoRegistro()
    data class Exito(val mensaje: String) : EstadoRegistro()
    data class Error(val mensaje: String) : EstadoRegistro()
}