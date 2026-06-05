package org.example.project

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppState {
    MENU, CRUD_LIST, CRUD_FORM, API_NETWORK, SECURE_STORAGE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    MaterialTheme {
        var currentScreen by remember { mutableStateOf(AppState.MENU) }

        // REQUERIMIENTO MÓDULO 2: Switch para conmutar el origen de datos
        // false = SQL (Relacional), true = NoSQL (Documental)
        //var useNoSql by remember { mutableStateOf(false) }

        // Seleccionamos dinámicamente el repositorio nativo de Android según el switch
        //val currentRepository = if (useNoSql) getNoSqlRepository() else getSqlRepository()

        // Por estas líneas nuevas integrando el Coordinador:
        var useNoSql by remember { mutableStateOf(false) }
        val coordinator = remember { PersistenceCoordinator(getSqlRepository(), getNoSqlRepository()) }
        coordinator.useNoSql = useNoSql
        val currentRepository = coordinator.getCurrentRepository()

        // Lista reactiva que se lee de la base de datos seleccionada
        var localItems by remember { mutableStateOf(currentRepository.getAll()) }

        var showDeleteDialog by remember { mutableStateOf(false) }
        var selectedItem: MockItem? by remember { mutableStateOf(null) }

        // Efecto para recargar INSTANTÁNEAMENTE la lista cuando se mueve el Switch
        LaunchedEffect(useNoSql, currentScreen) {
            localItems = currentRepository.getAll()
        }

        DeleteConfirmDialog(
            showDialog = showDeleteDialog,
            onConfirm = {
                selectedItem?.let {
                    currentRepository.delete(it.id)
                    localItems = currentRepository.getAll() // Recarga
                }
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )

        when (currentScreen) {
            AppState.MENU -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Taller 4: EPN Móviles", style = MaterialTheme.typography.headlineLarge)
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(onClick = { currentScreen = AppState.CRUD_LIST }, modifier = Modifier.fillMaxWidth()) {
                        Text("Módulo 2: Persistencia Dual (SQL/NoSQL)")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { currentScreen = AppState.API_NETWORK }, modifier = Modifier.fillMaxWidth()) {
                        Text("Módulo 1: Red (JSONPlaceholder)")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { currentScreen = AppState.SECURE_STORAGE }, modifier = Modifier.fillMaxWidth()) {
                        Text("Módulo 3: Gestión de Secretos (Seguridad)")
                    }
                }
            }

            AppState.SECURE_STORAGE -> {
                SecurityScreen(onBack = { currentScreen = AppState.MENU })
            }

            AppState.API_NETWORK -> {
                NetworkScreen(onBack = { currentScreen = AppState.MENU })
            }

            AppState.CRUD_FORM -> {
                FormScreen(
                    isUpdate = false,
                    onSave = { id, title, subtitle ->
                        val nuevoItem = MockItem(id, if(useNoSql) "🍃" else "📁", title, subtitle)
                        currentRepository.insert(nuevoItem)
                        currentScreen = AppState.CRUD_LIST
                    },
                    onCancel = { currentScreen = AppState.CRUD_LIST }
                )
            }

            AppState.CRUD_LIST -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(if (useNoSql) "Paradigma NoSQL (JSON)" else "Paradigma SQL (SQLite)") },
                            actions = {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 8.dp)) {
                                    Text(if (useNoSql) "NoSQL" else "SQL", style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Switch(
                                        checked = useNoSql,
                                        onCheckedChange = { useNoSql = it }
                                    )
                                }
                            }
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(onClick = { currentScreen = AppState.CRUD_FORM }) {
                            Text("➕")
                        }
                    }
                ) { paddingValues ->
                    Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {

                        // Botón para regresar al menú principal
                        TextButton(onClick = { currentScreen = AppState.MENU }, modifier = Modifier.padding(start = 16.dp)) {
                            Text("← Volver al Menú")
                        }

                        if (localItems.isEmpty()) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("No hay datos en esta base local.")
                            }
                        } else {
                            LazyColumn(modifier = Modifier.weight(1f).fillMaxSize()) {
                                items(localItems) { item ->
                                    // REQUERIMIENTO INDICADOR VISUAL: Colores distintos según la BD activa
                                    val backgroundColor = if (useNoSql) Color(0xFFE8F5E9) else Color(0xFFE3F2FD) // Verde claro vs Azul claro

                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                        colors = CardDefaults.cardColors(containerColor = backgroundColor)
                                    ) {
                                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(item.emoji, style = MaterialTheme.typography.headlineMedium)
                                            Spacer(modifier = Modifier.width(16.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                                Text(item.subtitle, style = MaterialTheme.typography.bodyMedium)
                                            }
                                            IconButton(onClick = {
                                                selectedItem = item
                                                showDeleteDialog = true
                                            }) {
                                                Text("🗑️")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}