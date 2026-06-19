package com.example.barberiajacobmanager.ui.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.barberiajacobmanager.R
import com.example.barberiajacobmanager.data.*
import com.example.barberiajacobmanager.ui.utils.Exporter
import java.text.SimpleDateFormat
import java.util.*

enum class ActiveTab {
    Dashboard,
    Clientes,
    Finanzas,
    Stock,
    Estadisticas
}

@Composable
fun MainScreen(
    repository: DataRepository,
    settingsManager: SettingsManager,
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MainScreenViewModel = viewModel { MainScreenViewModel(repository, settingsManager) }
) {
    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    
    // Override Theme locally to support custom dark/light colors
    val primaryColor = Color(0xFFD32F2F) // Red
    val backgroundColor = if (isDark) Color(0xFF121212) else Color(0xFFF8F9FA)
    val cardColor = if (isDark) Color(0xFF1E1E1E) else Color(0xFFFFFFFF)
    val textColor = if (isDark) Color.White else Color(0xFF212529)
    val subTextColor = if (isDark) Color(0xFFB0B0B0) else Color(0xFF6C757D)
    val dividerColor = if (isDark) Color(0xFF2C2C2C) else Color(0xFFE9ECEF)

    var currentTab by remember { mutableStateOf(ActiveTab.Dashboard) }

    val clients by viewModel.clientes.collectAsStateWithLifecycle()
    val services by viewModel.servicios.collectAsStateWithLifecycle()
    val sales by viewModel.ventas.collectAsStateWithLifecycle()
    val stockItems by viewModel.stockItems.collectAsStateWithLifecycle()
    val goals by viewModel.metas.collectAsStateWithLifecycle()
    val timeRecords by viewModel.registrosTiempo.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize().background(backgroundColor),
        topBar = {
            TopAppBarCustom(
                isDark = isDark,
                onToggleTheme = { viewModel.toggleDarkMode(!isDark) },
                primaryColor = primaryColor,
                textColor = textColor,
                cardColor = cardColor
            )
        },
        bottomBar = {
            BottomNavigationBarCustom(
                currentTab = currentTab,
                onTabSelect = { currentTab = it },
                primaryColor = primaryColor,
                textColor = textColor,
                cardColor = cardColor,
                isDark = isDark
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(backgroundColor)
        ) {
            when (currentTab) {
                ActiveTab.Dashboard -> DashboardTab(
                    sales = sales,
                    stockItems = stockItems,
                    goals = goals,
                    timeRecords = timeRecords,
                    clients = clients,
                    services = services,
                    viewModel = viewModel,
                    cardColor = cardColor,
                    textColor = textColor,
                    subTextColor = subTextColor,
                    primaryColor = primaryColor,
                    dividerColor = dividerColor
                )
                ActiveTab.Clientes -> ClientesTab(
                    clients = clients,
                    sales = sales,
                    services = services,
                    viewModel = viewModel,
                    cardColor = cardColor,
                    textColor = textColor,
                    subTextColor = subTextColor,
                    primaryColor = primaryColor,
                    dividerColor = dividerColor
                )
                ActiveTab.Finanzas -> FinanzasTab(
                    sales = sales,
                    clients = clients,
                    stockItems = stockItems,
                    services = services,
                    viewModel = viewModel,
                    cardColor = cardColor,
                    textColor = textColor,
                    subTextColor = subTextColor,
                    primaryColor = primaryColor,
                    dividerColor = dividerColor
                )
                ActiveTab.Stock -> StockTab(
                    stockItems = stockItems,
                    viewModel = viewModel,
                    cardColor = cardColor,
                    textColor = textColor,
                    subTextColor = subTextColor,
                    primaryColor = primaryColor,
                    dividerColor = dividerColor
                )
                ActiveTab.Estadisticas -> EstadisticasTab(
                    sales = sales,
                    services = services,
                    timeRecords = timeRecords,
                    clients = clients,
                    viewModel = viewModel,
                    isDark = isDark,
                    cardColor = cardColor,
                    textColor = textColor,
                    subTextColor = subTextColor,
                    primaryColor = primaryColor,
                    dividerColor = dividerColor
                )
            }
        }
    }
}

