package javier.casal.cafe3

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// ViewModel que contiene la lógica y los datos de la aplicación
class MyViewModel : ViewModel() {

    val totalDinero = MutableStateFlow(0.0)

    fun calcular(cantidadTexto: String) {
        // Permite escribir coma o punto decimal (ej. "1,50" o "1.50")
        val normalizado = cantidadTexto.trim().replace(',', '.')
        val cantidad = normalizado.toDoubleOrNull()

        if (cantidad != null) {
            totalDinero.value += cantidad
            Log.d("ViewModel", "Añadido: $cantidad | Nuevo total: ${totalDinero.value}")
        } else {
            Log.w("ViewModel", "Entrada no válida: '$cantidadTexto'")
        }
    }
}