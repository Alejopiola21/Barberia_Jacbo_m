package com.example.barberiajacobmanager.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.firstOrNull

interface DataRepository {
    fun getClientes(): Flow<List<Cliente>>
    suspend fun saveCliente(cliente: Cliente): Long
    suspend fun deleteCliente(cliente: Cliente)
    
    fun getServicios(): Flow<List<Servicio>>
    suspend fun saveServicio(servicio: Servicio): Long
    suspend fun deleteServicio(servicio: Servicio)
    
    fun getVentas(): Flow<List<Venta>>
    fun getVentasPendientes(): Flow<List<Venta>>
    suspend fun saveVenta(venta: Venta): Long
    suspend fun deleteVenta(venta: Venta)
    
    fun getPagosPorVenta(ventaId: Long): Flow<List<Pago>>
    suspend fun savePago(pago: Pago): Long
    
    fun getStockItems(): Flow<List<Stock>>
    suspend fun saveStock(stock: Stock): Long
    suspend fun deleteStock(stock: Stock)
    suspend fun registrarMovimientoStock(productoId: Long, productoNombre: String, cantidad: Int, tipo: String): Long
    fun getMovimientosStock(): Flow<List<MovimientoStock>>
    
    fun getMetas(): Flow<List<Meta>>
    suspend fun saveMeta(meta: Meta): Long
    suspend fun deleteMeta(meta: Meta)
    suspend fun updateMetaProgreso(metaId: Long, nuevoValorActual: Double)
    
    fun getRegistrosTiempo(): Flow<List<RegistroTiempo>>
    suspend fun saveRegistroTiempo(registro: RegistroTiempo): Long
}

class DefaultDataRepository(private val dao: BarberiaDao) : DataRepository {

    override fun getClientes(): Flow<List<Cliente>> = dao.getClientes()

    override suspend fun saveCliente(cliente: Cliente): Long {
        return dao.insertCliente(cliente)
    }

    override suspend fun deleteCliente(cliente: Cliente) {
        dao.deleteCliente(cliente)
    }

    override fun getServicios(): Flow<List<Servicio>> = dao.getServicios()

    override suspend fun saveServicio(servicio: Servicio): Long {
        return dao.insertServicio(servicio)
    }

    override suspend fun deleteServicio(servicio: Servicio) {
        dao.deleteServicio(servicio)
    }

    override fun getVentas(): Flow<List<Venta>> = dao.getVentas()

    override fun getVentasPendientes(): Flow<List<Venta>> = dao.getVentasPendientes()

    override suspend fun saveVenta(venta: Venta): Long {
        val id = dao.insertVenta(venta)
        
        // Auto update last visit date for customer
        val client = dao.getClienteById(venta.clienteId)
        if (client != null) {
            dao.insertCliente(client.copy(fechaUltimaVisita = venta.fecha))
        }

        // Auto update metas related to cuts count or income
        val activeMetas = dao.getMetas().firstOrNull()
        activeMetas?.forEach { meta ->
            if (venta.fecha in meta.fechaInicio..meta.fechaFin) {
                when (meta.tipo) {
                    "CORTES_SEMANAL", "CORTES_MENSUAL" -> {
                        dao.updateMeta(meta.copy(valorActual = meta.valorActual + 1))
                    }
                    "INGRESOS_MENSUAL" -> {
                        if (!venta.estaPendiente) {
                            dao.updateMeta(meta.copy(valorActual = meta.valorActual + venta.precio))
                        }
                    }
                }
            }
        }

        return id
    }

    override suspend fun deleteVenta(venta: Venta) {
        dao.deleteVenta(venta)
    }

    override fun getPagosPorVenta(ventaId: Long): Flow<List<Pago>> = dao.getPagosPorVenta(ventaId)

    override suspend fun savePago(pago: Pago): Long {
        val id = dao.insertPago(pago)
        
        // Verify if total payment matches/exceeds sale price to mark it as paid
        val pagos = dao.getPagosPorVenta(pago.ventaId).firstOrNull() ?: emptyList()
        val totalPagado = pagos.sumOf { it.monto }
        val ventas = dao.getVentas().firstOrNull() ?: emptyList()
        val venta = ventas.find { it.id == pago.ventaId }
        
        if (venta != null && totalPagado >= venta.precio) {
            dao.insertVenta(venta.copy(estaPendiente = false, metodoPago = pago.metodoPago))
            
            // Auto update income metas since it is now paid
            val activeMetas = dao.getMetas().firstOrNull()
            activeMetas?.forEach { meta ->
                if (venta.fecha in meta.fechaInicio..meta.fechaFin && meta.tipo == "INGRESOS_MENSUAL") {
                    dao.updateMeta(meta.copy(valorActual = meta.valorActual + venta.precio))
                }
            }
        }
        
        return id
    }

    override fun getStockItems(): Flow<List<Stock>> = dao.getStockItems()

    override suspend fun saveStock(stock: Stock): Long {
        return dao.insertStock(stock)
    }

    override suspend fun deleteStock(stock: Stock) {
        dao.deleteStock(stock)
    }

    override suspend fun registrarMovimientoStock(
        productoId: Long,
        productoNombre: String,
        cantidad: Int,
        tipo: String
    ): Long {
        val now = System.currentTimeMillis()
        val movimientoId = dao.insertMovimientoStock(
            MovimientoStock(
                productoId = productoId,
                productoNombre = productoNombre,
                cantidad = cantidad,
                tipo = tipo,
                fecha = now
            )
        )

        // Adjust actual stock
        val item = dao.getStockItemById(productoId)
        if (item != null) {
            val nuevoStock = if (tipo == "INGRESO") {
                item.stockActual + cantidad
            } else {
                maxOf(0, item.stockActual - cantidad)
            }
            dao.insertStock(item.copy(stockActual = nuevoStock))
        }

        return movimientoId
    }

    override fun getMovimientosStock(): Flow<List<MovimientoStock>> = dao.getMovimientosStock()

    override fun getMetas(): Flow<List<Meta>> = dao.getMetas()

    override suspend fun saveMeta(meta: Meta): Long {
        return dao.insertMeta(meta)
    }

    override suspend fun deleteMeta(meta: Meta) {
        dao.deleteMeta(meta)
    }

    override suspend fun updateMetaProgreso(metaId: Long, nuevoValorActual: Double) {
        val metas = dao.getMetas().firstOrNull() ?: emptyList()
        val meta = metas.find { it.id == metaId }
        if (meta != null) {
            dao.insertMeta(meta.copy(valorActual = nuevoValorActual))
        }
    }

    override fun getRegistrosTiempo(): Flow<List<RegistroTiempo>> = dao.getRegistrosTiempo()

    override suspend fun saveRegistroTiempo(registro: RegistroTiempo): Long {
        val id = dao.insertRegistroTiempo(registro)
        
        // Auto update metas related to productivity
        val activeMetas = dao.getMetas().firstOrNull()
        activeMetas?.forEach { meta ->
            if (meta.tipo == "PRODUCTIVIDAD") {
                // Calculate new running average for all time records
                val records = dao.getRegistrosTiempo().firstOrNull() ?: emptyList()
                if (records.isNotEmpty()) {
                    val promMinutos = records.map { it.tiempoSegundos }.average() / 60.0
                    dao.insertMeta(meta.copy(valorActual = promMinutos))
                }
            }
        }
        
        return id
    }
}
