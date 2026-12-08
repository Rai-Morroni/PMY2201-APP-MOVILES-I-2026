package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository
import cl.duoc.pizzeria.data.repository.RepositoryProvider
import cl.duoc.pizzeria.utils.Validaciones
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Gestiona la validación y registro de clientes y pedidos desde el formulario.
 */
class RegistroViewModel(
    private val repository: IPizzeriaRepository = RepositoryProvider.pizzeriaRepository
) : ViewModel() {

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _mensajeProgreso = MutableLiveData("")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    private val _mensajeEstado = MutableLiveData("")
    val mensajeEstado: LiveData<String> = _mensajeEstado

    /**
     * Valida las entradas con :utils y delega la persistencia al repositorio.
     * Ejecuta onRegistroExitoso al finalizar para sincronizar el resto de la aplicación.
     */
    fun registrarNuevoPedido(
        nombre: String,
        rut: String,
        email: String,
        telefono: String,
        pizzaSeleccionada: Pizza?,
        cantidadTexto: String,
        onRegistroExitoso: () -> Unit
    ) {
        if (_isLoading.value == true) return

        val cantidad = cantidadTexto.toIntOrNull() ?: 0

        if (nombre.isBlank()) {
            _mensajeEstado.value = "Error: Ingresa el nombre del cliente."
            return
        }
        if (!Validaciones.esRutValido(rut)) {
            _mensajeEstado.value = "Error: RUT inválido (ej: 12345678-9)."
            return
        }
        if (!Validaciones.esEmailValido(email)) {
            _mensajeEstado.value = "Error: Formato de correo inválido."
            return
        }
        if (!Validaciones.esTelefonoValido(telefono)) {
            _mensajeEstado.value = "Error: Teléfono debe tener entre 9 y 11 dígitos."
            return
        }
        if (pizzaSeleccionada == null) {
            _mensajeEstado.value = "Error: Selecciona un producto del catálogo."
            return
        }
        if (!Validaciones.esCantidadValida(cantidad)) {
            _mensajeEstado.value = "Error: La cantidad debe estar entre 1 y 100."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _mensajeProgreso.value = "Procesando pedido..."

            try {
                delay(1000)

                val (nuevoPedido, clienteExistia) = repository.registrarPedido(
                    nombre = nombre.trim(),
                    rutNormalizado = Validaciones.normalizarRut(rut),
                    email = email.trim(),
                    telefonoFormateado = Validaciones.formatearTelefono(telefono),
                    pizza = pizzaSeleccionada,
                    cantidad = cantidad
                )

                _mensajeEstado.value = if (clienteExistia) {
                    "Pedido #${nuevoPedido.idPedido} asociado a cliente existente (${nuevoPedido.cliente.nombre})."
                } else {
                    "Pedido #${nuevoPedido.idPedido} y nuevo cliente registrados con éxito."
                }

                onRegistroExitoso()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al procesar el pedido."
            } finally {
                _isLoading.value = false
                _mensajeProgreso.value = ""
            }
        }
    }
}