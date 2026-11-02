package com.ebc.el_infierno

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PedidoRecibidoScreen(
    pedido: Pedido,
    onVerPedidos: () -> Unit,
    onHacerOtroPedido: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "¡Pedido recibido!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Gracias, ${pedido.nombreCliente}. Ya recibimos tu pedido.")

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pedido #${pedido.numero}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Tiempo estimado: 35–45 minutos")
                Text("Entrega en: ${pedido.direccion.alias} · ${pedido.direccion.zona}")
                Text(pedido.direccion.domicilio)
                Spacer(Modifier.height(4.dp))
                pedido.articulos.forEach { articulo ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "${articulo.cantidad} × ${articulo.producto.nombre}",
                            modifier = Modifier.weight(1f)
                        )
                        Text(formatoPrecio(articulo.subtotal))
                    }
                }
                Text(
                    "Total: ${formatoPrecio(pedido.total)}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text("Estado: recibido", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Button(onClick = onVerPedidos, modifier = Modifier.fillMaxWidth()) { Text("Ver mis pedidos") }
        OutlinedButton(onClick = onHacerOtroPedido, modifier = Modifier.fillMaxWidth()) { Text("Hacer otro pedido") }
    }
}

@Composable
fun PedidosScreen(pedidos: List<Pedido>, onIrAlMenu: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Mis pedidos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        if (pedidos.isEmpty()) {
            Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center) {
                Text("Todavía no tienes pedidos.")
                Spacer(Modifier.height(12.dp))
                Button(onClick = onIrAlMenu) { Text("Ir al menú") }
            }
        } else {
            Text("Los pedidos se conservan mientras la app está abierta.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items = pedidos, key = { it.numero }) { pedido ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("Pedido #${pedido.numero}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${pedido.articulos.sumOf { it.cantidad }} productos")
                            Text("${pedido.direccion.alias} · ${pedido.direccion.zona}")
                            Text("35–45 min · Recibido", color = MaterialTheme.colorScheme.primary)
                            Text(formatoPrecio(pedido.total), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
