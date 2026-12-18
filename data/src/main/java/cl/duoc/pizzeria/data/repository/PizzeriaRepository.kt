package cl.duoc.pizzeria.data.repository

import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza

/**
 * Implementación en memoria del repositorio de la pizzería.
 * Centraliza las colecciones y la regla de negocio para evitar clientes duplicados por RUT (SRP).
 */
class PizzeriaRepository : IPizzeriaRepository {

    private var contadorId = 1001

    private val catalogoInicial = listOf(
        Pizza(
            nombrePizza = "Pepperoni",
            precioUnitario = 8990,
            recetaPizza = mapOf("Masa" to 1, "Queso Mozzarella" to 1, "Salsa Tomates" to 1, "Pepperoni" to 1)
        ),
        Pizza(
            nombrePizza = "Margarita",
            precioUnitario = 7490,
            recetaPizza = mapOf("Masa" to 1, "Queso Mozzarella" to 1, "Salsa Tomates" to 1, "Albahaca" to 1)
        ),
        Pizza(
            nombrePizza = "Cuatro Quesos",
            precioUnitario = 9490,
            recetaPizza = mapOf("Masa" to 1, "Queso Mozzarella" to 1, "Parmesano" to 1, "Gorgonzola" to 1)
        )
    )

    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()

    init {
        val clienteInicial = Cliente(
            nombre = "Rainiero Morroni",
            telefono = "+56 (9) 1234-5678",
            email = "rainiero@duocuc.cl",
            rut = "18115634-1",
            direccion = "Edificio Duoc UC 2026"
        )
        val pedidoInicial = Pedido(
            idPedido = (contadorId++).toString(),
            cliente = clienteInicial,
            tipoPizza = catalogoInicial.first(),
            cantidadPizzas = 2
        )
        clientes.add(clienteInicial)
        pedidos.add(pedidoInicial)
    }

    override fun obtenerClientes(): List<Cliente> = clientes.toList()

    override fun obtenerPedidos(): List<Pedido> = pedidos.toList()

    override fun obtenerProductos(): List<Pizza> = catalogoInicial

    /**
     * Registra un pedido reutilizando el cliente si su RUT ya existe.
     * Retorna un Pair con el Pedido creado y un Boolean indicando si el cliente ya existía.
     */
    override fun registrarPedido(
        nombre: String,
        rutNormalizado: String,
        email: String,
        telefonoFormateado: String,
        pizza: Pizza,
        cantidad: Int
    ): Pair<Pedido, Boolean> {
        val clienteExistente = clientes.find { it.rut == rutNormalizado }

        val clientePedido = clienteExistente ?: Cliente(
            nombre = nombre,
            telefono = telefonoFormateado,
            email = email,
            rut = rutNormalizado,
            direccion = "Retiro en local"
        ).also { clientes.add(it) }

        val nuevoPedido = Pedido(
            idPedido = (contadorId++).toString(),
            cliente = clientePedido,
            tipoPizza = pizza,
            cantidadPizzas = cantidad
        )
        pedidos.add(nuevoPedido)

        return Pair(nuevoPedido, clienteExistente != null)
    }

    /**
     * Elimina un pedido del registro en memoria según su identificador.
     */
    override fun cancelarPedido(idPedido: String): Boolean {
        return pedidos.removeAll { it.idPedido == idPedido }
    }
}

/**
 * Proveedor único (KISS) para compartir la misma instancia del repositorio entre los ViewModels.
 */
object RepositoryProvider {
    val pizzeriaRepository: IPizzeriaRepository = PizzeriaRepository()
    val authRepository: IAuthRepository = AuthRepository()
}