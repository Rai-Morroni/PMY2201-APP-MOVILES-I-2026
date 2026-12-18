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
     * Valida un número telefónico chileno aceptando 9 dígitos locales (ej: "9 1234 5678")
     * o el formato completo con código de país (+56 / 56 + 9 dígitos = 11 dígitos).
     * Rechaza letras o símbolos ajenos a un teléfono.
     */
    fun esTelefonoValido(telefono: String): Boolean {
        val limpio = telefono.trim()
        if (limpio.isEmpty()) return false
        // Permite dígitos, espacios, guiones, paréntesis y un '+' opcional únicamente al inicio
        if (!Regex("^\\+?[0-9\\s()-]+$").matches(limpio)) return false

        val soloDigitos = limpio.filter { it.isDigit() }
        return soloDigitos.length == 9 ||
                (soloDigitos.length == 11 && soloDigitos.startsWith("56"))
    }

    /**
     * Normaliza cualquier teléfono válido al formato estándar "+56 9 1234 5678".
     * Es idempotente: si ya trae +56/56, no duplica el prefijo.
     */
    fun formatearTelefono(telefono: String): String {
        val soloDigitos = telefono.filter { it.isDigit() }
        val numeroLocal = when {
            soloDigitos.length == 11 && soloDigitos.startsWith("56") -> soloDigitos.drop(2)
            soloDigitos.length == 9 -> soloDigitos
            else -> return telefono.trim()
        }
        return "+56 ${numeroLocal[0]} ${numeroLocal.substring(1, 5)} ${numeroLocal.substring(5, 9)}"
    }

    /**
     * Extrae los 9 dígitos locales (sin +56) en formato "9 1234 5678"
     * para precargar el campo de edición en los formularios.
     */
    fun obtenerNumeroSinPrefijo(telefono: String): String {
        val soloDigitos = telefono.filter { it.isDigit() }
        val numeroLocal = when {
            soloDigitos.length == 11 && soloDigitos.startsWith("56") -> soloDigitos.drop(2)
            soloDigitos.length == 9 -> soloDigitos
            else -> return telefono.trim()
        }
        return "${numeroLocal[0]} ${numeroLocal.substring(1, 5)} ${numeroLocal.substring(5, 9)}"
    }

    /**
     * Valida que la cantidad de productos solicitados esté dentro del rango permitido por pedido.
     */
    fun esCantidadValida(cantidad: Int): Boolean {
        return cantidad in 1..100
    }
}