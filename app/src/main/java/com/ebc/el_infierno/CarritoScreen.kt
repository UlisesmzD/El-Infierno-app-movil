package com.ebc.el_infierno

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CarritoScreen(
    articulos: List<ArticuloCarrito>,
    total: Int,
    onSumar: (Producto) -> Unit,
    onRestar: (Producto) -> Unit,
    onQuitar: (Producto) -> Unit,
    onVaciar: () -> Unit,
    onExplorarMenu: () -> Unit,
    onContinuar: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Mi carrito", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (articulos.isNotEmpty()) TextButton(onClick = onVaciar) { Text("Vaciar") }
        }

        if (articulos.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🍔", style = MaterialTheme.typography.displayMedium)
                Spacer(Modifier.height(12.dp))
                Text("Tu carrito está vacío", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Agrega algo rico desde el menú.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onExplorarMenu) { Text("Explorar menú") }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = articulos, key = { it.producto.id }) { articulo ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(articulo.producto.imagenRes),
                                contentDescription = articulo.producto.nombre,
                                modifier = Modifier.size(66.dp).clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(articulo.producto.nombre, fontWeight = FontWeight.Bold)
                                Text(formatoPrecio(articulo.subtotal), color = MaterialTheme.colorScheme.primary)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(
                                        onClick = { onRestar(articulo.producto) },
                                        modifier = Modifier.size(38.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) { Text("−") }
                                    Text("  ${articulo.cantidad}  ", fontWeight = FontWeight.Bold)
                                    OutlinedButton(
                                        onClick = { onSumar(articulo.producto) },
                                        modifier = Modifier.size(38.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) { Text("+") }
                                }
                            }
                            TextButton(onClick = { onQuitar(articulo.producto) }) { Text("Quitar") }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", style = MaterialTheme.typography.titleLarge)
                Text(
                    formatoPrecio(total),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(10.dp))
            Button(onClick = onContinuar, modifier = Modifier.fillMaxWidth()) {
                Text("Continuar con la entrega")
            }
        }
    }
}
