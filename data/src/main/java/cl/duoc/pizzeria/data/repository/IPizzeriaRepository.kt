package cl.duoc.pizzeria.data.repository

import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza

/**
 * Contrato del repositorio principal de la pizzería (Principio de Inversión de Dependencias - SOLID).
 * Define las operaciones CRUD para clientes, pedidos, productos y asignación de repartidores.
 */
interface IPizzeriaRepository {
    // Consultas
    fun obtenerClientes(): List<Cliente>
    fun obtenerPedidos(): List<Pedido>
    fun obtenerProductos(): List<Pizza>
    fun obtenerRepartidores(): List<String>

    // Gestión de Pedidos (CRUD + Seguimiento)
    fun registrarPedido(
        nombre: String,
        rutNormalizado: String,
        email: String,
        telefonoFormateado: String,
        pizza: Pizza,
        cantidad: Int,
        tamano: String = "Familiar",
        preferenciasEntrega: String = "Entrega estándar"
    ): Pair<Pedido, Boolean>

    fun actualizarEstadoPedido(idPedido: String, nuevoEstado: String): Boolean
    fun asignarRepartidor(idPedido: String, nombreRepartidor: String): Boolean
    fun cancelarPedido(idPedido: String): Boolean

    // Gestión de Clientes (CRUD)
    fun agregarCliente(cliente: Cliente): Boolean
    fun actualizarCliente(rutOriginal: String, clienteActualizado: Cliente): Boolean
    fun eliminarCliente(rut: String): Boolean
}