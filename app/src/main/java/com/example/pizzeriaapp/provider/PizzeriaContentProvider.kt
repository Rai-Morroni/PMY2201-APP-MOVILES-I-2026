package com.example.pizzeriaapp.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.content.pm.PackageManager
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import cl.duoc.pizzeria.data.repository.RepositoryProvider

/**
 * Content Provider con validación de permisos, URI y proyección de columnas
 * para exponer los pedidos de forma segura.
 */
class PizzeriaContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.example.pizzeriaapp.provider"
        const val PATH_PEDIDOS = "pedidos"
        const val PERMISO_LECTURA = "com.example.pizzeriaapp.permission.READ_PEDIDOS"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_PEDIDOS")

        private const val CODE_PEDIDOS = 1
        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, PATH_PEDIDOS, CODE_PEDIDOS)
        }

        val COLUMNAS = arrayOf("id_pedido", "cliente", "producto", "cantidad", "total", "estado")
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val ctx = context ?: throw IllegalStateException("Contexto no disponible en ContentProvider.")

        // Verificación explícita del permiso de lectura
        val permisoOtorgado = ctx.checkCallingOrSelfPermission(PERMISO_LECTURA) ==
                PackageManager.PERMISSION_GRANTED
        if (!permisoOtorgado) {
            throw SecurityException("Acceso denegado: se requiere el permiso $PERMISO_LECTURA")
        }

        // Validación de columnas si el cliente solicita una proyección específica
        if (projection != null) {
            val columnasInvalidas = projection.filterNot { it in COLUMNAS }
            if (columnasInvalidas.isNotEmpty()) {
                throw IllegalArgumentException("Columnas no válidas: ${columnasInvalidas.joinToString()}")
            }
        }

        return when (uriMatcher.match(uri)) {
            CODE_PEDIDOS -> {
                val cursor = MatrixCursor(COLUMNAS)
                val pedidos = RepositoryProvider.pizzeriaRepository.obtenerPedidos()
                pedidos.forEach { pedido ->
                    cursor.addRow(
                        arrayOf(
                            pedido.idPedido,
                            pedido.cliente.nombre,
                            pedido.tipoPizza.nombrePizza,
                            pedido.cantidadPizzas,
                            pedido.calcularTotal(),
                            pedido.estado.toString()
                        )
                    )
                }
                cursor.setNotificationUri(ctx.contentResolver, uri)
                cursor
            }
            else -> throw IllegalArgumentException("URI no soportada: $uri")
        }
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            CODE_PEDIDOS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_PEDIDOS"
            else -> null
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}