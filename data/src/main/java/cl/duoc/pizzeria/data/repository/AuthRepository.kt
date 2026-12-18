package cl.duoc.pizzeria.data.repository

/**
 * Define los perfiles de acceso permitidos dentro de la plataforma Kotlin Pizza.
 */
enum class RolUsuario {
    PERSONAL,
    CLIENTE
}

/**
 * Representa una cuenta registrada para el inicio de sesión y control de acceso.
 *
 * @property email Correo electrónico único utilizado como credencial de acceso.
 * @property password Contraseña asociada a la cuenta.
 * @property nombre Nombre visible del usuario en la interfaz.
 * @property rol Perfil que determina la pantalla de destino tras autenticarse.
 */
data class CuentaUsuario(
    val email: String,
    var password: String,
    val nombre: String,
    val rol: RolUsuario
)

/**
 * Contrato del repositorio de autenticación (Principio de Inversión de Dependencias - SOLID).
 */
interface IAuthRepository {
    fun autenticar(email: String, password: String): CuentaUsuario?
    fun recuperarContrasena(email: String, nuevaPassword: String): Boolean
}

/**
 * Implementación en memoria del repositorio de autenticación con cuentas precargadas
 * para pruebas de acceso de personal autorizado y clientes.
 */
class AuthRepository : IAuthRepository {

    private val cuentas = mutableListOf(
        CuentaUsuario(
            email = "admin@pizzeria.cl",
            password = "Admin123",
            nombre = "Administrador Local",
            rol = RolUsuario.PERSONAL
        ),
        CuentaUsuario(
            email = "cliente@duocuc.cl",
            password = "Cliente123",
            nombre = "Rainiero Morroni",
            rol = RolUsuario.CLIENTE
        )
    )

    /**
     * Valida las credenciales ingresadas ignorando mayúsculas en el correo electrónico.
     * @return La cuenta coincidente o null si las credenciales son incorrectas.
     */
    override fun autenticar(email: String, password: String): CuentaUsuario? {
        return cuentas.find {
            it.email.equals(email.trim(), ignoreCase = true) && it.password == password
        }
    }

    /**
     * Actualiza la contraseña de una cuenta existente si el correo está registrado.
     * @return true si el restablecimiento fue exitoso, false si el correo no existe.
     */
    override fun recuperarContrasena(email: String, nuevaPassword: String): Boolean {
        val cuenta = cuentas.find { it.email.equals(email.trim(), ignoreCase = true) }
            ?: return false
        cuenta.password = nuevaPassword
        return true
    }
}