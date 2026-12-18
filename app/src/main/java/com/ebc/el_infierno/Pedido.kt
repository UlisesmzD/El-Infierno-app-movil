package com.ebc.el_infierno

import androidx.room.Entity

data class ArticuloCarrito(
    val producto: Producto,
    val cantidad: Int
) {
    val subtotal: Int
        get() = producto.precio * cantidad
}

@Entity(tableName = "direcciones", primaryKeys = ["alias", "domicilio", "zona"])
data class DireccionEntrega(
    val alias: String,
    val domicilio: String,
    val zona: String
)

data class Pedido(
    val numero: Int,
    val nombreCliente: String,
    val telefono: String,
    val direccion: DireccionEntrega,
    val articulos: List<ArticuloCarrito>,
    val total: Int
)
