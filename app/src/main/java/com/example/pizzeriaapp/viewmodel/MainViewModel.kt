package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository
import cl.duoc.pizzeria.data.repository.RepositoryProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Gestiona el estado de la pantalla principal (resumen del sistema, clientes y pedidos).
 */
class MainViewModel(
    private val repository: IPizzeriaRepository = RepositoryProvider.pizzeriaRepository
) : ViewModel() {

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _mensajeProgreso = MutableLiveData("")
    val mensajeProgreso: LiveData<String> = _mensajeProgreso

    init {
        cargarDatosIniciales()
    }

    /**
     * Carga los datos iniciales desde el repositorio mostrando el indicador de progreso.
     */
    private fun cargarDatosIniciales() {
        viewModelScope.launch {
            _isLoading.value = true
            _mensajeProgreso.value = "Cargando datos iniciales..."
            try {
                delay(1000)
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
     * Actualiza inmediatamente las listas desde el repositorio (usado tras registrar nuevos pedidos).
     */
    fun sincronizarDatos() {
        _clientes.value = repository.obtenerClientes()
        _pedidos.value = repository.obtenerPedidos()
    }

    /**
     * Refresca el resumen manualmente con notificación de progreso y control de concurrencia.
     */
    fun generarResumenActualizado() {
        if (_isLoading.value == true) return

        viewModelScope.launch {
            _isLoading.value = true
            _mensajeProgreso.value = "Generando resumen del sistema..."
            try {
                delay(1000)
                sincronizarDatos()
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isLoading.value = false
                _mensajeProgreso.value = ""
            }
        }
    }
}