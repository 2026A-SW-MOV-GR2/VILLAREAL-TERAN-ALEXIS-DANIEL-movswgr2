package org.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // --- INYECCIÓN DEL CONTEXTO NATIVO ---
        // Esto le permite a los repositorios saber en qué carpeta del teléfono guardar el SQLite y el JSON
        AndroidContext.context = this.applicationContext

        setContent {
            App()
        }
    }
}