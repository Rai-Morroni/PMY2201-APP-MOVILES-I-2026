package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository

/**
 * Fábrica encargada de instanciar los ViewModels inyectando la abstracción IPizzeriaRepository.
 */
class PizzeriaViewModelFactory(
    private val repository: IPizzeriaRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(repository) as T
            }
            modelClass.isAssignableFrom(RegistroViewModel::class.java) -> {
                RegistroViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ConsultaViewModel::class.java) -> {
                ConsultaViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}