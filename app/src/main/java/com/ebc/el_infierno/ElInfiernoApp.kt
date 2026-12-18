package com.ebc.el_infierno

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

private object Rutas {
    const val SPLASH = "splash"
    const val INICIO = "inicio"
    const val MENU = "menu"
    const val CARRITO = "carrito"
    const val ENTREGA = "entrega"
    const val CONFIRMACION = "confirmacion"
    const val PEDIDOS = "pedidos"
}

@Composable
fun ElInfiernoApp(pedidoViewModel: PedidoViewModel = viewModel()) {
    val navController = rememberNavController()
    val estado by pedidoViewModel.uiState.collectAsStateWithLifecycle()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route ?: Rutas.SPLASH
    val mostrarNavegacion = rutaActual != Rutas.SPLASH

    Scaffold(
        topBar = {
            if (mostrarNavegacion) {
                BarraSuperior(
                    cantidadEnCarrito = estado.unidadesEnCarrito,
                    onAbrirCarrito = { navegarASeccion(navController, Rutas.CARRITO) }
                )
            }
        },
        bottomBar = {
            if (mostrarNavegacion) {
                BarraNavegacion(
                    rutaActual = rutaActual,
                    cantidadEnCarrito = estado.unidadesEnCarrito,
                    onSeleccionar = { ruta -> navegarASeccion(navController, ruta) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rutas.SPLASH) {
                SplashScreen(
                    onTerminar = {
                        navController.navigate(Rutas.INICIO) {
                            popUpTo(Rutas.SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Rutas.INICIO) {
                InicioScreen(
                    pedidosRegistrados = estado.pedidos.size,
                    onVerMenu = { navegarASeccion(navController, Rutas.MENU) },
                    onVerPedidos = {
                        navController.navigate(Rutas.PEDIDOS) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Rutas.MENU) {
                MenuScreen(
                    productos = CatalogoProductos.todos,
                    cantidades = estado.cantidades,
                    cantidadEnCarrito = estado.unidadesEnCarrito,
                    onAgregar = pedidoViewModel::agregarProducto,
                    onRestar = pedidoViewModel::restarProducto
                )
            }

            composable(Rutas.CARRITO) {
                CarritoScreen(
                    articulos = estado.articulosCarrito,
                    total = estado.total,
                    onSumar = pedidoViewModel::agregarProducto,
                    onRestar = pedidoViewModel::restarProducto,
                    onQuitar = pedidoViewModel::quitarProducto,
                    onVaciar = pedidoViewModel::vaciarCarrito,
                    onExplorarMenu = { navegarASeccion(navController, Rutas.MENU) },
                    onContinuar = {
                        navController.navigate(Rutas.ENTREGA) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Rutas.ENTREGA) {
                EntregaScreen(
                    articulos = estado.articulosCarrito,
                    total = estado.total,
                    direccionesGuardadas = estado.direccionesGuardadas,
                    guardandoPedido = estado.guardandoPedido,
                    mensajeOperacion = estado.mensajeOperacion,
                    onGuardarDireccion = pedidoViewModel::guardarDireccion,
                    onConfirmar = { nombre, telefono, direccion ->
                        pedidoViewModel.confirmarPedido(nombre, telefono, direccion) {
                            navController.navigate(Rutas.CONFIRMACION) {
                                popUpTo(Rutas.ENTREGA) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(Rutas.CONFIRMACION) {
                val pedido = estado.pedidoActual
                if (pedido != null) {
                    NotificacionAlRecibirPedido(numeroPedido = pedido.numero)
                    PedidoRecibidoScreen(
                        pedido = pedido,
                        onVerPedidos = {
                            navController.navigate(Rutas.PEDIDOS) {
                                launchSingleTop = true
                            }
                        },
                        onHacerOtroPedido = {
                            navegarASeccion(navController, Rutas.MENU)
                        }
                    )
                } else {
                    InicioScreen(
                        pedidosRegistrados = estado.pedidos.size,
                        onVerMenu = { navegarASeccion(navController, Rutas.MENU) },
                        onVerPedidos = {
                            navController.navigate(Rutas.PEDIDOS) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            composable(Rutas.PEDIDOS) {
                PedidosScreen(
                    pedidos = estado.pedidos,
                    onIrAlMenu = { navegarASeccion(navController, Rutas.MENU) }
                )
            }
        }
    }
}

private fun navegarASeccion(navController: NavHostController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun BarraSuperior(cantidadEnCarrito: Int, onAbrirCarrito: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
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
    rutaActual: String,
    cantidadEnCarrito: Int,
    onSeleccionar: (String) -> Unit
) {
    val rutaSeleccionada = when (rutaActual) {
        Rutas.MENU -> Rutas.MENU
        Rutas.CARRITO, Rutas.ENTREGA, Rutas.CONFIRMACION -> Rutas.CARRITO
        else -> Rutas.INICIO
    }

    NavigationBar {
        NavigationBarItem(
            selected = rutaSeleccionada == Rutas.INICIO,
            onClick = { onSeleccionar(Rutas.INICIO) },
            icon = { Text("⌂", fontSize = 20.sp) },
            label = { Text("Inicio") }
        )
        NavigationBarItem(
            selected = rutaSeleccionada == Rutas.MENU,
            onClick = { onSeleccionar(Rutas.MENU) },
            icon = { Text("☰", fontSize = 20.sp) },
            label = { Text("Menú") }
        )
        NavigationBarItem(
            selected = rutaSeleccionada == Rutas.CARRITO,
            onClick = { onSeleccionar(Rutas.CARRITO) },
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
