package com.ebc.el_infierno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ebc.el_infierno.ui.theme.ElInfiernoTheme

private enum class Pantalla {
    INICIO, MENU, CARRITO, ENTREGA, CONFIRMACION, PEDIDOS
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val carrito = remember { mutableStateMapOf<Int, Int>() }
            val direcciones = remember { mutableStateListOf<DireccionEntrega>() }
            val pedidos = remember { mutableStateListOf<Pedido>() }

            var pantalla by rememberSaveable { mutableStateOf(Pantalla.INICIO) }
            var pedidoActual by remember { mutableStateOf<Pedido?>(null) }

            val articulos = CatalogoProductos.todos.mapNotNull { producto ->
                val cantidad = carrito[producto.id] ?: 0
                if (cantidad > 0) ArticuloCarrito(producto, cantidad) else null
            }
            val unidadesEnCarrito = carrito.values.sum()
            val total = articulos.sumOf { it.subtotal }

            val confirmarPedido: (String, String, DireccionEntrega) -> Unit =
                { nombre, telefono, direccion ->
                    val numeroPedido = (pedidos.maxOfOrNull { it.numero } ?: 0) + 1
                    val nuevoPedido = Pedido(
                        numero = numeroPedido,
                        nombreCliente = nombre,
                        telefono = telefono,
                        direccion = direccion,
                        articulos = articulos.toList(),
                        total = total
                    )

                    if (direcciones.none { it == direccion }) {
                        direcciones.add(direccion)
                    }
                    pedidos.add(0, nuevoPedido)
                    pedidoActual = nuevoPedido
                    carrito.clear()
                    pantalla = Pantalla.CONFIRMACION
                }

            ElInfiernoTheme {
                Scaffold(
                    topBar = {
                        BarraSuperior(
                            cantidadEnCarrito = unidadesEnCarrito,
                            onAbrirCarrito = { pantalla = Pantalla.CARRITO }
                        )
                    },
                    bottomBar = {
                        BarraNavegacion(
                            pantallaActual = pantalla,
                            cantidadEnCarrito = unidadesEnCarrito,
                            onSeleccionar = { pantalla = it }
                        )
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        when (pantalla) {
                            Pantalla.INICIO -> InicioScreen(
                                pedidosRegistrados = pedidos.size,
                                onVerMenu = { pantalla = Pantalla.MENU },
                                onVerPedidos = { pantalla = Pantalla.PEDIDOS }
                            )

                            Pantalla.MENU -> MenuScreen(
                                productos = CatalogoProductos.todos,
                                cantidadEnCarrito = unidadesEnCarrito,
                                onAgregar = { producto ->
                                    carrito[producto.id] =
                                        (carrito[producto.id] ?: 0) + 1
                                }
                            )

                            Pantalla.CARRITO -> CarritoScreen(
                                articulos = articulos,
                                total = total,
                                onSumar = { producto ->
                                    carrito[producto.id] =
                                        (carrito[producto.id] ?: 0) + 1
                                },
                                onRestar = { producto ->
                                    val cantidad = carrito[producto.id] ?: 0
                                    if (cantidad <= 1) {
                                        carrito.remove(producto.id)
                                    } else {
                                        carrito[producto.id] = cantidad - 1
                                    }
                                },
                                onQuitar = { producto ->
                                    carrito.remove(producto.id)
                                },
                                onVaciar = { carrito.clear() },
                                onExplorarMenu = { pantalla = Pantalla.MENU },
                                onContinuar = {
                                    pantalla = Pantalla.ENTREGA
                                }
                            )

                            Pantalla.ENTREGA -> EntregaScreen(
                                articulos = articulos,
                                total = total,
                                direccionesGuardadas = direcciones,
                                onGuardarDireccion = { direccion ->
                                    if (direcciones.none { it == direccion }) {
                                        direcciones.add(direccion)
                                    }
                                },
                                onConfirmar = confirmarPedido
                            )

                            Pantalla.CONFIRMACION -> {
                                val pedido = pedidoActual
                                if (pedido != null) {
                                    PedidoRecibidoScreen(
                                        pedido = pedido,
                                        onVerPedidos = {
                                            pantalla = Pantalla.PEDIDOS
                                        },
                                        onHacerOtroPedido = {
                                            pantalla = Pantalla.MENU
                                        }
                                    )
                                }
                            }

                            Pantalla.PEDIDOS -> PedidosScreen(
                                pedidos = pedidos,
                                onIrAlMenu = { pantalla = Pantalla.MENU }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarraSuperior(
    cantidadEnCarrito: Int,
    onAbrirCarrito: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.icono),
                contentDescription = "Logotipo El Infierno",
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.size(10.dp))

            Column {
                Text(
                    text = "EL INFIERNO",
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "DARK KITCHEN",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            TextButton(onClick = onAbrirCarrito) {
                Text(text = "Carrito · $cantidadEnCarrito")
            }
        }
    }
}

@Composable
private fun BarraNavegacion(
    pantallaActual: Pantalla,
    cantidadEnCarrito: Int,
    onSeleccionar: (Pantalla) -> Unit
) {
    val pestanaActual = when (pantallaActual) {
        Pantalla.MENU -> Pantalla.MENU
        Pantalla.CARRITO, Pantalla.ENTREGA, Pantalla.CONFIRMACION -> Pantalla.CARRITO
        else -> Pantalla.INICIO
    }

    NavigationBar {
        NavigationBarItem(
            selected = pestanaActual == Pantalla.INICIO,
            onClick = { onSeleccionar(Pantalla.INICIO) },
            icon = { Text("⌂", fontSize = 20.sp) },
            label = { Text("Inicio") }
        )
        NavigationBarItem(
            selected = pestanaActual == Pantalla.MENU,
            onClick = { onSeleccionar(Pantalla.MENU) },
            icon = { Text("☰", fontSize = 20.sp) },
            label = { Text("Menú") }
        )
        NavigationBarItem(
            selected = pestanaActual == Pantalla.CARRITO,
            onClick = { onSeleccionar(Pantalla.CARRITO) },
            icon = {
                Text(
                    text = if (cantidadEnCarrito > 0) "🛒 $cantidadEnCarrito" else "🛒",
                    fontSize = 17.sp
                )
            },
            label = { Text("Carrito") }
        )
    }
}
