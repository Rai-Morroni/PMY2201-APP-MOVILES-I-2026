package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository
import cl.duoc.pizzeria.utils.Validaciones
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Gestiona la validación y registro de clientes y pedidos mediante estados tipados.
 */
class RegistroViewModel(
    private val repository: IPizzeriaRepository
) : ViewModel() {

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _mensajeProgreso = MutableLiveData("")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    private val _estado = MutableLiveData<EstadoRegistro>(EstadoRegistro.Inicial)
    val estado: LiveData<EstadoRegistro> = _estado

    fun registrarNuevoPedido(
        nombre: String,
        rut: String,
        email: String,
        telefono: String,
        pizzaSeleccionada: Pizza?,
        cantidadTexto: String,
        tamano: String = "Familiar",
        preferenciasEntrega: String = "Entrega estándar",
        onRegistroExitoso: () -> Unit = {}
    ) {
        if (_isLoading.value == true) return

        val cantidad = cantidadTexto.toIntOrNull() ?: 0

        if (nombre.isBlank()) {
            _estado.value = EstadoRegistro.Error("Ingresa el nombre del cliente.")
            return
        }
        if (!Validaciones.esRutValido(rut)) {
            _estado.value = EstadoRegistro.Error("RUT inválido (ej: 12345678-9).")
            return
        }
        if (!Validaciones.esEmailValido(email)) {
            _estado.value = EstadoRegistro.Error("Formato de correo inválido.")
            return
        }
        if (!Validaciones.esTelefonoValido(telefono)) {
            _estado.value = EstadoRegistro.Error("Teléfono debe tener entre 9 y 11 dígitos.")
            return
        }
        if (pizzaSeleccionada == null) {
            _estado.value = EstadoRegistro.Error("Selecciona un producto del catálogo.")
            return
        }
        if (!Validaciones.esCantidadValida(cantidad)) {
            _estado.value = EstadoRegistro.Error("La cantidad debe estar entre 1 y 100.")
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _mensajeProgreso.value = "Procesando pedido..."

            try {
                delay(800)

                val (nuevoPedido, clienteExistia) = repository.registrarPedido(
                    nombre = nombre.trim(),
                    rutNormalizado = Validaciones.normalizarRut(rut),
                    email = email.trim(),
                    telefonoFormateado = Validaciones.formatearTelefono(telefono),
                    pizza = pizzaSeleccionada,
                    cantidad = cantidad,
                    tamano = tamano,
                    preferenciasEntrega = preferenciasEntrega.ifBlank { "Entrega estándar" }
                )

                val mensaje = if (clienteExistia) {
                    "Pedido #${nuevoPedido.idPedido} asociado a cliente existente (${nuevoPedido.cliente.nombre})."
                } else {
                    "Pedido #${nuevoPedido.idPedido} y nuevo cliente registrados con éxito."
                }
                _estado.value = EstadoRegistro.Exito(mensaje)
                onRegistroExitoso()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.value = EstadoRegistro.Error("Error al procesar el pedido.")
            } finally {
                _isLoading.value = false
                _mensajeProgreso.value = ""
            }
        }
    }

    fun reiniciarEstado() {
        _estado.value = EstadoRegistro.Inicial
    }
}