package com.example.apppruebaentrega.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PedidoScreen() {
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var producto by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }

    var enviando by remember { mutableStateOf(false) }
    var intentoEnviar by remember { mutableStateOf(false) }
    var estadoMensaje by remember { mutableStateOf("Completa el formulario") }

    val scope = rememberCoroutineScope()

    val cantidadNumero = cantidad.toIntOrNull()

    val nombreError = when {
        nombre.isBlank() && intentoEnviar -> "El nombre es obligatorio"
        nombre.isNotBlank() && nombre.trim().length < 3 -> "Minimo 3 caracteres"
        else -> null
    }

    val telefonoError = when {
        telefono.isBlank() && intentoEnviar -> "El telefono es obligatorio"
        telefono.isNotBlank() && telefono.length < 8 -> "Minimo 8 digitos"
        else -> null
    }

    val direccionError = when {
        direccion.isBlank() && intentoEnviar -> "La direccion es obligatoria"
        else -> null
    }

    val productoError = when {
        producto.isBlank() && intentoEnviar -> "El producto es obligatorio"
        else -> null
    }

    val cantidadError = when {
        cantidad.isBlank() && intentoEnviar -> "La cantidad es obligatoria"
        cantidad.isNotBlank() && cantidadNumero == null -> "Solo numeros"
        cantidadNumero != null && cantidadNumero <= 0 -> "Debe ser mayor que 0"
        else -> null
    }

    val formularioValido =
        nombre.trim().length >= 3 &&
                telefono.length >= 8 &&
                direccion.isNotBlank() &&
                producto.isNotBlank() &&
                cantidadNumero != null &&
                cantidadNumero > 0

    fun limpiarFormulario() {
        nombre = ""
        telefono = ""
        direccion = ""
        producto = ""
        cantidad = ""
        notas = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "FORMULARIO DE PEDIDO",
            style = MaterialTheme.typography.headlineSmall
        )

        CampoFormulario(
            valor = nombre,
            onValorChange = { nombre = it },
            label = "Nombre del cliente",
            errorMensaje = nombreError
        )

        CampoFormulario(
            valor = telefono,
            onValorChange = { nuevo ->
                telefono = nuevo.filter { it.isDigit() }
            },
            label = "Telefono",
            errorMensaje = telefonoError,
            keyboardType = KeyboardType.Number
        )

        CampoFormulario(
            valor = direccion,
            onValorChange = { direccion = it },
            label = "Direccion",
            errorMensaje = direccionError
        )

        CampoFormulario(
            valor = producto,
            onValorChange = { producto = it },
            label = "Producto",
            errorMensaje = productoError
        )

        CampoFormulario(
            valor = cantidad,
            onValorChange = { nuevo ->
                cantidad = nuevo.filter { it.isDigit() }
            },
            label = "Cantidad",
            errorMensaje = cantidadError,
            keyboardType = KeyboardType.Number
        )

        CampoFormulario(
            valor = notas,
            onValorChange = { notas = it },
            label = "Notas adicionales",
            errorMensaje = null,
            minLines = 3
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    intentoEnviar = true

                    scope.launch {
                        enviando = true
                        estadoMensaje = "Enviando pedido..."
                        delay(2000)

                        enviando = false
                        estadoMensaje = "Pedido enviado correctamente"

                        limpiarFormulario()
                        intentoEnviar = false
                    }
                },
                enabled = formularioValido && !enviando,
                modifier = Modifier.weight(1f)
            ) {
                Text("Enviar")
            }

            OutlinedButton(
                onClick = {
                    limpiarFormulario()
                    intentoEnviar = false
                    estadoMensaje = "Formulario limpio"
                },
                enabled = !enviando,
                modifier = Modifier.weight(1f)
            ) {
                Text("Limpiar")
            }
        }

        if (enviando) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
                Text("Procesando pedido...")
            }
        }

        Text(
            text = estadoMensaje,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun CampoFormulario(
    valor: String,
    onValorChange: (String) -> Unit,
    label: String,
    errorMensaje: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(label) },
        isError = errorMensaje != null,
        supportingText = {
            if (errorMensaje != null) {
                Text(errorMensaje)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = minLines == 1,
        minLines = minLines,
        modifier = Modifier.fillMaxWidth()
    )
}