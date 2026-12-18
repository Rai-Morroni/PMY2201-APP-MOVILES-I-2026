package com.example.pizzeriaapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.data.repository.AuthRepository
import cl.duoc.pizzeria.data.repository.IPizzeriaRepository
import cl.duoc.pizzeria.data.repository.PizzeriaRepository
import cl.duoc.pizzeria.data.repository.RolUsuario
import cl.duoc.pizzeria.utils.Validaciones
import com.example.pizzeriaapp.viewmodel.AuthViewModel
import com.example.pizzeriaapp.viewmodel.EstadoAuth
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
 * Pruebas unitarias para validaciones (incluyendo teléfono +56), autenticación,
 * CRUD de clientes, seguimiento de pedidos, sincronización entre ViewModels
 * y manejo de excepciones mediante inyección de dependencias.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PizzeriaUnitTest {

    // Permite ejecutar actualizaciones de LiveData de forma síncrona en pruebas JVM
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

        // Valída formato local, formato con +56 e idempotencia al formatear
        assertTrue(Validaciones.esTelefonoValido("940401740"))
        assertTrue(Validaciones.esTelefonoValido("9 1234 5678"))
        assertTrue(Validaciones.esTelefonoValido("+56 9 1234 5678"))
        assertFalse(Validaciones.esTelefonoValido("940401740asd"))
        assertEquals("+56 9 1234 5678", Validaciones.formatearTelefono("9 1234 5678"))
        assertEquals("+56 9 1234 5678", Validaciones.formatearTelefono("+56 9 1234 5678"))
        assertEquals("9 1234 5678", Validaciones.obtenerNumeroSinPrefijo("+56 9 1234 5678"))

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
            telefono = "9 1234 5678",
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
            telefono = "9 8765 4321",
            pizzaSeleccionada = repository.obtenerProductos().last(),
            cantidadTexto = "3",
            tamano = "XL",
            preferenciasEntrega = "Dejar en conserjería",
            onRegistroExitoso = { mainViewModel.sincronizarDatos() }
        )

        advanceUntilIdle()

        assertTrue(registroViewModel.estado.value is EstadoRegistro.Exito)
        assertEquals(pedidosIniciales + 1, mainViewModel.pedidos.value?.size)
        assertEquals("XL", mainViewModel.pedidos.value?.last()?.tamano)
        assertEquals(false, registroViewModel.isLoading.value)
    }

    @Test
    fun registrarPedido_cuandoRepositorioFalla_capturaExcepcionYDesactivaLoading() = runTest {
        // Repositorio simulado (Fake) que fuerza una excepción para validar catch/finally
        val repoConError = object : IPizzeriaRepository {
            override fun obtenerClientes(): List<Cliente> = emptyList()
            override fun obtenerPedidos(): List<Pedido> = emptyList()
            override fun obtenerProductos(): List<Pizza> = listOf(
                Pizza("Margarita", 7490, mapOf("Masa" to 1))
            )
            override fun obtenerRepartidores(): List<String> = emptyList()
            override fun registrarPedido(
                nombre: String,
                rutNormalizado: String,
                email: String,
                telefonoFormateado: String,
                pizza: Pizza,
                cantidad: Int,
                tamano: String,
                preferenciasEntrega: String
            ): Pair<Pedido, Boolean> {
                throw RuntimeException("Error simulado de persistencia")
            }
            override fun actualizarEstadoPedido(idPedido: String, nuevoEstado: String): Boolean = false
            override fun asignarRepartidor(idPedido: String, nombreRepartidor: String): Boolean = false
            override fun cancelarPedido(idPedido: String): Boolean = false
            override fun agregarCliente(cliente: Cliente): Boolean = false
            override fun actualizarCliente(rutOriginal: String, clienteActualizado: Cliente): Boolean = false
            override fun eliminarCliente(rut: String): Boolean = false
        }

        val registroViewModel = RegistroViewModel(repoConError)

        registroViewModel.registrarNuevoPedido(
            nombre = "María Silva",
            rut = "15111222-3",
            email = "maria@gmail.com",
            telefono = "9 1234 5678",
            pizzaSeleccionada = repoConError.obtenerProductos().first(),
            cantidadTexto = "1"
        )

        advanceUntilIdle()

        val estadoActual = registroViewModel.estado.value
        assertTrue(estadoActual is EstadoRegistro.Error)
        assertEquals("Error al procesar el pedido.", (estadoActual as EstadoRegistro.Error).mensaje)
        assertEquals(false, registroViewModel.isLoading.value)
    }

    @Test
    fun authViewModel_loginExitosoFallidoYRecuperacion_emitenEstadosEsperados() = runTest {
        val authViewModel = AuthViewModel(AuthRepository())

        // 1. Intento fallido con contraseña errónea
        authViewModel.iniciarSesion("admin@pizzeria.cl", "WrongPass")
        advanceUntilIdle()
        assertTrue(authViewModel.estado.value is EstadoAuth.Error)

        // 2. Inicio de sesión válido como personal autorizado
        authViewModel.iniciarSesion("admin@pizzeria.cl", "Admin123")
        advanceUntilIdle()
        val estadoAdmin = authViewModel.estado.value
        assertTrue(estadoAdmin is EstadoAuth.Autenticado)
        assertEquals(RolUsuario.PERSONAL, (estadoAdmin as EstadoAuth.Autenticado).cuenta.rol)

        // 3. Recuperación de contraseña del cliente y validación de nueva clave
        authViewModel.reiniciarEstado()
        authViewModel.recuperarContrasena("cliente@duocuc.cl", "Nueva1234")
        assertTrue(authViewModel.estado.value is EstadoAuth.RecuperacionExitosa)

        authViewModel.iniciarSesion("cliente@duocuc.cl", "Cliente123")
        advanceUntilIdle()
        assertTrue(authViewModel.estado.value is EstadoAuth.Error)

        authViewModel.iniciarSesion("cliente@duocuc.cl", "Nueva1234")
        advanceUntilIdle()
        val estadoCliente = authViewModel.estado.value
        assertTrue(estadoCliente is EstadoAuth.Autenticado)
        assertEquals(RolUsuario.CLIENTE, (estadoCliente as EstadoAuth.Autenticado).cuenta.rol)
    }

    @Test
    fun crudClientes_agregarActualizarYEliminar_conservaPedidosExistentes() {
        val repository = PizzeriaRepository()

        // Evita duplicar RUT ya registrado
        val duplicado = Cliente("Duplicado", "+56 9 1111 2222", "dup@duocuc.cl", "18111222-1", "Dir")
        assertFalse(repository.agregarCliente(duplicado))

        // Alta y modificación de cliente nuevo
        val nuevoCliente = Cliente("Jorge Pérez", "+56 9 5555 6666", "jorge@duocuc.cl", "12345678-9", "Av. Uno 100")
        assertTrue(repository.agregarCliente(nuevoCliente))

        val clienteEditado = nuevoCliente.copy(direccion = "Av. Dos 200", preferenciasCompra = "Sin cebolla")
        assertTrue(repository.actualizarCliente("12345678-9", clienteEditado))
        val encontrado = repository.obtenerClientes().find { it.rut == "12345678-9" }
        assertEquals("Av. Dos 200", encontrado?.direccion)
        assertEquals("Sin cebolla", encontrado?.preferenciasCompra)

        // Eliminar un cliente NO debe borrar sus pedidos históricos
        assertTrue(repository.eliminarCliente("18111222-1"))
        assertTrue(repository.obtenerClientes().none { it.rut == "18111222-1" })
        assertTrue(repository.obtenerPedidos().any { it.idPedido == "1001" })
    }

    @Test
    fun pedidos_asignarRepartidorYActualizarEstados_actualizaCorrectamente() {
        val repository = PizzeriaRepository()

        assertTrue(repository.asignarRepartidor("1001", "Carlos Muñoz (Moto)"))
        assertEquals("Carlos Muñoz (Moto)", repository.obtenerPedidos().first().repartidorAsignado)

        assertTrue(repository.actualizarEstadoPedido("1001", "EN_CAMINO"))
        assertEquals("EN_CAMINO", repository.obtenerPedidos().first().estadoEntrega)

        assertTrue(repository.actualizarEstadoPedido("1001", "ENTREGADO"))
        assertEquals("ENTREGADO", repository.obtenerPedidos().first().estadoEntrega)

        // ID inexistente debe retornar false sin lanzar excepción
        assertFalse(repository.actualizarEstadoPedido("9999", "ENTREGADO"))
        assertFalse(repository.asignarRepartidor("9999", "Sofía Rojas (Bicicleta)"))
    }
}