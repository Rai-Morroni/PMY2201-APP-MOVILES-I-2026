package com.example.pizzeriaapp.viewmodel

import cl.duoc.pizzeria.data.repository.CuentaUsuario

/**
 * Estados tipados para el flujo de autenticación y recuperación de contraseña.
 * Garantiza un manejo seguro de resultados en la interfaz (KISS y seguridad de tipos).
 */
sealed class EstadoAuth {
    data object Inicial : EstadoAuth()
    data class Autenticado(val cuenta: CuentaUsuario) : EstadoAuth()
    data class RecuperacionExitosa(val mensaje: String) : EstadoAuth()
    data class Error(val mensaje: String) : EstadoAuth()
}