package cl.duoc.pizzeria.data.repository

import cl.duoc.pizzeria.data.Cliente
import cl.duoc.pizzeria.data.Pedido
import cl.duoc.pizzeria.data.Pizza

/**
 * Contrato del repositorio de datos.
 * Desacopla la lógica de acceso a datos de los ViewModels (Principio de Inversión de Dependencias - SOLID).
 */
interface IPizzeriaRepository {
    fun obtenerClientes(): List<Cliente>
    fun obtenerPedidos(): List<Pedido>
    fun obtenerProductos(): List<Pizza>
    fun registrarPedido(
        nombre: String,
        rutNormalizado: String,
        email: String,
        telefonoFormateado: String,
        pizza: Pizza,
        cantidad: Int
    ): Pair<Pedido, Boolean>
    fun cancelarPedido(idPedido: String): Boolean
}