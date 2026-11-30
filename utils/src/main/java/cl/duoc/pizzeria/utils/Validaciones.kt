package cl.duoc.pizzeria.utils

/**
 * Utilidades de validación y formateo de datos de entrada reutilizables entre módulos.
 */
object Validaciones {

    // Exige usuario, '@', dominio válido y extensión (TLD) de 2 a 6 letras
    private val patronEmail = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,6}$")

    // Formato chileno sin puntos y con guion (ej: 12345678-9 o 1234567-K)
    private val patronRut = Regex("^[0-9]{7,8}-[0-9Kk]$")

    /**
     * Valida la estructura básica de un correo electrónico y la longitud de su extensión.
     */
    fun esEmailValido(email: String): Boolean {
        return email.trim().matches(patronEmail)
    }

    /**
     * Verifica que el RUT cumpla con el formato de 7 u 8 dígitos seguidos de guion y dígito verificador.
     */
    fun esRutValido(rut: String): Boolean {
        return rut.trim().matches(patronRut)
    }

    /**
     * Estandariza el RUT eliminando espacios y convirtiendo la letra 'k' a mayúscula.
     */
    fun normalizarRut(rut: String): String {
        return rut.trim().uppercase()
    }

    /**
     * Comprueba que el teléfono contenga exclusivamente entre 9 y 11 dígitos numéricos.
     */
    fun esTelefonoValido(telefono: String): Boolean {
        val limpio = telefono.trim()
        return limpio.length in 9..11 && limpio.all { it.isDigit() }
    }

    /**
     * Formatea números chilenos de 9 dígitos al estándar +56 (9) XXXX-XXXX.
     */
    fun formatearTelefono(telefono: String): String {
        val soloDigitos = telefono.filter { it.isDigit() }
        return if (soloDigitos.length == 9) {
            "+56 (${soloDigitos.substring(0, 1)}) ${soloDigitos.substring(1, 5)}-${soloDigitos.substring(5)}"
        } else {
            telefono
        }
    }

    /**
     * Valida que la cantidad de productos solicitados esté dentro del rango permitido por pedido.
     */
    fun esCantidadValida(cantidad: Int): Boolean {
        return cantidad in 1..100
    }
}