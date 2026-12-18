package com.ebc.el_infierno

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PedidoUiState(
    val cantidades: Map<Int, Int> = emptyMap(),
    val direccionesGuardadas: List<DireccionEntrega> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val pedidoActual: Pedido? = null,
    val guardandoPedido: Boolean = false,
    val mensajeOperacion: String? = null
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

class PedidoViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = InfiernoDatabase.obtener(application).pedidoDao()
    private val _uiState = MutableStateFlow(PedidoUiState())
    val uiState: StateFlow<PedidoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dao.direcciones()
                .catch { _uiState.update { it.copy(mensajeOperacion = "No se pudieron leer las direcciones.") } }
                .collect { direcciones ->
                    _uiState.update { it.copy(direccionesGuardadas = direcciones) }
                }
        }
        viewModelScope.launch {
            dao.pedidos()
                .catch { _uiState.update { it.copy(mensajeOperacion = "No se pudieron leer los pedidos.") } }
                .collect { pedidos ->
                    _uiState.update { it.copy(pedidos = pedidos.map { pedido -> pedido.aPedido() }) }
                }
        }
    }

    fun agregarProducto(producto: Producto) {
        _uiState.update { estado ->
            val cantidad = estado.cantidades[producto.id] ?: 0
            estado.copy(cantidades = estado.cantidades + (producto.id to cantidad + 1))
        }
    }

    fun restarProducto(producto: Producto) {
        _uiState.update { estado ->
            val cantidad = estado.cantidades[producto.id] ?: 0
            val nuevasCantidades = if (cantidad <= 1) {
                estado.cantidades - producto.id
            } else {
                estado.cantidades + (producto.id to cantidad - 1)
            }
            estado.copy(cantidades = nuevasCantidades)
        }
    }

    fun quitarProducto(producto: Producto) {
        _uiState.update { it.copy(cantidades = it.cantidades - producto.id) }
    }

    fun vaciarCarrito() {
        _uiState.update { it.copy(cantidades = emptyMap()) }
    }

    fun guardarDireccion(direccion: DireccionEntrega) {
        viewModelScope.launch {
            try {
                dao.guardarDireccion(direccion)
                _uiState.update { it.copy(mensajeOperacion = "Dirección guardada.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(mensajeOperacion = "No se pudo guardar la dirección.") }
            }
        }
    }

    fun confirmarPedido(
        nombre: String,
        telefono: String,
        direccion: DireccionEntrega,
        onConfirmado: () -> Unit
    ) {
        val estado = _uiState.value
        val articulos = estado.articulosCarrito
        if (articulos.isEmpty() || estado.guardandoPedido) return
        _uiState.update { it.copy(guardandoPedido = true, mensajeOperacion = null) }

        viewModelScope.launch {
            try {
                val numero = dao.guardarPedido(
                    PedidoEntidad(
                        nombreCliente = nombre,
                        telefono = telefono,
                        direccion = direccion,
                        total = estado.total
                    ),
                    articulos.map { articulo ->
                        ArticuloPedidoEntidad(
                            productoId = articulo.producto.id,
                            nombre = articulo.producto.nombre,
                            precio = articulo.producto.precio,
                            cantidad = articulo.cantidad
                        )
                    }
                )
                val pedido = Pedido(numero, nombre, telefono, direccion, articulos, estado.total)
                _uiState.update {
                    it.copy(
                        cantidades = emptyMap(),
                        pedidoActual = pedido,
                        guardandoPedido = false,
                        pedidos = listOf(pedido) + it.pedidos.filterNot { anterior -> anterior.numero == numero }
                    )
                }
                onConfirmado()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(guardandoPedido = false, mensajeOperacion = "No se pudo guardar el pedido. Intenta de nuevo.")
                }
            }
        }
    }
}