// =======================================================
// TOP BAR COMPONENT
// =======================================================
@Composable
fun TopAppBarCustom(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    primaryColor: Color,
    textColor: Color,
    cardColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardColor)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo Barberia Jacob",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "BARBERÍA JACOB",
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Manager",
                    color = primaryColor,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                )
            }
        }
        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF2C2C2C) else Color(0xFFF0F0F0))
                .size(36.dp)
        ) {
            Icon(
                imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = "Toggle Theme",
                tint = if (isDark) Color.Yellow else Color.Black,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// =======================================================
// BOTTOM NAVIGATION
// =======================================================
@Composable
fun BottomNavigationBarCustom(
    currentTab: ActiveTab,
    onTabSelect: (ActiveTab) -> Unit,
    primaryColor: Color,
    textColor: Color,
    cardColor: Color,
    isDark: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardColor)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val tabs = listOf(
            Triple(ActiveTab.Dashboard, Icons.Filled.Dashboard, "Inicio"),
            Triple(ActiveTab.Clientes, Icons.Filled.People, "Clientes"),
            Triple(ActiveTab.Finanzas, Icons.Filled.AttachMoney, "Finanzas"),
            Triple(ActiveTab.Stock, Icons.Filled.Inventory, "Stock"),
            Triple(ActiveTab.Estadisticas, Icons.Filled.BarChart, "Panel")
        )

        tabs.forEach { (tab, icon, label) ->
            val isSelected = currentTab == tab
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onTabSelect(tab) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isSelected) primaryColor else if (isDark) Color(0xFF757575) else Color(0xFF9E9E9E),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = if (isSelected) textColor else if (isDark) Color(0xFF757575) else Color(0xFF9E9E9E),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

// =======================================================
// TAB 1: DASHBOARD
// =======================================================
@Composable
fun DashboardTab(
    sales: List<Venta>,
    stockItems: List<Stock>,
    goals: List<Meta>,
    timeRecords: List<RegistroTiempo>,
    clients: List<Cliente>,
    services: List<Servicio>,
    viewModel: MainScreenViewModel,
    cardColor: Color,
    textColor: Color,
    subTextColor: Color,
    primaryColor: Color,
    dividerColor: Color
) {
    val context = LocalContext.current
    
    // Calculations
    val cal = Calendar.getInstance()
    
    // Today
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val startOfToday = cal.timeInMillis
    
    // Week (last 7 days)
    val startOfWeek = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)
    // Month (last 30 days)
    val startOfMonth = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)

    val todaySales = sales.filter { it.fecha >= startOfToday }
    val weekSales = sales.filter { it.fecha >= startOfWeek }
    val monthSales = sales.filter { it.fecha >= startOfMonth }

    val todayCuts = todaySales.size
    val weekCuts = weekSales.size

    val todayIncome = todaySales.filter { !it.estaPendiente }.sumOf { it.precio }
    val weekIncome = weekSales.filter { !it.estaPendiente }.sumOf { it.precio }
    val monthIncome = monthSales.filter { !it.estaPendiente }.sumOf { it.precio }

    // Avg duration today/week
    val avgDurationSec = if (weekSales.isNotEmpty()) {
        weekSales.mapNotNull { it.duracionSegundos }.average()
    } else 0.0
    val avgDurationMin = (avgDurationSec / 60.0).toInt()

    // Low stock count
    val lowStockCount = stockItems.filter { it.stockActual <= it.stockMinimo }.size
    // Pending debt
    val pendingSales = sales.filter { it.estaPendiente }
    val pendingDebtSum = pendingSales.sumOf { it.precio }

    // Cronometro UI state links
    val timerRunning by viewModel.timerRunning.collectAsStateWithLifecycle()
    val timerElapsedSeconds by viewModel.timerElapsedSeconds.collectAsStateWithLifecycle()
    val timerCliente by viewModel.timerCliente.collectAsStateWithLifecycle()
    val timerServicio by viewModel.timerServicio.collectAsStateWithLifecycle()

    var showQuickTimerDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // QUICK TIMER STATUS
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "Cronometro",
                                tint = primaryColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cronómetro Inteligente",
                                color = textColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        if (timerRunning) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(primaryColor)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (timerCliente != null && timerServicio != null) {
                        val minutes = timerElapsedSeconds / 60
                        val seconds = timerElapsedSeconds % 60
                        val timeStr = String.format("%02d:%02d", minutes, seconds)
                        
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(text = timerCliente?.nombre ?: "", color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = timerServicio?.nombre ?: "", color = subTextColor, fontSize = 12.sp)
                            }
                            Text(
                                text = timeStr,
                                color = primaryColor,
                                fontWeight = FontWeight.Black,
                                fontSize = 28.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    if (timerRunning) viewModel.pauseTimer() else viewModel.resumeTimer()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = if (timerRunning) Color.Gray else primaryColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (timerRunning) "Pausar" else "Continuar", color = Color.White)
                            }
                            Button(
                                onClick = { viewModel.stopAndSaveTimer() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Finalizar y Cobrar", color = Color.White)
                            }
                            IconButton(
                                onClick = { viewModel.resetTimer() },
                                modifier = Modifier.background(Color.DarkGray, CircleShape)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Cancelar", tint = Color.White)
                            }
                        }
                    } else {
                        Text(
                            text = "Inicia un cronómetro para medir el tiempo real de tus cortes y optimizar tu eficiencia.",
                            color = subTextColor,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showQuickTimerDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Iniciar")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Iniciar Cronómetro", color = Color.White)
                        }
                    }
                }
            }
        }

        // METRICS INCOME GRID
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "INGRESOS",
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Hoy (Cobrado)",
                        value = "$${String.format(Locale.US, "%,.0f", todayIncome)}",
                        sub = "$todayCuts cortes",
                        modifier = Modifier.weight(1f),
                        cardColor = cardColor,
                        textColor = textColor,
                        primaryColor = primaryColor
                    )
                    MetricCard(
                        title = "Semana",
                        value = "$${String.format(Locale.US, "%,.0f", weekIncome)}",
                        sub = "$weekCuts cortes",
                        modifier = Modifier.weight(1f),
                        cardColor = cardColor,
                        textColor = textColor,
                        primaryColor = primaryColor
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Mes",
                        value = "$${String.format(Locale.US, "%,.0f", monthIncome)}",
                        sub = "Últimos 30 días",
                        modifier = Modifier.weight(1f),
                        cardColor = cardColor,
                        textColor = textColor,
                        primaryColor = primaryColor
                    )
                    MetricCard(
                        title = "Eficiencia",
                        value = if (avgDurationMin > 0) "$avgDurationMin min" else "--",
                        sub = "Promedio por corte",
                        modifier = Modifier.weight(1f),
                        cardColor = cardColor,
                        textColor = textColor,
                        primaryColor = primaryColor
                    )
                }
            }
        }

        // ALERTS & NOTIFICATIONS
        if (lowStockCount > 0 || pendingDebtSum > 0) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ALERTAS Y PENDIENTES",
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                    if (lowStockCount > 0) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Warning, contentDescription = "Alerta Stock", tint = Color(0xFF856404))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "¡Atención! Hay $lowStockCount producto(s) con stock bajo el mínimo.",
                                    color = Color(0xFF856404),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    if (pendingDebtSum > 0) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8D7DA)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Error, contentDescription = "Deudas", tint = Color(0xFF721C24))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Tienes ${pendingSales.size} cobro(s) pendiente(s) por un total de $${String.format(Locale.US, "%,.0f", pendingDebtSum)}.",
                                    color = Color(0xFF721C24),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // GOALS STATUS
        if (goals.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "PROGRESO DE METAS",
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                    goals.take(2).forEach { goal ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = goal.descripcion, color = textColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                val progress = if (goal.valorObjetivo > 0) {
                                    (goal.valorActual / goal.valorObjetivo).coerceIn(0.0, 1.0).toFloat()
                                } else 0f
                                
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${goal.valorActual.toInt()} / ${goal.valorObjetivo.toInt()}",
                                        color = subTextColor,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "${(progress * 100).toInt()}%",
                                        color = primaryColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = progress,
                                    color = primaryColor,
                                    trackColor = dividerColor,
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // QUICK TIMER DIALOG
    if (showQuickTimerDialog) {
        var selectedClient by remember { mutableStateOf<Cliente?>(null) }
        var selectedService by remember { mutableStateOf<Servicio?>(null) }
        var clientDropdownExpanded by remember { mutableStateOf(false) }
        var serviceDropdownExpanded by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showQuickTimerDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Iniciar Cronómetro Rápido", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Client Selector
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { clientDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(selectedClient?.nombre ?: "Seleccionar Cliente", color = textColor)
                        }
                        DropdownMenu(
                            expanded = clientDropdownExpanded,
                            onDismissRequest = { clientDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f).background(cardColor)
                        ) {
                            clients.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.nombre, color = textColor) },
                                    onClick = {
                                        selectedClient = c
                                        clientDropdownExpanded = false
                                    }
                                )
                            }
                            if (clients.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Sin clientes registrados", color = subTextColor) },
                                    onClick = { clientDropdownExpanded = false }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Service Selector
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { serviceDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(selectedService?.let { "${it.nombre} ($${it.precio})" } ?: "Seleccionar Servicio", color = textColor)
                        }
                        DropdownMenu(
                            expanded = serviceDropdownExpanded,
                            onDismissRequest = { serviceDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.8f).background(cardColor)
                        ) {
                            services.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.nombre} ($${s.precio})", color = textColor) },
                                    onClick = {
                                        selectedService = s
                                        serviceDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showQuickTimerDialog = false }) {
                            Text("Cancelar", color = subTextColor)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (selectedClient != null && selectedService != null) {
                                    viewModel.startTimer(selectedClient, selectedService)
                                    showQuickTimerDialog = false
                                } else {
                                    Toast.makeText(context, "Por favor selecciona cliente y servicio", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                        ) {
                            Text("Iniciar", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    cardColor: Color,
    textColor: Color,
    primaryColor: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.5.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = sub, color = primaryColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// =======================================================
// TAB 2: CLIENTES
// =======================================================
@Composable
fun ClientesTab(
    clients: List<Cliente>,
    sales: List<Venta>,
    services: List<Servicio>,
    viewModel: MainScreenViewModel,
    cardColor: Color,
    textColor: Color,
    subTextColor: Color,
    primaryColor: Color,
    dividerColor: Color
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val filteredClients = clients.filter {
        it.nombre.contains(searchQuery, ignoreCase = true) || (it.telefono?.contains(searchQuery) ?: false)
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Cliente?>(null) }
    var expandedClientId by remember { mutableStateOf<Long?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // SEARCH BAR
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar cliente...", color = subTextColor) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = subTextColor) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryColor,
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // CLIENTS LIST
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredClients) { client ->
                    val isExpanded = expandedClientId == client.id
                    val history = sales.filter { it.clienteId == client.id }
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().clickable {
                            expandedClientId = if (isExpanded) null else client.id
                        }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = client.nombre, color = textColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    if (!client.telefono.isNullOrBlank()) {
                                        Text(text = client.telefono, color = subTextColor, fontSize = 12.sp)
                                    }
                                }
                                Row {
                                    // Dial action
                                    if (!client.telefono.isNullOrBlank()) {
                                        IconButton(onClick = {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${client.telefono}"))
                                            context.startActivity(intent)
                                        }) {
                                            Icon(Icons.Filled.Phone, contentDescription = "Llamar", tint = primaryColor)
                                        }
                                    }
                                    IconButton(onClick = { showEditDialog = client }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = Color.Gray)
                                    }
                                }
                            }

                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Observaciones: ${client.observaciones ?: "Sin observaciones"}",
                                    color = subTextColor,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Última visita: " + (client.fechaUltimaVisita?.let {
                                        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(it))
                                    } ?: "Nunca"),
                                    color = subTextColor,
                                    fontSize = 12.sp
                                )
                                
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "HISTORIAL DE VISITAS (${history.size})",
                                    color = textColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                if (history.isEmpty()) {
                                    Text("Sin visitas registradas", color = subTextColor, fontSize = 11.sp)
                                } else {
                                    history.forEach { item ->
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                        ) {
                                            Column {
                                                Text(
                                                    text = item.servicioNombre,
                                                    color = textColor,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(item.fecha)),
                                                    color = subTextColor,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "$${String.format(Locale.US, "%,.0f", item.precio)}",
                                                    color = textColor,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                if (item.estaPendiente) {
                                                    Text("PENDIENTE", color = primaryColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                } else {
                                                    Text("PAGADO", color = Color(0xFF2E7D32), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        Divider(color = dividerColor, thickness = 0.5.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // FAB to add client
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = primaryColor,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar Cliente", tint = Color.White)
        }
    }

    // ADD CLIENT DIALOG
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Crear Nuevo Cliente", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre Completo *", color = subTextColor) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Teléfono (Opcional)", color = subTextColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Observaciones / Detalles", color = subTextColor) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("Cancelar", color = subTextColor)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    viewModel.addCliente(name.trim(), phone.trim().takeIf { it.isNotBlank() }, notes.trim().takeIf { it.isNotBlank() })
                                    showAddDialog = false
                                } else {
                                    Toast.makeText(context, "El nombre es obligatorio", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                        ) {
                            Text("Guardar", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // EDIT CLIENT DIALOG
    showEditDialog?.let { client ->
        var name by remember { mutableStateOf(client.nombre) }
        var phone by remember { mutableStateOf(client.telefono ?: "") }
        var notes by remember { mutableStateOf(client.observaciones ?: "") }

        Dialog(onDismissRequest = { showEditDialog = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Editar Cliente", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre Completo *", color = subTextColor) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Teléfono", color = subTextColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Observaciones / Detalles", color = subTextColor) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = {
                            viewModel.deleteCliente(client)
                            showEditDialog = null
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = primaryColor)
                        }
                        Row {
                            TextButton(onClick = { showEditDialog = null }) {
                                Text("Cancelar", color = subTextColor)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (name.isNotBlank()) {
                                        viewModel.updateCliente(client.copy(
                                            nombre = name.trim(),
                                            telefono = phone.trim().takeIf { it.isNotBlank() },
                                            observaciones = notes.trim().takeIf { it.isNotBlank() }
                                        ))
                                        showEditDialog = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                            ) {
                                Text("Guardar", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// =======================================================
// TAB 3: FINANZAS / COBROS / REPORTES
// =======================================================
@Composable
fun FinanzasTab(
    sales: List<Venta>,
    clients: List<Cliente>,
    stockItems: List<Stock>,
    services: List<Servicio>,
    viewModel: MainScreenViewModel,
    cardColor: Color,
    textColor: Color,
    subTextColor: Color,
    primaryColor: Color,
    dividerColor: Color
) {
    val context = LocalContext.current
    val goals by viewModel.metas.collectAsStateWithLifecycle()
    val timeRecords by viewModel.registrosTiempo.collectAsStateWithLifecycle()
    var subTabState by remember { mutableStateOf(0) } // 0: Ventas, 1: Deudores, 2: Reportes

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // SubTabs selectors
        Row(
            modifier = Modifier.fillMaxWidth().background(cardColor, RoundedCornerShape(8.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val sections = listOf("Ventas", "Deudores", "Reportes")
            sections.forEachIndexed { index, label ->
                val isSelected = subTabState == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) primaryColor else Color.Transparent)
                        .clickable { subTabState = index }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else textColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (subTabState) {
            0 -> {
                // HISTORIAL VENTAS
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (sales.isEmpty()) {
                        item {
                            Text("Aún no has registrado ninguna venta.", color = subTextColor, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(30.dp))
                        }
                    }
                    items(sales) { venta ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(venta.clienteNombre, color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        text = "${venta.servicioNombre} | ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(venta.fecha))}",
                                        color = subTextColor,
                                        fontSize = 11.sp
                                    )
                                    if (venta.metodoPago != null) {
                                        Text(text = "Pago: ${venta.metodoPago}", color = Color.Gray, fontSize = 10.sp)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$${String.format(Locale.US, "%,.0f", venta.precio)}",
                                        color = textColor,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    if (venta.estaPendiente) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(primaryColor.copy(alpha = 0.15f))
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Text("PENDIENTE", color = primaryColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFF2E7D32).copy(alpha = 0.15f))
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Text("PAGADO", color = Color(0xFF2E7D32), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = { viewModel.deleteVenta(venta) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // LISTA DE DEUDORES
                val deudores = sales.filter { it.estaPendiente }
                var showCobroDialog by remember { mutableStateOf<Venta?>(null) }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (deudores.isEmpty()) {
                        item {
                            Text("¡Excelente! No tienes cobros pendientes.", color = Color(0xFF2E7D32), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(30.dp))
                        }
                    } else {
                        item {
                            Text(
                                text = "Monto adeudado total: $${String.format(Locale.US, "%,.0f", deudores.sumOf { it.precio })}",
                                color = primaryColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                    items(deudores) { venta ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(venta.clienteNombre, color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        text = "${venta.servicioNombre} | ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(venta.fecha))}",
                                        color = subTextColor,
                                        fontSize = 11.sp
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$${String.format(Locale.US, "%,.0f", venta.precio)}",
                                        color = primaryColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Button(
                                        onClick = { showCobroDialog = venta },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Cobrar", color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // REGISTER COBRO DIALOG
                showCobroDialog?.let { venta ->
                    var selectedMethod by remember { mutableStateOf("Efectivo") }
                    val methods = listOf("Efectivo", "Transferencia", "Mercado Pago", "Otro")
                    var dropdownExpanded by remember { mutableStateOf(false) }

                    Dialog(onDismissRequest = { showCobroDialog = null }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Registrar Cobro", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Cliente: ${venta.clienteNombre}", color = textColor, fontSize = 14.sp)
                                Text("Monto: $${venta.precio}", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { dropdownExpanded = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Medio de Pago: $selectedMethod", color = textColor)
                                    }
                                    DropdownMenu(
                                        expanded = dropdownExpanded,
                                        onDismissRequest = { dropdownExpanded = false },
                                        modifier = Modifier.fillMaxWidth(0.8f).background(cardColor)
                                    ) {
                                        methods.forEach { m ->
                                            DropdownMenuItem(
                                                text = { Text(m, color = textColor) },
                                                onClick = {
                                                    selectedMethod = m
                                                    dropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))
                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    TextButton(onClick = { showCobroDialog = null }) {
                                        Text("Cancelar", color = subTextColor)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.cobrarVenta(venta, selectedMethod)
                                            showCobroDialog = null
                                            Toast.makeText(context, "Cobro registrado correctamente", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                    ) {
                                        Text("Confirmar Cobro", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // REPORTES Y BACKUPS
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text("Exportación e Informes", color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val file = Exporter.exportToPDF(context, sales, "General")
                                if (file != null) {
                                    Toast.makeText(context, "PDF guardado en: ${file.name}", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Error al generar PDF", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = "PDF")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Exportar PDF", color = Color.White, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val file = Exporter.exportToCSV(context, sales, clients, stockItems)
                                if (file != null) {
                                    Toast.makeText(context, "Excel (CSV) guardado en: ${file.name}", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Error al generar CSV", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.GridOn, contentDescription = "CSV")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Exportar Excel", color = Color.White, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Copia de Seguridad (Respaldo)", color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    Button(
                        onClick = {
                            val file = Exporter.exportBackup(
                                context,
                                sales,
                                clients,
                                services,
                                stockItems,
                                emptyList(),
                                goals,
                                timeRecords
                            )
                            if (file != null) {
                                Toast.makeText(context, "Respaldo JSON guardado en: ${file.name}", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Error al generar respaldo", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Backup, contentDescription = "Backup")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Crear Copia de Seguridad", color = Color.White)
                    }
                    
                    Text(
                        text = "Nota: Todos los archivos se guardan en la carpeta local del dispositivo. Funcionamiento 100% offline.",
                        color = subTextColor,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// =======================================================
// TAB 4: STOCK / INVENTARIO
// =======================================================
@Composable
fun StockTab(
    stockItems: List<Stock>,
    viewModel: MainScreenViewModel,
    cardColor: Color,
    textColor: Color,
    subTextColor: Color,
    primaryColor: Color,
    dividerColor: Color
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Stock?>(null) }
    var showMovementDialog by remember { mutableStateOf<Pair<Stock, String>?>(null) } // Product, type (CONSUMO/INGRESO)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("Gestión de Stock", color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(stockItems) { item ->
                    val isLowStock = item.stockActual <= item.stockMinimo
                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(item.nombre, color = textColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("Stock Mínimo: ${item.stockMinimo}", color = subTextColor, fontSize = 11.sp)
                                }
                                IconButton(onClick = { showEditDialog = item }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = Color.Gray)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${item.stockActual}",
                                        color = if (isLowStock) primaryColor else Color(0xFF2E7D32),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 24.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (isLowStock) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(primaryColor.copy(alpha = 0.15f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("REPOSITORIO REQUERIDO", color = primaryColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { showMovementDialog = Pair(item, "CONSUMO") },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Consumir", color = textColor, fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { showMovementDialog = Pair(item, "INGRESO") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Reponer", color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Stock Item Button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = primaryColor,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar Insumo", tint = Color.White)
        }
    }

    // ADD STOCK DIALOG
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var currentStock by remember { mutableStateOf("10") }
        var minStock by remember { mutableStateOf("3") }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Agregar Insumo / Producto", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre del Producto *", color = subTextColor) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = currentStock,
                        onValueChange = { currentStock = it },
                        label = { Text("Stock Actual *", color = subTextColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = minStock,
                        onValueChange = { minStock = it },
                        label = { Text("Stock Mínimo Alerta *", color = subTextColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("Cancelar", color = subTextColor)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val cStk = currentStock.toIntOrNull()
                                val mStk = minStock.toIntOrNull()
                                if (name.isNotBlank() && cStk != null && mStk != null) {
                                    viewModel.addStockItem(name.trim(), cStk, mStk)
                                    showAddDialog = false
                                } else {
                                    Toast.makeText(context, "Verifica los datos ingresados", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                        ) {
                            Text("Guardar", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // EDIT STOCK DIALOG
    showEditDialog?.let { item ->
        var name by remember { mutableStateOf(item.nombre) }
        var minStock by remember { mutableStateOf(item.stockMinimo.toString()) }

        Dialog(onDismissRequest = { showEditDialog = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Editar Insumo", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre del Producto *", color = subTextColor) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = minStock,
                        onValueChange = { minStock = it },
                        label = { Text("Stock Mínimo Alerta *", color = subTextColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = {
                            viewModel.deleteStockItem(item)
                            showEditDialog = null
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = primaryColor)
                        }
                        Row {
                            TextButton(onClick = { showEditDialog = null }) {
                                Text("Cancelar", color = subTextColor)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val mStk = minStock.toIntOrNull()
                                    if (name.isNotBlank() && mStk != null) {
                                        viewModel.updateStockItem(item.copy(nombre = name.trim(), stockMinimo = mStk))
                                        showEditDialog = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                            ) {
                                Text("Guardar", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // MOVEMENT RECORD DIALOG (INGRESO / CONSUMO)
    showMovementDialog?.let { (item, type) ->
        var amountStr by remember { mutableStateOf("1") }

        Dialog(onDismissRequest = { showMovementDialog = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (type == "INGRESO") "Registrar Reposición" else "Registrar Consumo",
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Producto: ${item.nombre}", color = textColor, fontSize = 14.sp)
                    Text(text = "Stock Actual: ${item.stockActual}", color = subTextColor, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Cantidad *", color = subTextColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showMovementDialog = null }) {
                            Text("Cancelar", color = subTextColor)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val amount = amountStr.toIntOrNull()
                                if (amount != null && amount > 0) {
                                    if (type == "INGRESO") {
                                        viewModel.registrarIngreso(item, amount)
                                    } else {
                                        viewModel.registrarConsumo(item, amount)
                                    }
                                    showMovementDialog = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (type == "INGRESO") Color(0xFF2E7D32) else primaryColor)
                        ) {
                            Text("Registrar", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// =======================================================
// TAB 5: ESTADÍSTICAS & AJUSTES
// =======================================================
@Composable
fun EstadisticasTab(
    sales: List<Venta>,
    services: List<Servicio>,
    timeRecords: List<RegistroTiempo>,
    clients: List<Cliente>,
    viewModel: MainScreenViewModel,
    isDark: Boolean,
    cardColor: Color,
    textColor: Color,
    subTextColor: Color,
    primaryColor: Color,
    dividerColor: Color
) {
    val context = LocalContext.current
    var innerTabState by remember { mutableStateOf(0) } // 0: Graficos, 1: Servicios, 2: Ajustes

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(cardColor, RoundedCornerShape(8.dp)).padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val sections = listOf("Gráficos", "Servicios", "Ajustes")
            sections.forEachIndexed { index, label ->
                val isSelected = innerTabState == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) primaryColor else Color.Transparent)
                        .clickable { innerTabState = index }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else textColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (innerTabState) {
            0 -> {
                // STATS CHARTS DRAWN VIA CANVAS
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // SERVICE BREAKDOWN
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Servicios más solicitados", color = textColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                val counts = sales.groupBy { it.servicioNombre }.mapValues { it.value.size }
                                val maxVal = counts.values.maxOrNull() ?: 1
                                
                                if (counts.isEmpty()) {
                                    Text("Sin datos de ventas", color = subTextColor, fontSize = 12.sp)
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        counts.forEach { (name, count) ->
                                            Column {
                                                Row(
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(name, color = textColor, fontSize = 11.sp)
                                                    Text("$count", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                val pct = count.toFloat() / maxVal
                                                LinearProgressIndicator(
                                                    progress = pct,
                                                    color = primaryColor,
                                                    trackColor = dividerColor,
                                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // PRODUCTIVITY COMPARED
                    item {
                        val records = timeRecords.map { it.tiempoSegundos / 60f }
                        val bestTime = if (records.isNotEmpty()) records.minOrNull() else 0f
                        val avgTime = if (records.isNotEmpty()) records.average().toFloat() else 0f

                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Optimización de Productividad", color = textColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("El cronómetro inteligente te ayuda a identificar tus mejores tiempos para mantener un ritmo óptimo sin sacrificar calidad.", color = subTextColor, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Mejor Tiempo", color = subTextColor, fontSize = 11.sp)
                                        Text(
                                            text = if (bestTime != null && bestTime > 0) String.format(Locale.US, "%.1f min", bestTime) else "--",
                                            color = Color(0xFF2E7D32),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Tiempo Promedio", color = subTextColor, fontSize = 11.sp)
                                        Text(
                                            text = if (avgTime > 0) String.format(Locale.US, "%.1f min", avgTime) else "--",
                                            color = primaryColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                                
                                // Draw a simple Canvas visual showing evolution
                                Spacer(modifier = Modifier.height(20.dp))
                                if (records.size >= 2) {
                                    Text("Historial de Tiempos (Últimos cortes)", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Canvas(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                                        val points = records.takeLast(10)
                                        val maxRecord = points.maxOrNull() ?: 60f
                                        val minRecord = 0f
                                        val w = size.width
                                        val h = size.height
                                        val step = w / (points.size - 1).coerceAtLeast(1)
                                        
                                        // Draw grid line
                                        drawLine(Color.Gray.copy(alpha = 0.2f), Offset(0f, h/2), Offset(w, h/2), strokeWidth = 1f)
                                        
                                        // Draw Path
                                        for (i in 0 until points.size - 1) {
                                            val x1 = i * step
                                            val y1 = h - ((points[i] / maxRecord) * h)
                                            val x2 = (i + 1) * step
                                            val y2 = h - ((points[i+1] / maxRecord) * h)
                                            drawLine(
                                                color = primaryColor,
                                                start = Offset(x1, y1),
                                                end = Offset(x2, y2),
                                                strokeWidth = 3f
                                            )
                                            drawCircle(primaryColor, radius = 5f, center = Offset(x1, y1))
                                        }
                                        drawCircle(primaryColor, radius = 5f, center = Offset((points.size - 1) * step, h - ((points.last() / maxRecord) * h)))
                                    }
                                }
                            }
                        }
                    }

                    // CLIENT RECURRENCE
                    item {
                        val clientsCount = clients.size
                        val recurrentClients = clients.filter { c -> sales.count { it.clienteId == c.id } > 1 }.size
                        val newClients = clientsCount - recurrentClients

                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Tipos de Clientes", color = textColor, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.align(Alignment.Start))
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                if (clientsCount == 0) {
                                    Text("Sin clientes registrados", color = subTextColor, fontSize = 12.sp)
                                } else {
                                    // Custom Donut Chart drawn in Canvas
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                                        Canvas(modifier = Modifier.size(100.dp)) {
                                            val rAngle = (recurrentClients.toFloat() / clientsCount) * 360f
                                            val nAngle = 360f - rAngle
                                            
                                            drawArc(
                                                color = primaryColor,
                                                startAngle = -90f,
                                                sweepAngle = rAngle,
                                                useCenter = false,
                                                size = Size(size.width, size.height),
                                                style = Stroke(width = 16f)
                                            )
                                            drawArc(
                                                color = Color.Gray,
                                                startAngle = -90f + rAngle,
                                                sweepAngle = nAngle,
                                                useCenter = false,
                                                size = Size(size.width, size.height),
                                                style = Stroke(width = 16f)
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("$clientsCount", color = textColor, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                            Text("Total", color = subTextColor, fontSize = 9.sp)
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(10.dp).background(primaryColor, CircleShape))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Recurrentes: $recurrentClients", color = textColor, fontSize = 11.sp)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(10.dp).background(Color.Gray, CircleShape))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Nuevos: $newClients", color = textColor, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // SERVICIOS CRUD
                var showAddService by remember { mutableStateOf(false) }
                var showEditService by remember { mutableStateOf<Servicio?>(null) }

                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(services) { service ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = cardColor),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(service.nombre, color = textColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Duración estimada: ${service.duracionEstimadaMinutos} min", color = subTextColor, fontSize = 12.sp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "$${String.format(Locale.US, "%,.0f", service.precio)}",
                                            color = primaryColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        IconButton(onClick = { showEditService = service }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    FloatingActionButton(
                        onClick = { showAddService = true },
                        containerColor = primaryColor,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Agregar Servicio", tint = Color.White)
                    }
                }

                // ADD SERVICE DIALOG
                if (showAddService) {
                    var name by remember { mutableStateOf("") }
                    var price by remember { mutableStateOf("") }
                    var duration by remember { mutableStateOf("30") }

                    Dialog(onDismissRequest = { showAddService = false }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Nuevo Servicio", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Nombre del Servicio *", color = subTextColor) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = price,
                                    onValueChange = { price = it },
                                    label = { Text("Precio *", color = subTextColor) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = duration,
                                    onValueChange = { duration = it },
                                    label = { Text("Duración Estimada (Minutos) *", color = subTextColor) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    TextButton(onClick = { showAddService = false }) {
                                        Text("Cancelar", color = subTextColor)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            val prc = price.toDoubleOrNull()
                                            val dur = duration.toIntOrNull()
                                            if (name.isNotBlank() && prc != null && dur != null) {
                                                viewModel.addServicio(name.trim(), prc, dur)
                                                showAddService = false
                                            } else {
                                                Toast.makeText(context, "Verifica los datos", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                                    ) {
                                        Text("Guardar", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                // EDIT SERVICE DIALOG
                showEditService?.let { service ->
                    var name by remember { mutableStateOf(service.nombre) }
                    var price by remember { mutableStateOf(service.precio.toString()) }
                    var duration by remember { mutableStateOf(service.duracionEstimadaMinutos.toString()) }

                    Dialog(onDismissRequest = { showEditService = null }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Editar Servicio", color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Nombre del Servicio *", color = subTextColor) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = price,
                                    onValueChange = { price = it },
                                    label = { Text("Precio *", color = subTextColor) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = duration,
                                    onValueChange = { duration = it },
                                    label = { Text("Duración Estimada (Minutos) *", color = subTextColor) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(onClick = {
                                        viewModel.deleteServicio(service)
                                        showEditService = null
                                    }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = primaryColor)
                                    }
                                    Row {
                                        TextButton(onClick = { showEditService = null }) {
                                            Text("Cancelar", color = subTextColor)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = {
                                                val prc = price.toDoubleOrNull()
                                                val dur = duration.toIntOrNull()
                                                if (name.isNotBlank() && prc != null && dur != null) {
                                                    viewModel.updateServicio(service.copy(
                                                        nombre = name.trim(),
                                                        precio = prc,
                                                        duracionEstimadaMinutos = dur
                                                    ))
                                                    showEditService = null
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                                        ) {
                                            Text("Guardar", color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // CONFIGURACIÓN / AJUSTES EXTRA
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text("Ajustes de la Aplicación", color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().background(cardColor, RoundedCornerShape(8.dp)).padding(12.dp)
                    ) {
                        Column {
                            Text("Modo Oscuro Premium", color = textColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Cambia entre tema claro y tema oscuro.", color = subTextColor, fontSize = 11.sp)
                        }
                        Switch(
                            checked = isDark,
                            onCheckedChange = { viewModel.toggleDarkMode(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = primaryColor)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Datos de Prueba (Demo)", color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    Button(
                        onClick = {
                            // Inject mock demo data to test features immediately
                            viewModel.addCliente("Lionel Messi", "11223344", "Corte clásico, degradado bajo")
                            viewModel.addCliente("Diego Maradona", "55667788", "Corte con tijera largo")
                            viewModel.addCliente("Cristiano Ronaldo", "99001122", "Marcado con navaja gillette")
                            Toast.makeText(context, "Clientes de prueba creados. ¡Revisa la pestaña Clientes!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.DynamicFeed, contentDescription = "Precargar")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Precargar Clientes Demo", color = Color.White)
                    }
                }
            }
        }
    }
}
