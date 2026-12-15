package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository

/**
 * Gestiona exclusivamente los datos del catálogo de productos (SRP).
 */
class ConsultaViewModel(
    private val repository: IPizzeriaRepository
) : ViewModel() {

    private val _productos = MutableLiveData<List<Pizza>>(emptyList())
    val productos: LiveData<List<Pizza>> = _productos

    init {
        cargarProductos()
    }

    fun cargarProductos() {
        _productos.value = repository.obtenerProductos()
    }
}