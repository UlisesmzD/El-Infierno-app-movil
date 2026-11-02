package com.ebc.el_infierno

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val zonasDeEntrega = listOf("Tlalpan", "Coyoacán", "Benito Juárez")

@Composable
fun EntregaScreen(
    articulos: List<ArticuloCarrito>,
    total: Int,
    direccionesGuardadas: List<DireccionEntrega>,
    onGuardarDireccion: (DireccionEntrega) -> Unit,
    onConfirmar: (String, String, DireccionEntrega) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var alias by rememberSaveable { mutableStateOf("") }
    var domicilio by rememberSaveable { mutableStateOf("") }
    var zona by rememberSaveable { mutableStateOf(zonasDeEntrega.first()) }
    var mensaje by rememberSaveable { mutableStateOf("") }
    val telefonoValido = telefono.length == 10
    val formularioValido = nombre.isNotBlank() && telefonoValido &&
        alias.isNotBlank() && domicilio.isNotBlank() && articulos.isNotEmpty()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Datos de entrega", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Revisa tu pedido y dinos dónde lo llevamos.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (direccionesGuardadas.isNotEmpty()) {
            Text("Usar una dirección guardada", fontWeight = FontWeight.SemiBold)
            direccionesGuardadas.forEach { guardada ->
                OutlinedButton(
                    onClick = {
                        alias = guardada.alias
                        domicilio = guardada.domicilio
                        zona = guardada.zona
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("${guardada.alias} · ${guardada.zona}") }
            }
        }

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nombre de quien recibe") },
            singleLine = true
        )
        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it.filter(Char::isDigit).take(10) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Teléfono (10 dígitos)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )

        Text("Dirección", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = alias,
            onValueChange = { alias = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nombre corto, por ejemplo: Casa") },
            singleLine = true
        )
        OutlinedTextField(
            value = domicilio,
            onValueChange = { domicilio = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Calle, número y colonia") },
            minLines = 2
        )

        Text("Zona de cobertura", fontWeight = FontWeight.SemiBold)
        zonasDeEntrega.forEach { opcion ->
            FilterChip(selected = zona == opcion, onClick = { zona = opcion }, label = { Text(opcion) })
        }

        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.primary)
        OutlinedButton(
            onClick = {
                onGuardarDireccion(DireccionEntrega(alias.trim(), domicilio.trim(), zona))
                mensaje = "Dirección guardada para esta sesión."
            },
            enabled = alias.isNotBlank() && domicilio.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar dirección") }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Resumen del pedido", fontWeight = FontWeight.Bold)
                articulos.forEach { articulo ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "${articulo.cantidad} × ${articulo.producto.nombre}",
                            modifier = Modifier.weight(1f)
                        )
                        Text(formatoPrecio(articulo.subtotal))
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "Total: ${formatoPrecio(total)}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text("Entrega estimada: 35–45 minutos", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(
            onClick = {
                onConfirmar(nombre.trim(), telefono, DireccionEntrega(alias.trim(), domicilio.trim(), zona))
            },
            enabled = formularioValido,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Confirmar pedido") }
        if (telefono.isNotEmpty() && !telefonoValido) {
            Text("Escribe los 10 dígitos del teléfono.", color = MaterialTheme.colorScheme.error)
        }
    }
}
