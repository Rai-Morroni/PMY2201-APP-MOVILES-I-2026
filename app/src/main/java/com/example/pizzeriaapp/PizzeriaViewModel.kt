package com.example.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.utils.Validaciones
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Gestiona el estado reactivo de clientes y pedidos, aislando la lógica de negocio de la UI.
 */
class PizzeriaViewModel : ViewModel() {

    // Estados internos mutables y propiedades inmutables expuestas a la vista
    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _mensajeEstado = MutableLiveData<String>("")
    val mensajeEstado: LiveData<String> = _mensajeEstado

    private var contadorId = 1001

    // Producto base del catálogo para la generación de pedidos
    private val pizzaPepperoni = Pizza(
        nombrePizza = "Pepperoni",
        precioUnitario = 8990,
        recetaPizza = mapOf("Masa" to 1, "Queso Mozzarella" to 1, "Salsa Tomates" to 1, "Pepperoni" to 1)
    )

    init {
        cargarDatosIniciales()
    }

    // Precarga un registro inicial de forma asíncrona al instanciar el ViewModel
    private fun cargarDatosIniciales() {
        viewModelScope.launch {
            val clienteInicial = Cliente(
                nombre = "Rainiero Morroni",
                telefono = Validaciones.formatearTelefono("912345678"),
                email = "rainiero@duocuc.cl",
                rut = Validaciones.normalizarRut("18115634-1"),
                direccion = "Edificio Duoc UC 2026"
            )
            val pedidoInicial = Pedido(
                idPedido = (contadorId++).toString(),
                cliente = clienteInicial,
                tipoPizza = pizzaPepperoni,
                cantidadPizzas = 2
            )
            _clientes.value = listOf(clienteInicial)
            _pedidos.value = listOf(pedidoInicial)
        }
    }

    /**
     * Valida las entradas del formulario y registra un nuevo pedido.
     * Si el RUT ya existe en memoria, reutiliza el cliente para evitar duplicidades.
     */
    fun registrarNuevoPedido(
        nombre: String,
        rut: String,
        email: String,
        telefono: String,
        cantidadTexto: String
    ) {
        val cantidad = cantidadTexto.toIntOrNull() ?: 0

        // Validación de reglas de negocio delegada al módulo :utils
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
        if (!Validaciones.esCantidadValida(cantidad)) {
            _mensajeEstado.value = "Error: La cantidad debe estar entre 1 y 100."
            return
        }

        // Procesamiento asíncrono en el scope del ViewModel para no bloquear el hilo principal
        viewModelScope.launch {
            _mensajeEstado.value = "Procesando pedido..."
            delay(300)

            // Normalización y búsqueda de cliente existente por RUT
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

            // Reutiliza la instancia existente o agrega el nuevo cliente a la colección
            val clientePedido = clienteExistente ?: nuevoCliente
            if (clienteExistente == null) {
                _clientes.value = _clientes.value.orEmpty() + clientePedido
            }

            val nuevoPedido = Pedido(
                idPedido = (contadorId++).toString(),
                cliente = clientePedido,
                tipoPizza = pizzaPepperoni,
                cantidadPizzas = cantidad
            )

            _pedidos.value = _pedidos.value.orEmpty() + nuevoPedido
            _mensajeEstado.value = if (clienteExistente != null) {
                "Pedido #${nuevoPedido.idPedido} asociado a cliente existente (${clientePedido.nombre})."
            } else {
                "Pedido #${nuevoPedido.idPedido} y nuevo cliente registrados con éxito."
            }
        }
    }
}