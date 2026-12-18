package com.ebc.el_infierno

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "pedidos")
data class PedidoEntidad(
    @PrimaryKey(autoGenerate = true) val numero: Int = 0,
    val nombreCliente: String,
    val telefono: String,
    @Embedded(prefix = "direccion_") val direccion: DireccionEntrega,
    val total: Int
)

@Entity(
    tableName = "articulos_pedido",
    primaryKeys = ["pedidoNumero", "productoId"],
    foreignKeys = [
        ForeignKey(
            entity = PedidoEntidad::class,
            parentColumns = ["numero"],
            childColumns = ["pedidoNumero"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ArticuloPedidoEntidad(
    val pedidoNumero: Int = 0,
    val productoId: Int,
    val nombre: String,
    val precio: Int,
    val cantidad: Int
)

data class PedidoConArticulos(
    @Embedded val pedido: PedidoEntidad,
    @Relation(parentColumn = "numero", entityColumn = "pedidoNumero")
    val articulos: List<ArticuloPedidoEntidad>
) {
    fun aPedido(): Pedido = Pedido(
        numero = pedido.numero,
        nombreCliente = pedido.nombreCliente,
        telefono = pedido.telefono,
        direccion = pedido.direccion,
        total = pedido.total,
        articulos = articulos.map { articulo ->
            val imagen = CatalogoProductos.todos.find { it.id == articulo.productoId }?.imagenRes
                ?: R.drawable.icono
            ArticuloCarrito(
                Producto(articulo.productoId, articulo.nombre, articulo.precio, imagen),
                articulo.cantidad
            )
        }
    )
}

@Dao
abstract class PedidoDao {
    @Query("SELECT * FROM direcciones ORDER BY alias")
    abstract fun direcciones(): Flow<List<DireccionEntrega>>

    @Transaction
    @Query("SELECT * FROM pedidos ORDER BY numero DESC")
    abstract fun pedidos(): Flow<List<PedidoConArticulos>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun guardarDireccion(direccion: DireccionEntrega)

    @Insert
    abstract suspend fun insertarPedido(pedido: PedidoEntidad): Long

    @Insert
    abstract suspend fun insertarArticulos(articulos: List<ArticuloPedidoEntidad>)

    @Transaction
    open suspend fun guardarPedido(
        pedido: PedidoEntidad,
        articulos: List<ArticuloPedidoEntidad>
    ): Int {
        guardarDireccion(pedido.direccion)
        val numero = insertarPedido(pedido).toInt()
        insertarArticulos(articulos.map { it.copy(pedidoNumero = numero) })
        return numero
    }
}

@Database(
    entities = [DireccionEntrega::class, PedidoEntidad::class, ArticuloPedidoEntidad::class],
    version = 1,
    exportSchema = false
)
abstract class InfiernoDatabase : RoomDatabase() {
    abstract fun pedidoDao(): PedidoDao

    companion object {
        @Volatile private var instancia: InfiernoDatabase? = null

        fun obtener(context: Context): InfiernoDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    InfiernoDatabase::class.java,
                    "el_infierno.db"
                ).build().also { instancia = it }
            }
    }
}
