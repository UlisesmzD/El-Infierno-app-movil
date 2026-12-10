package com.ebc.el_infierno

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PedidoUiState(
    val cantidades: Map<Int, Int> = emptyMap(),
    val direccionesGuardadas: List<DireccionEntrega> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val pedidoActual: Pedido? = null
) {
    val articulosCarrito: List<ArticuloCarrito>
        get() = CatalogoProductos.todos.mapNotNull { producto ->
            val cantidad = cantidades[producto.id] ?: 0
            if (cantidad > 0) ArticuloCarrito(producto, cantidad) else null
        }

    val unidadesEnCarrito: Int
        get() = cantidades.values.sum()

    val total: Int
        get() = articulosCarrito.sumOf { it.subtotal }
}

class PedidoViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PedidoUiState())
    val uiState: StateFlow<PedidoUiState> = _uiState.asStateFlow()

    fun agregarProducto(producto: Producto) {
        val estado = _uiState.value
        val cantidadActual = estado.cantidades[producto.id] ?: 0
        _uiState.value = estado.copy(
            cantidades = estado.cantidades + (producto.id to cantidadActual + 1)
        )
    }

    fun restarProducto(producto: Producto) {
        val estado = _uiState.value
        val cantidadActual = estado.cantidades[producto.id] ?: 0
        val nuevasCantidades = if (cantidadActual <= 1) {
            estado.cantidades - producto.id
        } else {
            estado.cantidades + (producto.id to cantidadActual - 1)
        }
        _uiState.value = estado.copy(cantidades = nuevasCantidades)
    }

    fun quitarProducto(producto: Producto) {
        val estado = _uiState.value
        _uiState.value = estado.copy(cantidades = estado.cantidades - producto.id)
    }

    fun vaciarCarrito() {
        _uiState.value = _uiState.value.copy(cantidades = emptyMap())
    }

    fun guardarDireccion(direccion: DireccionEntrega) {
        val estado = _uiState.value
        if (direccion !in estado.direccionesGuardadas) {
            _uiState.value = estado.copy(
                direccionesGuardadas = estado.direccionesGuardadas + direccion
            )
        }
    }

    fun confirmarPedido(
        nombre: String,
        telefono: String,
        direccion: DireccionEntrega
    ): Pedido? {
        val estado = _uiState.value
        val articulos = estado.articulosCarrito
        if (articulos.isEmpty()) return null

        val nuevoPedido = Pedido(
            numero = (estado.pedidos.maxOfOrNull { it.numero } ?: 0) + 1,
            nombreCliente = nombre,
            telefono = telefono,
            direccion = direccion,
            articulos = articulos,
            total = estado.total
        )
        val direcciones = if (direccion in estado.direccionesGuardadas) {
            estado.direccionesGuardadas
        } else {
            estado.direccionesGuardadas + direccion
        }

        _uiState.value = estado.copy(
            cantidades = emptyMap(),
            direccionesGuardadas = direcciones,
            pedidos = listOf(nuevoPedido) + estado.pedidos,
            pedidoActual = nuevoPedido
        )
        return nuevoPedido
    }
}
