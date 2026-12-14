package javier.casal.cafe3

data class Cafe(
    val nombre: String,
    val precio: Double,
    var stock: Int
)

object CatalogoCafes {
    val cafes: List<Cafe> = listOf(
        Cafe("Cafe Solo", 1.20, 5),
        Cafe("Cafe con Leche", 1.50, 5),
        Cafe("Cafe Cortado", 1.30, 5),
        Cafe("Cafe Americano", 1.10, 0),
        Cafe("Cafe Capuchino", 1.80, 5)
    )

    fun buscarCafe(nombre: String): Cafe? {
        return cafes.find { it.nombre.equals(nombre, ignoreCase = true) }
    }
}

sealed interface EstadoMaquina {
    data object Inactivo : EstadoMaquina
    data object EsperandoDinero : EstadoMaquina
    data class Seleccionando(val producto: String = "") : EstadoMaquina
    data class Preparando(val producto: String) : EstadoMaquina
    data class ServirBebida(val producto: String, val cambio: Double) : EstadoMaquina
    data class FueraServicio(val motivo: String) : EstadoMaquina
}

data class ExtrasCafe(
    val azucar: Boolean = false,
    val miel: Boolean = false,
    val hielo: Boolean = false
)