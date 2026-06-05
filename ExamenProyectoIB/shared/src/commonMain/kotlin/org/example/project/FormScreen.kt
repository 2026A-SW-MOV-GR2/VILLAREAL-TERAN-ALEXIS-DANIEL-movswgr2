package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FormScreen(isUpdate: Boolean, onSave: (Int, String, String) -> Unit, onCancel: () -> Unit) {
    var idInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    var subtitleInput by remember { mutableStateOf("") }

    Scaffold { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp).fillMaxSize()) {
            Text(
                text = if (isUpdate) "Modificar Registro Local" else "Insertar en Base Local",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = idInput,
                onValueChange = { idInput = it },
                label = { Text("ID Numérico (Key)") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUpdate // El ID no se edita si es actualización
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = subtitleInput,
                onValueChange = { subtitleInput = it },
                label = { Text("Subtítulo") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onCancel) { Text("Cancelar") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    val id = idInput.toIntOrNull() ?: 0
                    if (id != 0 && titleInput.isNotEmpty()) {
                        onSave(id, titleInput, subtitleInput)
                    }
                }) {
                    Text("Guardar")
                }
            }
        }
    }
}