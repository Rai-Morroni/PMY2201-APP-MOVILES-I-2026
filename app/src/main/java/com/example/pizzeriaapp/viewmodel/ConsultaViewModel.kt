package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository
import cl.duoc.pizzeria.data.repository.RepositoryProvider

/**
 * Gestiona exclusivamente los datos del catálogo de productos.
 */
class ConsultaViewModel(
    private val repository: IPizzeriaRepository = RepositoryProvider.pizzeriaRepository
) : ViewModel() {

    private val _productos = MutableLiveData<List<Pizza>>(emptyList())
    val productos: LiveData<List<Pizza>> = _productos

    init {
        cargarProductos()
    }

    /**
     * Obtiene el listado de pizzas disponibles desde el repositorio.
     */
    fun cargarProductos() {
        _productos.value = repository.obtenerProductos()
    }
}