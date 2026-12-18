package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeria.data.repository.IAuthRepository
import cl.duoc.pizzeria.utils.Validaciones
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de coordinar el inicio de sesión y el restablecimiento de contraseñas.
 *
 * @property authRepository Abstracción para validar credenciales y actualizar claves.
 */
class AuthViewModel(
    private val authRepository: IAuthRepository
) : ViewModel() {

    private val _estado = MutableLiveData<EstadoAuth>(EstadoAuth.Inicial)
    val estado: LiveData<EstadoAuth> = _estado

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    /**
     * Valida los campos e intenta autenticar al usuario de forma asíncrona.
     */
    fun iniciarSesion(email: String, password: String) {
        if (_isLoading.value == true) return

        if (!Validaciones.esEmailValido(email)) {
            _estado.value = EstadoAuth.Error("Ingresa un correo electrónico válido.")
            return
        }
        if (password.length < 6) {
            _estado.value = EstadoAuth.Error("La contraseña debe tener al menos 6 caracteres.")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                delay(500) // Simulación de verificación segura
                val cuenta = authRepository.autenticar(email, password)
                if (cuenta != null) {
                    _estado.value = EstadoAuth.Autenticado(cuenta)
                } else {
                    _estado.value = EstadoAuth.Error("Credenciales incorrectas. Verifica tu correo y contraseña.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.value = EstadoAuth.Error("Error inesperado al iniciar sesión.")
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Ejecuta el flujo de recuperación de contraseña validando correo y longitud mínima.
     */
    fun recuperarContrasena(email: String, nuevaPassword: String) {
        if (!Validaciones.esEmailValido(email)) {
            _estado.value = EstadoAuth.Error("Ingresa un correo válido para recuperar tu cuenta.")
            return
        }
        if (nuevaPassword.length < 6) {
            _estado.value = EstadoAuth.Error("La nueva contraseña debe tener al menos 6 caracteres.")
            return
        }

        val actualizado = authRepository.recuperarContrasena(email, nuevaPassword)
        if (actualizado) {
            _estado.value = EstadoAuth.RecuperacionExitosa(
                "Contraseña actualizada para $email. Ya puedes iniciar sesión."
            )
        } else {
            _estado.value = EstadoAuth.Error("No existe una cuenta registrada con ese correo.")
        }
    }

    /**
     * Restablece el estado a Inicial tras consumir eventos de navegación o mensajes.
     */
    fun reiniciarEstado() {
        _estado.value = EstadoAuth.Inicial
    }
}