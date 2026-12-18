package com.ebc.el_infierno

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class InfiernoDatabaseTest {
    @Test
    fun recuperaDireccionYPedidoAlReabrir() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val nombre = "prueba_${UUID.randomUUID()}.db"
        fun abrir() = Room.databaseBuilder(context, InfiernoDatabase::class.java, nombre).build()

        val direccion = DireccionEntrega("Casa", "Calle 123", "Tlalpan")
        try {
            val primera = abrir()
            try {
                primera.pedidoDao().guardarPedido(
                    PedidoEntidad(nombreCliente = "Ana", telefono = "1234567890", direccion = direccion, total = 130),
                    listOf(ArticuloPedidoEntidad(productoId = 1, nombre = "Smash burgers", precio = 130, cantidad = 1))
                )
            } finally {
                primera.close()
            }

            val segunda = abrir()
            try {
                val direcciones = segunda.pedidoDao().direcciones().first()
                val pedidos = segunda.pedidoDao().pedidos().first()
                assertEquals(direccion, direcciones.single())
                assertEquals(130, pedidos.single().pedido.total)
                assertEquals(1, pedidos.single().articulos.single().cantidad)
            } finally {
                segunda.close()
            }
        } finally {
            context.deleteDatabase(nombre)
        }
    }
}
