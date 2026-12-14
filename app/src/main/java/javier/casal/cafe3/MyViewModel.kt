package javier.casal.cafe3

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MyViewModel : ViewModel() {

    private val _estadoMaquina = MutableStateFlow<EstadoMaquina>(EstadoMaquina.EsperandoDinero)
    val estadoMaquina: StateFlow<EstadoMaquina> = _estadoMaquina.asStateFlow()

    private val _totalDinero = MutableStateFlow(0.0)
    val totalDinero: StateFlow<Double> = _totalDinero.asStateFlow()

    private val _cafeSeleccionado = MutableStateFlow("")
    val cafeSeleccionado: StateFlow<String> = _cafeSeleccionado.asStateFlow()

    private val _extras = MutableStateFlow(ExtrasCafe())
    val extras: StateFlow<ExtrasCafe> = _extras.asStateFlow()

    private val _mensaje = MutableStateFlow("Inserte dinero o seleccione un café")
    val mensaje: StateFlow<String> = _mensaje.asStateFlow()

    val opcionesCafe: List<String> = CatalogoCafes.cafes.map { it.nombre }

    fun calcular(cantidadTexto: String) {
        if (_estadoMaquina.value is EstadoMaquina.FueraServicio || _estadoMaquina.value is EstadoMaquina.Inactivo) {
            _mensaje.value = "La máquina no está disponible para recibir dinero"
            return
        }

        val normalizado = cantidadTexto.trim().replace(',', '.')
        val cantidad = normalizado.toDoubleOrNull()

        if (cantidad != null && cantidad > 0.0) {
            _totalDinero.update { it + cantidad }
            if (_estadoMaquina.value is EstadoMaquina.EsperandoDinero) {
                _estadoMaquina.value = EstadoMaquina.Seleccionando(_cafeSeleccionado.value)
            }
            _mensaje.value = "Saldo añadido: +${"%.2f".format(cantidad)}€"
            Log.d("ViewModel", "Añadido: $cantidad | Nuevo total: ${_totalDinero.value}")
        } else {
            _mensaje.value = "Cantidad no válida"
            Log.w("ViewModel", "Entrada no válida: '$cantidadTexto'")
        }
    }

    fun seleccionarCafe(nombre: String) {
        _cafeSeleccionado.value = nombre
        if (_estadoMaquina.value is EstadoMaquina.EsperandoDinero || _estadoMaquina.value is EstadoMaquina.Seleccionando) {
            _estadoMaquina.value = EstadoMaquina.Seleccionando(nombre)
        }
        _mensaje.value = "Seleccionado: $nombre"
    }

    fun actualizarAzucar(valor: Boolean) {
        _extras.update { it.copy(azucar = valor) }
    }

    fun actualizarMiel(valor: Boolean) {
        _extras.update { it.copy(miel = valor) }
    }

    fun actualizarHielo(valor: Boolean) {
        _extras.update { it.copy(hielo = valor) }
    }

    fun prepararCafe(hayIngredientes: Boolean = true) {
        val nombreCafe = _cafeSeleccionado.value
        val cafe = CatalogoCafes.buscarCafe(nombreCafe)

        if (cafe == null) {
            _mensaje.value = "Selecciona un café válido"
            return
        }
        if (cafe.stock <= 0) {
            _mensaje.value = "Sin stock de ${cafe.nombre}"
            return
        }
        if (_totalDinero.value < cafe.precio) {
            val falta = cafe.precio - _totalDinero.value
            _mensaje.value = "Saldo insuficiente. Faltan ${"%.2f".format(falta)}€"
            return
        }

        _estadoMaquina.value = EstadoMaquina.Preparando(cafe.nombre)

        if (!hayIngredientes) {
            _estadoMaquina.value = EstadoMaquina.FueraServicio("Falta de ingredientes")
            _mensaje.value = "Fuera de servicio: falta de ingredientes"
            return
        }

        cafe.stock -= 1
        val cambio = _totalDinero.value - cafe.precio
        _totalDinero.value = 0.0
        _estadoMaquina.value = EstadoMaquina.ServirBebida(cafe.nombre, cambio)
        _mensaje.value = "Sirviendo ${cafe.nombre} (Cambio: ${"%.2f".format(cambio)}€)"
    }

    fun recogerBebida() {
        _estadoMaquina.value = EstadoMaquina.EsperandoDinero
        _cafeSeleccionado.value = ""
        _extras.value = ExtrasCafe()
        _mensaje.value = "Listo para un nuevo pedido"
    }

    fun reparar() {
        if (_estadoMaquina.value is EstadoMaquina.FueraServicio) {
            _estadoMaquina.value = EstadoMaquina.EsperandoDinero
            _mensaje.value = "Máquina reparada y lista"
        }
    }
}