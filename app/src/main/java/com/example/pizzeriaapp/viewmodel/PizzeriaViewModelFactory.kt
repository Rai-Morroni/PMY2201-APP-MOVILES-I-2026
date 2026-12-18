package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.pizzeria.data.repository.IAuthRepository
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository
import cl.duoc.pizzeria.data.repository.RepositoryProvider

/**
 * Fábrica centralizada que inyecta las dependencias de repositorio en los ViewModels (DIP).
 */
class PizzeriaViewModelFactory(
    private val repository: IPizzeriaRepository,
    private val authRepository: IAuthRepository = RepositoryProvider.authRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository) as T
            modelClass.isAssignableFrom(RegistroViewModel::class.java) -> RegistroViewModel(repository) as T
            modelClass.isAssignableFrom(ConsultaViewModel::class.java) -> ConsultaViewModel(repository) as T
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(authRepository) as T
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}