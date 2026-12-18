package cl.duoc.pizzeria.data
data class Cliente(
    override val nombre: String,
    override var telefono: String,
    override val email: String,
    override val rut: String,
    val direccion: String,
    val preferenciasCompra: String = "Sin preferencias"
) : Usuario(nombre, telefono, email, rut)