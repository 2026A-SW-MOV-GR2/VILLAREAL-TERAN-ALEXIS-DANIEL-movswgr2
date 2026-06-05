package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SecurityScreen(onBack: () -> Unit) {
    var keyInput by remember { mutableStateOf("") }
    var valueInput by remember { mutableStateOf("") }
    var useEncryption by remember { mutableStateOf(false) } // False = SharedPreferences, True = EncryptedSharedPreferences

    var resultDisplay by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Módulo 3: Secretos y Configuración", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = keyInput,
                onValueChange = { keyInput = it },
                label = { Text("Llave (Key)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = valueInput,
                onValueChange = { valueInput = it },
                label = { Text("Valor (Value - Solo para Guardar)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Selector del mecanismo de almacenamiento
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Mecanismo de Almacenamiento Nativo:", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = !useEncryption, onClick = { useEncryption = false })
                        Text("SharedPreferences (Simple)")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = useEncryption, onClick = { useEncryption = true })
                        Text("EncryptedSharedPreferences (Cifrado)")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                // ACCIÓN 1: CREAR / ACTUALIZAR
                Button(
                    onClick = {
                        if (keyInput.isNotEmpty() && valueInput.isNotEmpty()) {
                            saveSecureData(keyInput, valueInput, useEncryption)
                            statusMessage = "✓ Guardado exitosamente"
                            valueInput = "" // Limpiamos el valor por seguridad
                        } else {
                            statusMessage = "Error: Llave y Valor requeridos para guardar."
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Guardar")
                }

                Spacer(modifier = Modifier.width(16.dp))

                // ACCIÓN 2: OBTENER (Conocimiento previo de la llave)
                Button(
                    onClick = {
                        if (keyInput.isNotEmpty()) {
                            val retrieved = getSecureData(keyInput, useEncryption)
                            if (retrieved != null) {
                                resultDisplay = retrieved
                                statusMessage = "✓ Secreto encontrado"
                            } else {
                                resultDisplay = ""
                                statusMessage = "❌ Secreto no encontrado en este compartimento"
                            }
                        } else {
                            statusMessage = "Error: Digita una llave para buscar."
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Recuperar")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Cuadro de visualización del secreto recuperado
            if (resultDisplay.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Valor Recuperado:", style = MaterialTheme.typography.labelLarge)
                        Text(resultDisplay, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }

            if (statusMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(statusMessage, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("Volver al menú") }
        }
    }
}