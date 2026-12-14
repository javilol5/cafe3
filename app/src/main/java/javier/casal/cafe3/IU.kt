package javier.casal.cafe3

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.*
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// Composable principal de la interfaz de usuario en Jetpack Compose
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IU(model: MyViewModel) {
    // Observa el saldo total acumulado desde el ViewModel
    val totalDinero by model.totalDinero.collectAsState()
    // Estado local del texto introducido para añadir saldo
    var entradaTexto by remember { mutableStateOf("") }

    // Lista local de opciones para el desplegable
    val opcionesCafe = listOf("cafe1", "cafe2", "cafe3")
    // Controla si el menú desplegable está abierto o cerrado
    var expandido by remember { mutableStateOf(false) }
    // Almacena el café elegido en la UI
    var cafeSeleccionado by remember { mutableStateOf("") }

    // Estados locales para los checkboxes de extras
    var azucar by remember { mutableStateOf(false) }
    var miel by remember { mutableStateOf(false) }
    var hielo by remember { mutableStateOf(false) }

    // Contenedor vertical principal distribuido de arriba a abajo
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Fila superior: etiqueta y menú desplegable de selección de café
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = "Seleccion de café")
            Spacer(modifier = Modifier.width(8.dp))
            ExposedDropdownMenuBox(
                expanded = expandido,
                onExpandedChange = { expandido = !expandido },
                modifier = Modifier.weight(1f)
            ) {
                // Campo de solo lectura que muestra la opción seleccionada y el icono desplegable
                OutlinedTextField(
                    value = cafeSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                // Lista desplegable con las opciones de café
                ExposedDropdownMenu(
                    expanded = expandido,
                    onDismissRequest = { expandido = false }
                ) {
                    opcionesCafe.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(text = opcion) },
                            onClick = {
                                cafeSeleccionado = opcion
                                expandido = false
                            }
                        )
                    }
                }
            }
        }

        // Sección intermedia: casillas de verificación para extras del café
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = azucar, onCheckedChange = { azucar = !azucar })
                Text(text = "Azucar")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = miel, onCheckedChange = { miel = !miel })
                Text(text = "Miel")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = hielo, onCheckedChange = { hielo = !hielo })
                Text(text = "Hielo")
            }
        }

        // Fila inferior: entrada de importe, botón para añadir saldo y visualización del total
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            EntradaDinero(
                valor = entradaTexto,
                onValorChange = { entradaTexto = it },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            AnadirDinero(
                onClick = {
                    // Envía el texto al ViewModel para validar y sumar al saldo, luego limpia el campo
                    model.calcular(entradaTexto)
                    entradaTexto = ""
                }
            )
            Spacer(modifier = Modifier.width(12.dp))
            TotalDinero(total = totalDinero)
        }
    }
}

// Campo de texto para escribir la cantidad de dinero a introducir
@Composable
fun EntradaDinero(valor: String, onValorChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text("Cantidad") },
        singleLine = true,
        //keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

// Botón que dispara la acción de añadir saldo
@Composable
fun AnadirDinero(onClick: () -> Unit) {
    Button(onClick = onClick) {
        Text(text = "Añadir saldo")
    }
}

// Muestra el saldo total actual y registra un log de depuración
@Composable
fun TotalDinero(total: Double) {
    Text(text = "Total: $total")
    Log.d("total", "Total actual: $total")
}