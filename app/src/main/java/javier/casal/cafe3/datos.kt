package javier.casal.cafe3

// Modelo de datos que representa una bebida de café del catálogo
data class Cafe(
    val nombre: String, // Nombre comercial del café
    val precio: Double, // Precio unitario en euros
    var stock: Int // Unidades disponibles (mutable para descontar al servir)
)

// Singleton con el catálogo inicial de cafés y búsqueda por nombre
object CatalogoCafes {
    // Lista predefinida de cafés disponibles y su stock inicial
    val cafes: List<Cafe> = listOf(
        Cafe("Cafe Solo", 1.20, 5),
        Cafe("Cafe con Leche", 1.50, 5),
        Cafe("Cafe Cortado", 1.30, 5),
        Cafe("Cafe Americano", 1.10, 0),
        Cafe("Cafe Capuchino", 1.80, 5)
    )

    // Busca un café ignorando mayúsculas y minúsculas; devuelve null si no existe
    fun buscarCafe(nombre: String): Cafe? {
        return cafes.find { it.nombre.equals(nombre, ignoreCase = true) }
    }
}

// Jerarquía cerrada que modela los distintos estados posibles de la máquina expendedora
sealed interface EstadoMaquina {
    data object Inactivo : EstadoMaquina // Máquina apagada o inactiva
    data object EsperandoDinero : EstadoMaquina // A la espera de que el usuario introduzca saldo
    data class Seleccionando(val producto: String = "") : EstadoMaquina // Usuario eligiendo producto/saldo
    data class Preparando(val producto: String) : EstadoMaquina // Elaborando la bebida seleccionada
    data class ServirBebida(val producto: String, val cambio: Double) : EstadoMaquina // Bebida lista y cambio calculado
    data class FueraServicio(val motivo: String) : EstadoMaquina // Avería o falta de ingredientes que bloquea el uso
}

// Opciones adicionales configurables para el café
data class ExtrasCafe(
    val azucar: Boolean = false, // Indica si se añade azúcar
    val miel: Boolean = false, // Indica si se añade miel
    val hielo: Boolean = false // Indica si se añade hielo
)