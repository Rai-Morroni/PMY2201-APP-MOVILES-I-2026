package cl.duoc.pizzeria.data.repository

import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza
import cl.duoc.pizzeria.data.EstadoPedido

/**
 * Implementación en memoria del repositorio de la pizzería.
 * Centraliza el estado de clientes, pedidos, catálogo y repartidores aplicando SRP.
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

    // Nómina de repartidores disponibles para asignación de despachos
    private val repartidoresDisponibles = listOf(
        "Carlos Muñoz (Moto)",
        "Sofía Rojas (Bicicleta)",
        "Diego Fuentes (Auto)"
    )

    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()

    init {
        val clienteInicial = Cliente(
            nombre = "Rainiero Morroni",
            telefono = "+56 9 1234 5678",
            email = "rainiero@duocuc.cl",
            rut = "18111222-1",
            direccion = "Domicilio Duoc UC 2026"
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

    override fun obtenerRepartidores(): List<String> = repartidoresDisponibles

    /**
     * Registra un pedido reutilizando el cliente si su RUT ya existe.
     */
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
            cantidadPizzas = cantidad,
            tamano = tamano,
            preferenciasEntrega = preferenciasEntrega
        )
        pedidos.add(nuevoPedido)

        return Pair(nuevoPedido, clienteExistente != null)
    }

    /**
     * Actualiza el estado de seguimiento reemplazando la instancia de Pedido
     * para garantizar la recomposición reactiva en Jetpack Compose.
     */
    override fun actualizarEstadoPedido(idPedido: String, nuevoEstado: String): Boolean {
        val indice = pedidos.indexOfFirst { it.idPedido == idPedido }
        if (indice == -1) return false

        val actual = pedidos[indice]
        pedidos[indice] = Pedido(
            idPedido = actual.idPedido,
            cliente = actual.cliente,
            tipoPizza = actual.tipoPizza,
            cantidadPizzas = actual.cantidadPizzas,
            tamano = actual.tamano,
            preferenciasEntrega = actual.preferenciasEntrega,
            repartidorAsignado = actual.repartidorAsignado,
            estadoEntrega = nuevoEstado
        ).apply {
            // Mantiene sincronizado el enum heredado cuando existe equivalencia
            when (nuevoEstado) {
                "EN_PREPARACION" -> cambiarEstado(EstadoPedido.EN_PREPARACION)
                "EN_CAMINO" -> cambiarEstado(EstadoPedido.EN_CAMINO)
            }
        }
        return true
    }

    /**
     * Asigna un repartidor reemplazando la instancia de Pedido para refrescar la UI al instante.
     */
    override fun asignarRepartidor(idPedido: String, nombreRepartidor: String): Boolean {
        val indice = pedidos.indexOfFirst { it.idPedido == idPedido }
        if (indice == -1) return false

        val actual = pedidos[indice]
        pedidos[indice] = Pedido(
            idPedido = actual.idPedido,
            cliente = actual.cliente,
            tipoPizza = actual.tipoPizza,
            cantidadPizzas = actual.cantidadPizzas,
            tamano = actual.tamano,
            preferenciasEntrega = actual.preferenciasEntrega,
            repartidorAsignado = nombreRepartidor,
            estadoEntrega = actual.estadoEntrega
        ).apply {
            cambiarEstado(actual.estado)
        }
        return true
    }

    override fun cancelarPedido(idPedido: String): Boolean {
        return pedidos.removeAll { it.idPedido == idPedido }
    }

    /**
     * Agrega un nuevo cliente evitando duplicidad por RUT.
     */
    override fun agregarCliente(cliente: Cliente): Boolean {
        if (clientes.any { it.rut.equals(cliente.rut, ignoreCase = true) }) return false
        clientes.add(cliente)
        return true
    }

    /**
     * Reemplaza los datos de un cliente existente identificado por su RUT original.
     */
    override fun actualizarCliente(rutOriginal: String, clienteActualizado: Cliente): Boolean {
        val indice = clientes.indexOfFirst { it.rut == rutOriginal }
        if (indice == -1) return false
        clientes[indice] = clienteActualizado
        return true
    }

    /**
     * Elimina un cliente del listado según su RUT.
     */
    override fun eliminarCliente(rut: String): Boolean {
        return clientes.removeAll { it.rut == rut }
    }
}

/**
 * Proveedor centralizado de instancias de repositorio.
 */
object RepositoryProvider {
    val pizzeriaRepository: IPizzeriaRepository = PizzeriaRepository()
    val authRepository: IAuthRepository = AuthRepository()
}