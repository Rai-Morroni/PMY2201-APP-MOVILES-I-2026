package com.example.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeria.data.repository.RepositoryProvider
import cl.duoc.pizzeria.data.repository.RolUsuario
import com.example.pizzeriaapp.ui.screens.LoginScreen
import com.example.pizzeriaapp.viewmodel.AuthViewModel
import com.example.pizzeriaapp.viewmodel.EstadoAuth
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModelFactory

/**
 * Actividad de entrada (LAUNCHER) que coordina la autenticación de usuarios
 * y redirige según el rol (Personal -> MainActivity, Cliente -> ClientePortalActivity).
 */
class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = PizzeriaViewModelFactory(
            repository = RepositoryProvider.pizzeriaRepository,
            authRepository = RepositoryProvider.authRepository
        )

        setContent {
            MaterialTheme {
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                val estadoAuth by authViewModel.estado.observeAsState(EstadoAuth.Inicial)
                val isLoading by authViewModel.isLoading.observeAsState(false)

                // Navegación reactiva cuando la autenticación es exitosa
                LaunchedEffect(estadoAuth) {
                    if (estadoAuth is EstadoAuth.Autenticado) {
                        val cuenta = (estadoAuth as EstadoAuth.Autenticado).cuenta
                        val destino = when (cuenta.rol) {
                            RolUsuario.PERSONAL -> Intent(this@LoginActivity, MainActivity::class.java)
                            RolUsuario.CLIENTE -> Intent(this@LoginActivity, ClientePortalActivity::class.java).apply {
                                putExtra("extra_nombre_cliente", cuenta.nombre)
                            }
                        }
                        startActivity(destino)
                        authViewModel.reiniciarEstado()
                    }
                }

                LoginScreen(
                    estadoAuth = estadoAuth,
                    isLoading = isLoading,
                    onIniciarSesion = { email, pass -> authViewModel.iniciarSesion(email, pass) },
                    onRecuperarContrasena = { email, nuevaPass ->
                        authViewModel.recuperarContrasena(email, nuevaPass)
                    }
                )
            }
        }
    }
}