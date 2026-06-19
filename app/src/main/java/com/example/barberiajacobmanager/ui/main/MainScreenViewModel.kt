package com.example.barberiajacobmanager.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barberiajacobmanager.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainScreenViewModel(
    private val repository: DataRepository,
    private val settingsManager: SettingsManager
) : ViewModel() {

    // Theme state
    val isDarkMode: StateFlow<Boolean> = settingsManager.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setDarkMode(enabled)
        }
    }

    // Flows
    val clientes = repository.getClientes().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val servicios = repository.getServicios().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val ventas = repository.getVentas().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val stockItems = repository.getStockItems().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val metas = repository.getMetas().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val registrosTiempo = repository.getRegistrosTiempo().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cronometro State
    val timerRunning = MutableStateFlow(false)
    val timerElapsedSeconds = MutableStateFlow(0L)
    val timerCliente = MutableStateFlow<Cliente?>(null)
    val timerServicio = MutableStateFlow<Servicio?>(null)
    
    private var timerJob: Job? = null

    fun startTimer(cliente: Cliente?, servicio: Servicio?) {
        timerCliente.value = cliente
        timerServicio.value = servicio
        timerRunning.value = true
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (timerRunning.value) {
                delay(1000)
                timerElapsedSeconds.value += 1
            }
        }
    }

    fun pauseTimer() {
        timerRunning.value = false
    }

    fun resumeTimer() {
        if (timerCliente.value != null && timerServicio.value != null) {
            timerRunning.value = true
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (timerRunning.value) {
                    delay(1000)
                    timerElapsedSeconds.value += 1
                }
            }
        }
    }

    fun stopAndSaveTimer() {
        val cli = timerCliente.value
        val ser = timerServicio.value
        val elapsed = timerElapsedSeconds.value
        
        if (cli != null && ser != null && elapsed > 0) {
            viewModelScope.launch {
                // Save RegistroTiempo
                repository.saveRegistroTiempo(
                    RegistroTiempo(
                        clienteId = cli.id,
                        servicioId = ser.id,
                        fecha = System.currentTimeMillis(),
                        tiempoSegundos = elapsed
                    )
                )
                // Also automatically create Venta as PENDING
                repository.saveVenta(
                    Venta(
                        clienteId = cli.id,
                        clienteNombre = cli.nombre,
                        servicioId = ser.id,
                        servicioNombre = ser.nombre,
                        fecha = System.currentTimeMillis(),
                        precio = ser.precio,
                        metodoPago = null,
                        estaPendiente = true,
                        duracionSegundos = elapsed
                    )
                )
                resetTimer()
            }
        }
    }

    fun resetTimer() {
        timerRunning.value = false
        timerJob?.cancel()
        timerJob = null
        timerElapsedSeconds.value = 0L
        timerCliente.value = null
        timerServicio.value = null
    }

    // Client operations
    fun addCliente(nombre: String, telefono: String?, observaciones: String?) {
        viewModelScope.launch {
            repository.saveCliente(
                Cliente(
                    nombre = nombre,
                    telefono = telefono,
                    observaciones = observaciones,
                    fechaUltimaVisita = null
                )
            )
        }
    }
    
    fun updateCliente(cliente: Cliente) {
        viewModelScope.launch {
            repository.saveCliente(cliente)
        }
    }

    fun deleteCliente(cliente: Cliente) {
        viewModelScope.launch {
            repository.deleteCliente(cliente)
        }
    }

    // Service operations
    fun addServicio(nombre: String, precio: Double, duracionEstimadaMinutos: Int) {
        viewModelScope.launch {
            repository.saveServicio(
                Servicio(
                    nombre = nombre,
                    precio = precio,
                    duracionEstimadaMinutos = duracionEstimadaMinutos
                )
            )
        }
    }

    fun updateServicio(servicio: Servicio) {
        viewModelScope.launch {
            repository.saveServicio(servicio)
        }
    }

    fun deleteServicio(servicio: Servicio) {
        viewModelScope.launch {
            repository.deleteServicio(servicio)
        }
    }

    // Ventas / Cobros operations
    fun addVenta(cliente: Cliente, servicio: Servicio, metodoPago: String?, estaPendiente: Boolean, duracionSegundos: Long?) {
        viewModelScope.launch {
            repository.saveVenta(
                Venta(
                    clienteId = cliente.id,
                    clienteNombre = cliente.nombre,
                    servicioId = servicio.id,
                    servicioNombre = servicio.nombre,
                    fecha = System.currentTimeMillis(),
                    precio = servicio.precio,
                    metodoPago = metodoPago,
                    estaPendiente = estaPendiente,
                    duracionSegundos = duracionSegundos
                )
            )
        }
    }

    fun cobrarVenta(venta: Venta, metodoPago: String) {
        viewModelScope.launch {
            repository.savePago(
                Pago(
                    ventaId = venta.id,
                    monto = venta.precio,
                    metodoPago = metodoPago,
                    fecha = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteVenta(venta: Venta) {
        viewModelScope.launch {
            repository.deleteVenta(venta)
        }
    }

    // Stock operations
    fun addStockItem(nombre: String, stockActual: Int, stockMinimo: Int) {
        viewModelScope.launch {
            repository.saveStock(
                Stock(
                    nombre = nombre,
                    stockActual = stockActual,
                    stockMinimo = stockMinimo
                )
            )
        }
    }

    fun updateStockItem(stock: Stock) {
        viewModelScope.launch {
            repository.saveStock(stock)
        }
    }

    fun deleteStockItem(stock: Stock) {
        viewModelScope.launch {
            repository.deleteStock(stock)
        }
    }

    fun registrarConsumo(stock: Stock, cantidad: Int) {
        viewModelScope.launch {
            repository.registrarMovimientoStock(stock.id, stock.nombre, cantidad, "CONSUMO")
        }
    }

    fun registrarIngreso(stock: Stock, cantidad: Int) {
        viewModelScope.launch {
            repository.registrarMovimientoStock(stock.id, stock.nombre, cantidad, "INGRESO")
        }
    }

    // Goals operations
    fun addMeta(descripcion: String, tipo: String, valorObjetivo: Double, fechaFin: Long) {
        viewModelScope.launch {
            repository.saveMeta(
                Meta(
                    descripcion = descripcion,
                    tipo = tipo,
                    valorObjetivo = valorObjetivo,
                    valorActual = 0.0,
                    fechaInicio = System.currentTimeMillis(),
                    fechaFin = fechaFin
                )
            )
        }
    }

    fun deleteMeta(meta: Meta) {
        viewModelScope.launch {
            repository.deleteMeta(meta)
        }
    }
}
