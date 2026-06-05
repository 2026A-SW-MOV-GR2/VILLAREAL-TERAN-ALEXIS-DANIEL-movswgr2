package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun NetworkScreen(onBack: () -> Unit) {
    val apiService = remember { PostApiService() }
    val scope = rememberCoroutineScope()

    // Estados de la interfaz
    var searchId by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }

    // Control de flujo y requerimientos técnicos
    var isLoading by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Módulo 1: Consumo de APIs", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))

            // --- SECCIÓN DE BÚSQUEDA ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchId,
                    onValueChange = { searchId = it },
                    label = { Text("ID del Post") },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading // Deshabilitado si carga
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val id = searchId.toIntOrNull()
                        if (id != null) {
                            scope.launch {
                                try {
                                    isLoading = true
                                    feedbackMessage = "Consultando..."
                                    val result = apiService.getPost(id)
                                    titleInput = result.title
                                    bodyInput = result.body
                                    feedbackMessage = "Datos cargados con éxito"
                                } catch (e: Exception) {
                                    feedbackMessage = "Error al consultar: ${e.message}"
                                } finally {
                                    isLoading = false
                                }
                            }
                        } else {
                            feedbackMessage = "Por favor, ingresa un ID válido"
                        }
                    },
                    enabled = !isLoading && searchId.isNotEmpty()
                ) {
                    Text("Obtener")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Indicador de carga visual exigido
            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
            }

            // --- FORMULARIO EDITABLE ---
            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = { Text("Título del Post") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading // REQUERIMIENTO: Deshabilitar en tránsito
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = bodyInput,
                onValueChange = { bodyInput = it },
                label = { Text("Cuerpo del Post") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                enabled = !isLoading // REQUERIMIENTO: Deshabilitar en tránsito
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- ACCIONES ---
            Button(
                onClick = {
                    val id = searchId.toIntOrNull()
                    if (id != null) {
                        scope.launch {
                            try {
                                isLoading = true
                                feedbackMessage = "Actualizando en servidor..."
                                val updatedPost = Post(id = id, title = titleInput, body = bodyInput)

                                // Mandamos el PUT
                                val response = apiService.updatePost(id, updatedPost)

                                // Capturamos la respuesta exitosa y actualizamos la UI
                                titleInput = response.title
                                bodyInput = response.body
                                feedbackMessage = "¡200 OK! Cambios confirmados en la UI"
                            } catch (e: Exception) {
                                feedbackMessage = "Error al actualizar: ${e.message}"
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && titleInput.isNotEmpty()
            ) {
                Text("Actualizar")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mensaje de estado en pantalla
            if (feedbackMessage.isNotEmpty()) {
                Text(
                    text = feedbackMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            TextButton(onClick = onBack) {
                Text("Volver al menú")
            }
        }
    }
}