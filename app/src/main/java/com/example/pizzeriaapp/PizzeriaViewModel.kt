package com.example.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.utils.Validaciones
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Gestiona el estado reactivo de clientes, productos, pedidos y notificaciones de progreso.
 */
class PizzeriaViewModel : ViewModel() {

    // Colecciones reactivas expuestas a la UI como LiveData inmutable
    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _productos = MutableLiveData<List<Pizza>>(emptyList())
    val productos: LiveData<List<Pizza>> = _productos

    // Estados para notificaciones de progreso y retroalimentación del formulario
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _mensajeProgreso = MutableLiveData("")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    private val _mensajeEstado = MutableLiveData("")
    val mensajeEstado: LiveData<String> = _mensajeEstado

    private var contadorId = 1001

    // Catálogo base de productos
    private val catalogoInicial = listOf(
        Pizza(
            nombrePizza = "Pepperoni",
            precioUnitario = 8990,
            recetaPizza = mapOf("Masa" to 1, "Queso Mozzarella" to 1, "Salsa Tomates" to 1, "Pepperoni" to 1)
        ),
        Pizza(
            nombrePizza = "Margarita",
            precioUnitario = 7490,
            recetaPizza = mapOf("Masa" to 1, "Queso Mozzarella" to 1, "Salsa Tomates" to 1, "Albahaca" to 1)
        ),
        Pizza(
            nombrePizza = "Cuatro Quesos",
            precioUnitario = 9490,
            recetaPizza = mapOf("Masa" to 1, "Queso Mozzarella" to 1, "Parmesano" to 1, "Gorgonzola" to 1)
        )
    )

    init {
        cargarDatosIniciales()
    }

    /**
     * Simula la carga inicial desde el módulo: data activando el indicador de progreso.
     */
    private fun cargarDatosIniciales() {
        viewModelScope.launch {
            _isLoading.value = true
            _mensajeProgreso.value = "Cargando datos iniciales..."

            try {
                delay(1200)

                val clienteInicial = Cliente(
                    nombre = "Rainiero Morroni",
                    telefono = Validaciones.formatearTelefono("912345678"),
                    email = "rainiero@duocuc.cl",
                    rut = Validaciones.normalizarRut("18225364-1"),
                    direccion = "Edificio Duoc UC 2026"
                )
                val pedidoInicial = Pedido(
                    idPedido = (contadorId++).toString(),
                    cliente = clienteInicial,
                    tipoPizza = catalogoInicial.first(),
                    cantidadPizzas = 2
                )

                _productos.value = catalogoInicial
                _clientes.value = listOf(clienteInicial)
                _pedidos.value = listOf(pedidoInicial)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al cargar los datos iniciales."
            } finally {
                _isLoading.value = false
                _mensajeProgreso.value = ""
            }
        }
    }

    /**
     * Permite recalcular o refrescar el resumen mostrando la notificación de progreso contextual.
     */
    fun generarResumenActualizado() {
        // Previene ejecuciones simultáneas si ya existe una tarea en curso
        if (_isLoading.value == true) return

        viewModelScope.launch {
            _isLoading.value = true
            _mensajeProgreso.value = "Generando resumen del sistema..."
            try {
                delay(1000)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al actualizar el resumen."
            } finally {
                _isLoading.value = false
                _mensajeProgreso.value = ""
            }
        }
    }

    /**
     * Valida los datos del formulario mediante :utils y registra un pedido evitando clientes duplicados.
     * Incluye control de concurrencia y manejo de excepciones para garantizar el cierre del estado de carga.
     */
    fun registrarNuevoPedido(
        nombre: String,
        rut: String,
        email: String,
        telefono: String,
        pizzaSeleccionada: Pizza?,
        cantidadTexto: String
    ) {
        // Evita operaciones duplicadas si ya hay un registro en proceso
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

        // Procesamiento asíncrono con notificación de progreso activa y manejo de excepciones
        viewModelScope.launch {
            _isLoading.value = true
            _mensajeProgreso.value = "Procesando pedido..."

            try {
                delay(1000)

                val rutNormalizado = Validaciones.normalizarRut(rut)
                val clienteExistente = _clientes.value
                    .orEmpty()
                    .find { it.rut == rutNormalizado }

                val nuevoCliente = Cliente(
                    nombre = nombre.trim(),
                    telefono = Validaciones.formatearTelefono(telefono),
                    email = email.trim(),
                    rut = rutNormalizado,
                    direccion = "Retiro en local"
                )

                val clientePedido = clienteExistente ?: nuevoCliente
                if (clienteExistente == null) {
                    _clientes.value = _clientes.value.orEmpty() + clientePedido
                }

                val nuevoPedido = Pedido(
                    idPedido = (contadorId++).toString(),
                    cliente = clientePedido,
                    tipoPizza = pizzaSeleccionada,
                    cantidadPizzas = cantidad
                )

                _pedidos.value = _pedidos.value.orEmpty() + nuevoPedido
                _mensajeEstado.value = if (clienteExistente != null) {
                    "Pedido #${nuevoPedido.idPedido} asociado a cliente existente (${clientePedido.nombre})."
                } else {
                    "Pedido #${nuevoPedido.idPedido} y nuevo cliente registrados con éxito."
                }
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