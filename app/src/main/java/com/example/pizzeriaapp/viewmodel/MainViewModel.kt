package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Gestiona el estado de la pantalla principal (resumen del sistema, clientes y pedidos).
 */
class MainViewModel(
    private val repository: IPizzeriaRepository
) : ViewModel() {

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _mensajeProgreso = MutableLiveData("")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    // Lista de repartidores disponibles expuesta de forma reactiva
    private val _repartidores = MutableLiveData<List<String>>(emptyList())
    val repartidores: LiveData<List<String>> = _repartidores

    init {
        cargarDatosIniciales()
    }

    private fun cargarDatosIniciales() {
        viewModelScope.launch {
            _isLoading.value = true
            _mensajeProgreso.value = "Cargando datos iniciales..."
            try {
                delay(800)
                sincronizarDatos()
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isLoading.value = false
                _mensajeProgreso.value = ""
            }
        }
    }

    fun sincronizarDatos() {
        _clientes.value = repository.obtenerClientes()
        _pedidos.value = repository.obtenerPedidos()
        _repartidores.value = repository.obtenerRepartidores()
    }

    /**
     * Actualiza el estado de un pedido y refresca la interfaz.
     */
    fun actualizarEstadoPedido(idPedido: String, nuevoEstado: String) {
        if (repository.actualizarEstadoPedido(idPedido, nuevoEstado)) {
            sincronizarDatos()
        }
    }

    /**
     * Asigna un repartidor a un pedido y refresca la interfaz.
     */
    fun asignarRepartidor(idPedido: String, nombreRepartidor: String) {
        if (repository.asignarRepartidor(idPedido, nombreRepartidor)) {
            sincronizarDatos()
        }
    }

    /**
     * Crea un nuevo cliente en el repositorio y actualiza el listado.
     */
    fun agregarCliente(cliente: Cliente): Boolean {
        val exito = repository.agregarCliente(cliente)
        if (exito) sincronizarDatos()
        return exito
    }

    /**
     * Actualiza los datos de un cliente existente y sincroniza el estado.
     */
    fun actualizarCliente(rutOriginal: String, clienteActualizado: Cliente): Boolean {
        val exito = repository.actualizarCliente(rutOriginal, clienteActualizado)
        if (exito) sincronizarDatos()
        return exito
    }

    /**
     * Elimina un cliente por RUT y refresca la vista.
     */
    fun eliminarCliente(rut: String) {
        if (repository.eliminarCliente(rut)) {
            sincronizarDatos()
        }
    }

    fun generarResumenActualizado() {
        if (_isLoading.value == true) return

        viewModelScope.launch {
            _isLoading.value = true
            _mensajeProgreso.value = "Generando resumen del sistema..."
            try {
                delay(800)
                sincronizarDatos()
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isLoading.value = false
                _mensajeProgreso.value = ""
            }
        }
    }

    /**
     * Cancela un pedido en el repositorio y actualiza el listado reactivo.
     */
    fun cancelarPedido(idPedido: String) {
        if (repository.cancelarPedido(idPedido)) {
            sincronizarDatos()
        }
    }
}