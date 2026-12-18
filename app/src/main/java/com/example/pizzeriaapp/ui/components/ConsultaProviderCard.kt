package com.example.pizzeriaapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Tarjeta reutilizable para consultar y mostrar los registros expuestos por PizzeriaContentProvider.
 */
@Composable
fun ConsultaProviderCard(
    resultadoProvider: String,
    onConsultar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Exportación vía Content Provider",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = onConsultar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Consultar Pedidos (ContentProvider)")
            }
            if (resultadoProvider.isNotEmpty()) {
                Text(
                    text = resultadoProvider,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}