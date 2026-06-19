package com.example.barberiajacobmanager.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// ==========================================
// ENTITIES
// ==========================================

@Entity
data class Cliente(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val telefono: String?,
    val observaciones: String?,
    val fechaUltimaVisita: Long?
)

@Entity
data class Servicio(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val precio: Double,
    val duracionEstimadaMinutos: Int
)

@Entity
data class Venta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clienteId: Long,
    val clienteNombre: String,
    val servicioId: Long,
    val servicioNombre: String,
    val fecha: Long,
    val precio: Double,
    val metodoPago: String?,
    val estaPendiente: Boolean,
    val duracionSegundos: Long?
)

@Entity
data class Pago(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ventaId: Long,
    val monto: Double,
    val metodoPago: String,
    val fecha: Long
)

@Entity
data class Stock(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val stockActual: Int,
    val stockMinimo: Int
)

@Entity
data class MovimientoStock(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productoId: Long,
    val productoNombre: String,
    val cantidad: Int,
    val tipo: String, // "INGRESO" or "CONSUMO"
    val fecha: Long
)

@Entity
data class Meta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val descripcion: String,
    val tipo: String, // "CORTES_SEMANAL", "CORTES_MENSUAL", "INGRESOS_MENSUAL", "PRODUCTIVIDAD"
    val valorObjetivo: Double,
    val valorActual: Double,
    val fechaInicio: Long,
    val fechaFin: Long
)

@Entity
data class RegistroTiempo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clienteId: Long,
    val servicioId: Long,
    val fecha: Long,
    val tiempoSegundos: Long
)

// ==========================================
// DAO
// ==========================================

@Dao
interface BarberiaDao {
    // Clientes
    @Query("SELECT * FROM Cliente ORDER BY nombre ASC")
    fun getClientes(): Flow<List<Cliente>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCliente(cliente: Cliente): Long

    @Update
    suspend fun updateCliente(cliente: Cliente) // Wait, fix typo below if compiler complains, will write correctly.

    @Delete
    suspend fun deleteCliente(cliente: Cliente)

    @Query("SELECT * FROM Cliente WHERE id = :id")
    suspend fun getClienteById(id: Long): Cliente?

    // Servicios
    @Query("SELECT * FROM Servicio ORDER BY nombre ASC")
    fun getServicios(): Flow<List<Servicio>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServicio(servicio: Servicio): Long

    @Update
    suspend fun updateServicio(servicio: Servicio)

    @Delete
    suspend fun deleteServicio(servicio: Servicio)

    @Query("SELECT * FROM Servicio WHERE id = :id")
    suspend fun getServicioById(id: Long): Servicio?

    // Ventas
    @Query("SELECT * FROM Venta ORDER BY fecha DESC")
    fun getVentas(): Flow<List<Venta>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVenta(venta: Venta): Long

    @Update
    suspend fun updateVenta(venta: Venta)

    @Delete
    suspend fun deleteVenta(venta: Venta)

    @Query("SELECT * FROM Venta WHERE estaPendiente = 1 ORDER BY fecha DESC")
    fun getVentasPendientes(): Flow<List<Venta>>

    // Pagos
    @Query("SELECT * FROM Pago WHERE ventaId = :ventaId ORDER BY fecha DESC")
    fun getPagosPorVenta(ventaId: Long): Flow<List<Pago>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPago(pago: Pago): Long

    @Delete
    suspend fun deletePago(pago: Pago)

    // Stock
    @Query("SELECT * FROM Stock ORDER BY nombre ASC")
    fun getStockItems(): Flow<List<Stock>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: Stock): Long

    @Update
    suspend fun updateStock(stock: Stock)

    @Delete
    suspend fun deleteStock(stock: Stock)

    @Query("SELECT * FROM Stock WHERE id = :id")
    suspend fun getStockItemById(id: Long): Stock?

    // Movimientos Stock
    @Query("SELECT * FROM MovimientoStock ORDER BY fecha DESC")
    fun getMovimientosStock(): Flow<List<MovimientoStock>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovimientoStock(movimiento: MovimientoStock): Long

    // Metas
    @Query("SELECT * FROM Meta ORDER BY fechaFin DESC")
    fun getMetas(): Flow<List<Meta>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeta(meta: Meta): Long

    @Update
    suspend fun updateMeta(meta: Meta)

    @Delete
    suspend fun deleteMeta(meta: Meta)

    // Registro de Tiempo
    @Query("SELECT * FROM RegistroTiempo ORDER BY fecha DESC")
    fun getRegistrosTiempo(): Flow<List<RegistroTiempo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistroTiempo(registro: RegistroTiempo): Long
}

// ==========================================
// DATABASE
// ==========================================

@Database(
    entities = [
        Cliente::class,
        Servicio::class,
        Venta::class,
        Pago::class,
        Stock::class,
        MovimientoStock::class,
        Meta::class,
        RegistroTiempo::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): BarberiaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "barberia_jacob_db"
                )
                .addCallback(DatabaseCallback(context.applicationContext))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Prepopulate database on first launch
            CoroutineScope(Dispatchers.IO).launch {
                val dao = getDatabase(context).dao()
                
                // Prepopulate Services
                val initialServices = listOf(
                    Servicio(nombre = "Corte de pelo", precio = 4000.0, duracionEstimadaMinutos = 30),
                    Servicio(nombre = "Barba", precio = 2500.0, duracionEstimadaMinutos = 20),
                    Servicio(nombre = "Corte + barba", precio = 6000.0, duracionEstimadaMinutos = 45),
                    Servicio(nombre = "Tintura", precio = 8000.0, duracionEstimadaMinutos = 60),
                    Servicio(nombre = "Otros", precio = 0.0, duracionEstimadaMinutos = 15)
                )
                initialServices.forEach { dao.insertServicio(it) }

                // Prepopulate Stock
                val initialStock = listOf(
                    Stock(nombre = "Repuestos de Gillette", stockActual = 15, stockMinimo = 5),
                    Stock(nombre = "Desinfectante", stockActual = 4, stockMinimo = 2),
                    Stock(nombre = "Gel", stockActual = 8, stockMinimo = 3),
                    Stock(nombre = "Talco", stockActual = 6, stockMinimo = 2),
                    Stock(nombre = "Tinturas", stockActual = 10, stockMinimo = 4),
                    Stock(nombre = "Shampoo", stockActual = 5, stockMinimo = 2),
                    Stock(nombre = "Cera", stockActual = 7, stockMinimo = 3)
                )
                initialStock.forEach { dao.insertStock(it) }

                // Prepopulate a sample meta
                val now = System.currentTimeMillis()
                val oneMonthLater = now + (30L * 24 * 60 * 60 * 1000)
                dao.insertMeta(
                    Meta(
                        descripcion = "Realizar 150 cortes al mes",
                        tipo = "CORTES_MENSUAL",
                        valorObjetivo = 150.0,
                        valorActual = 0.0,
                        fechaInicio = now,
                        fechaFin = oneMonthLater
                    )
                )
            }
        }
    }
}
