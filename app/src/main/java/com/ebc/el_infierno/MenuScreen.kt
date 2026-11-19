package com.ebc.el_infierno

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ebc.el_infierno.ui.theme.ElInfiernoTheme

@Composable
fun MenuScreen(
    productos: List<Producto>,
    cantidades: Map<Int, Int>,
    cantidadEnCarrito: Int,
    onAgregar: (Producto) -> Unit,
    onRestar: (Producto) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            "Nuestro menú",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Hamburguesas y antojos preparados al carbón.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Text("Entrega aproximada: 35–45 min", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
        Text("En el carrito: $cantidadEnCarrito", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
        Spacer(Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(items = productos, key = { it.id }) { producto ->
                val cantidad = cantidades[producto.id] ?: 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = producto.imagenRes),
                            contentDescription = producto.nombre,
                            modifier = Modifier.size(82.dp).clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(producto.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(5.dp))
                            Text(formatoPrecio(producto.precio), color = MaterialTheme.colorScheme.primary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onRestar(producto) },
                                enabled = cantidad > 0
                            ) {
                                Text("−", fontSize = 22.sp)
                            }
                            Text(
                                text = cantidad.toString(),
                                modifier = Modifier.size(24.dp),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { onAgregar(producto) }) {
                                Text("+", fontSize = 22.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Menú de El Infierno", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MenuScreenPreview() {
    val cantidades = remember { mutableStateMapOf<Int, Int>() }
    ElInfiernoTheme {
        MenuScreen(
            productos = CatalogoProductos.todos,
            cantidades = cantidades,
            cantidadEnCarrito = cantidades.values.sum(),
            onAgregar = { producto ->
                cantidades[producto.id] = (cantidades[producto.id] ?: 0) + 1
            },
            onRestar = { producto ->
                val cantidad = cantidades[producto.id] ?: 0
                if (cantidad <= 1) cantidades.remove(producto.id)
                else cantidades[producto.id] = cantidad - 1
            }
        )
    }
}
