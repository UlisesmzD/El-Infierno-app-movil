package com.ebc.el_infierno

data class Producto(
    val id: Int,
    val nombre: String,
    val precio: Int,
    val imagenRes: Int
)

object CatalogoProductos {
    val todos = listOf(
        Producto(1, "Smash burgers", 130, R.drawable.smash_burguer),
        Producto(2, "Chili Hot dogs", 110, R.drawable.chili_hotdog),
        Producto(3, "Papas fritas", 95, R.drawable.papas_chili),
        Producto(4, "Cheesesteak", 160, R.drawable.cheese_steak),
        Producto(5, "Malteadas", 75, R.drawable.malteada)
    )
}

fun formatoPrecio(cantidad: Int): String = "\$${cantidad} MXN"
