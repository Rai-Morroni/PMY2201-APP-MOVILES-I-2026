package com.example.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.repository.RepositoryProvider
import com.example.pizzeriaapp.ui.components.IndicadorProgreso
import com.example.pizzeriaapp.ui.screens.VistaRegistroPedidos
import com.example.pizzeriaapp.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.viewmodel.EstadoRegistro
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModelFactory
import com.example.pizzeriaapp.viewmodel.RegistroViewModel

/**
 * Actividad dedicada al registro, listado, filtrado, cambio de estado,
 * cancelación y compartición de pedidos.
 */
class PedidosActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = PizzeriaViewModelFactory(RepositoryProvider.pizzeriaRepository)

        setContent {
            MaterialTheme {
                val mainViewModel: MainViewModel = viewModel(factory = factory)
                val registroViewModel: RegistroViewModel = viewModel(factory = factory)
                val consultaViewModel: ConsultaViewModel = viewModel(factory = factory)

                val pedidos by mainViewModel.pedidos.observeAsState(emptyList())
                val productos by consultaViewModel.productos.observeAsState(emptyList())
                val estadoRegistro by registroViewModel.estado.observeAsState(EstadoRegistro.Inicial)
                val isLoading by registroViewModel.isLoading.observeAsState(false)
                val mensajeProgreso by registroViewModel.mensajeProgreso.observeAsState("")

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Gestión de Pedidos") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver"
                                    )
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isLoading) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                IndicadorProgreso(mensaje = mensajeProgreso)
                            }
                        } else {
                            VistaRegistroPedidos(
                                productos = productos,
                                estadoRegistro = estadoRegistro,
                                pedidos = pedidos,
                                onRegistrar = { nombre, rut, email, telefono, pizza, cantidad, tamano, preferencias ->
                                    registroViewModel.registrarNuevoPedido(
                                        nombre = nombre,
                                        rut = rut,
                                        email = email,
                                        telefono = telefono,
                                        pizzaSeleccionada = pizza,
                                        cantidadTexto = cantidad,
                                        tamano = tamano,
                                        preferenciasEntrega = preferencias,
                                        onRegistroExitoso = { mainViewModel.sincronizarDatos() }
                                    )
                                },
                                onCompartir = { pedido -> compartirPedido(pedido) },
                                onCancelar = { idPedido -> mainViewModel.cancelarPedido(idPedido) },
                                onCambiarEstado = { idPedido, nuevoEstado ->
                                    mainViewModel.actualizarEstadoPedido(idPedido, nuevoEstado)
                                }
                            )
                        }
                    }
                }
            }
        }
    } // <- Cierre de onCreate antes de declarar métodos de la clase

    /**
     * Lanza un Intent implícito (ACTION_SEND) para compartir el detalle del pedido con apps externas.
     */
    private fun compartirPedido(pedido: Pedido) {
        val resumen = "Kotlin Pizza - Pedido #${pedido.idPedido}\n" +
                "Cliente: ${pedido.cliente.nombre}\n" +
                "Detalle: ${pedido.cantidadPizzas}x ${pedido.tipoPizza.nombrePizza} (${pedido.tamano})\n" +
                "Preferencias: ${pedido.preferenciasEntrega}\n" +
                "Repartidor: ${pedido.repartidorAsignado}\n" +
                "Total: $${pedido.calcularTotal()} | Estado: ${pedido.estadoEntrega}"

        val intentCompartir = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Detalle Pedido #${pedido.idPedido} - Kotlin Pizza")
            putExtra(Intent.EXTRA_TEXT, resumen)
        }
        startActivity(Intent.createChooser(intentCompartir, "Compartir pedido mediante"))
    }
}