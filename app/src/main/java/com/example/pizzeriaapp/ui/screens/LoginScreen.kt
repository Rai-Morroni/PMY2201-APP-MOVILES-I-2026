package com.example.pizzeriaapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.R
import com.example.pizzeriaapp.viewmodel.EstadoAuth

/**
 * Pantalla de inicio de sesión con Material Theme 3, animación Fade In
 * y diálogo integrado para recuperación de contraseña.
 */
@Composable
fun LoginScreen(
    estadoAuth: EstadoAuth,
    isLoading: Boolean,
    onIniciarSesion: (String, String) -> Unit,
    onRecuperarContrasena: (String, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mostrarDialogoRecuperacion by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(600))
            ) {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "Logotipo Kotlin Pizza",
                            modifier = Modifier.size(72.dp)
                        )
                        Text(
                            text = "Kotlin Pizza",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Acceso Personal y Clientes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Correo electrónico") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Contraseña") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                        } else {
                            Button(
                                onClick = { onIniciarSesion(email, password) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Iniciar Sesión")
                            }
                        }

                        TextButton(onClick = { mostrarDialogoRecuperacion = true }) {
                            Text("¿Olvidaste tu contraseña?")
                        }

                        // Mensajes de retroalimentación según estado tipado
                        when (estadoAuth) {
                            is EstadoAuth.Error -> {
                                Text(
                                    text = estadoAuth.mensaje,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            is EstadoAuth.RecuperacionExitosa -> {
                                Text(
                                    text = estadoAuth.mensaje,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            else -> Unit
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Demo Personal: admin@pizzeria.cl / Admin123\nDemo Cliente: cliente@duocuc.cl / Cliente123",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }

    // Diálogo modal para restablecimiento de contraseña
    if (mostrarDialogoRecuperacion) {
        var emailRec by remember { mutableStateOf(email) }
        var nuevaPass by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { mostrarDialogoRecuperacion = false },
            title = { Text("Recuperar Contraseña") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ingresa tu correo registrado y define una nueva contraseña:")
                    OutlinedTextField(
                        value = emailRec,
                        onValueChange = { emailRec = it },
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nuevaPass,
                        onValueChange = { nuevaPass = it },
                        label = { Text("Nueva contraseña (mín. 6)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRecuperarContrasena(emailRec, nuevaPass)
                        mostrarDialogoRecuperacion = false
                    }
                ) {
                    Text("Restablecer")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRecuperacion = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}