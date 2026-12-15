package com.example.pizzeriaapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository
import cl.duoc.pizzeria.data.repository.PizzeriaRepository
import cl.duoc.pizzeria.utils.Validaciones
import com.example.pizzeriaapp.viewmodel.EstadoRegistro
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.RegistroViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas unitarias para validaciones, registro de pedidos, sincronización
 * entre ViewModels y manejo de excepciones mediante inyección de dependencias.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PizzeriaUnitTest {

    // Permite ejecutar actualizaciones de LiveData de forma síncrona en pruebas
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun validaciones_datosValidosEInvalidos_retornanResultadoEsperado() {
        assertTrue(Validaciones.esRutValido("18115634-K"))
        assertFalse(Validaciones.esRutValido("18115634-88"))

        assertTrue(Validaciones.esEmailValido("cliente@duocuc.cl"))
        assertFalse(Validaciones.esEmailValido("correo@gmail.comasdasdas"))

        assertTrue(Validaciones.esTelefonoValido("940401740"))
        assertFalse(Validaciones.esTelefonoValido("940401740asd"))

        assertTrue(Validaciones.esCantidadValida(5))
        assertFalse(Validaciones.esCantidadValida(101))
    }

    @Test
    fun registrarPedidoInvalido_emiteEstadoRegistroError() {
        val repository = PizzeriaRepository()
        val registroViewModel = RegistroViewModel(repository)

        registroViewModel.registrarNuevoPedido(
            nombre = "Ana López",
            rut = "RUT-MALO",
            email = "ana@duocuc.cl",
            telefono = "912345678",
            pizzaSeleccionada = repository.obtenerProductos().first(),
            cantidadTexto = "2"
        )

        assertTrue(registroViewModel.estado.value is EstadoRegistro.Error)
    }

    @Test
    fun registrarPedidoValido_sincronizaMainViewModelYEmiteExito() = runTest {
        val repository = PizzeriaRepository()
        val mainViewModel = MainViewModel(repository)
        val registroViewModel = RegistroViewModel(repository)

        // Espera la carga inicial de MainViewModel
        advanceUntilIdle()
        val pedidosIniciales = mainViewModel.pedidos.value?.size ?: 0

        registroViewModel.registrarNuevoPedido(
            nombre = "Carlos Pérez",
            rut = "19222333-4",
            email = "carlos@gmail.com",
            telefono = "987654321",
            pizzaSeleccionada = repository.obtenerProductos().last(),
            cantidadTexto = "3",
            onRegistroExitoso = { mainViewModel.sincronizarDatos() }
        )

        // Avanza las corrutinas hasta completar el registro
        advanceUntilIdle()

        assertTrue(registroViewModel.estado.value is EstadoRegistro.Exito)
        assertEquals(pedidosIniciales + 1, mainViewModel.pedidos.value?.size)
        assertEquals(false, registroViewModel.isLoading.value)
    }

    @Test
    fun registrarPedido_cuandoRepositorioFalla_capturaExcepcionYDesactivaLoading() = runTest {
        // Repositorio simulado (Fake) que fuerza una excepción para validar el bloque catch/finally
        val repoConError = object : IPizzeriaRepository {
            override fun obtenerClientes(): List<Cliente> = emptyList()
            override fun obtenerPedidos(): List<Pedido> = emptyList()
            override fun obtenerProductos(): List<Pizza> = listOf(
                Pizza("Margarita", 7490, mapOf("Masa" to 1))
            )
            override fun registrarPedido(
                nombre: String,
                rutNormalizado: String,
                email: String,
                telefonoFormateado: String,
                pizza: Pizza,
                cantidad: Int
            ): Pair<Pedido, Boolean> {
                throw RuntimeException("Error simulado de persistencia")
            }
            override fun cancelarPedido(idPedido: String): Boolean = false
        }

        val registroViewModel = RegistroViewModel(repoConError)

        registroViewModel.registrarNuevoPedido(
            nombre = "María Silva",
            rut = "15111222-3",
            email = "maria@gmail.com",
            telefono = "912345678",
            pizzaSeleccionada = repoConError.obtenerProductos().first(),
            cantidadTexto = "1"
        )

        advanceUntilIdle()

        val estadoActual = registroViewModel.estado.value
        assertTrue(estadoActual is EstadoRegistro.Error)
        assertEquals("Error al procesar el pedido.", (estadoActual as EstadoRegistro.Error).mensaje)
        assertEquals(false, registroViewModel.isLoading.value)
    }
}