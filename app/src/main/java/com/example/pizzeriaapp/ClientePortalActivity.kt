package com.example.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeria.data.repository.RepositoryProvider
import com.example.pizzeriaapp.ui.screens.ClientePortalScreen
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModelFactory

/**
 * Actividad exclusiva para clientes autenticados. Muestra sus pedidos y promociones.
 */
class ClientePortalActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val nombreCliente = intent.getStringExtra("extra_nombre_cliente") ?: "Cliente"
        val factory = PizzeriaViewModelFactory(RepositoryProvider.pizzeriaRepository)

        setContent {
            MaterialTheme {
                val mainViewModel: MainViewModel = viewModel(factory = factory)
                val pedidos by mainViewModel.pedidos.observeAsState(emptyList())

                ClientePortalScreen(
                    nombreCliente = nombreCliente,
                    pedidos = pedidos,
                    onCerrarSesion = { finish() }
                )
            }
        }
    }
}