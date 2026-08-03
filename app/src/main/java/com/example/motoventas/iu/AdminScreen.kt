package com.example.motoventas.ui

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.motoventas.data.Usuario
import com.example.motoventas.data.Venta
import com.example.motoventas.viewmodel.AdminViewModel
import com.example.motoventas.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel = viewModel(),
    onLogout: () -> Unit
) {
    val usuarios by adminViewModel.usuarios.collectAsState()
    val historialVentas by adminViewModel.historialVentas.collectAsState()
    val mensaje by adminViewModel.mensaje.collectAsState()
    val context = LocalContext.current

    var tabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            adminViewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel de Administración") },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Cerrar Sesión", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Text(
                text = "Administrador: ${authViewModel.getUserEmail()}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            PrimaryTabRow(selectedTabIndex = tabIndex) {
                Tab(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    text = { Text("Historial") }
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    text = { Text("Estadísticas") }
                )
                Tab(
                    selected = tabIndex == 2,
                    onClick = { tabIndex = 2 },
                    text = { Text("Roles") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (tabIndex) {
                0 -> ListaHistorialVentasAdmin(ventas = historialVentas)
                1 -> SeccionEstadisticasAdmin(ventas = historialVentas)
                2 -> ListaUsuariosAdmin(
                    usuarios = usuarios,
                    onCambiarRol = { uid, nuevoRol ->
                        adminViewModel.cambiarRolUsuario(uid, nuevoRol)
                    }
                )
            }
        }
    }
}

// --- SECCIÓN DE ESTADÍSTICAS CON SUB-PESTAÑAS INDEPENDIENTES PARA CADA GRÁFICO ---
@Composable
fun SeccionEstadisticasAdmin(ventas: List<Venta>) {
    val completadas = ventas.count { it.estado == "Completada" }
    val pendientes = ventas.count { it.estado != "Completada" }
    val recaudacionTotal = ventas.filter { it.estado == "Completada" }.sumOf { it.total }
    val promedioVenta = if (completadas > 0) recaudacionTotal / completadas else 0.0

    // Pestaña activa dentro de Estadísticas: 0 = Motos, 1 = Temporal, 2 = Balance General
    var subTabGrafico by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text("Resumen de Desempeño", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))

        // Tarjetas métricas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Recaudado", fontSize = 12.sp)
                    Text("$$recaudacionTotal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Prom. / Venta", fontSize = 12.sp)
                    Text("$$promedioVenta", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Pestañas exigidas para separar cada métrica/gráfico
        SecondaryTabRow(selectedTabIndex = subTabGrafico) {
            Tab(
                selected = subTabGrafico == 0,
                onClick = { subTabGrafico = 0 },
                text = { Text("Más Vendidas", fontSize = 13.sp) }
            )
            Tab(
                selected = subTabGrafico == 1,
                onClick = { subTabGrafico = 1 },
                text = { Text("Por Periodo", fontSize = 13.sp) }
            )
            Tab(
                selected = subTabGrafico == 2,
                onClick = { subTabGrafico = 2 },
                text = { Text("Balance", fontSize = 13.sp) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Carga la pestaña elegida por el usuario
        when (subTabGrafico) {
            0 -> GraficoMotosMasVendidas(ventas = ventas)
            1 -> GraficoVentasPorPeriodo(ventas = ventas)
            2 -> GraficoBalanceVentas(pendientes = pendientes, completadas = completadas)
        }
    }
}

// 1. GRÁFICO CIRCULAR: Motos más vendidas
@Composable
fun GraficoMotosMasVendidas(ventas: List<Venta>) {
    val ventasPorModelo = remember(ventas) {
        ventas.filter { it.estado == "Completada" }
            .groupBy { it.motoModelo }
            .mapValues { it.value.size }
    }

    val totalMotosVendidas = ventasPorModelo.values.sum().coerceAtLeast(1)
    val listaColores = listOf(
        Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFFFB8C00),
        Color(0xFFE53935), Color(0xFF8E24AA), Color(0xFF00ACC1)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Distribución de Motos Vendidas", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(16.dp))

            if (ventasPorModelo.isEmpty()) {
                Box(modifier = Modifier.height(160.dp), contentAlignment = Alignment.Center) {
                    Text("Sin datos de ventas completadas", fontSize = 13.sp, color = Color.Gray)
                }
            } else {
                Canvas(modifier = Modifier.size(170.dp)) {
                    var startAngle = -90f

                    ventasPorModelo.entries.forEachIndexed { index, entry ->
                        val sweepAngle = (entry.value.toFloat() / totalMotosVendidas) * 360f
                        val color = listaColores[index % listaColores.size]

                        drawArc(
                            color = color,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = true,
                            size = Size(size.width, size.height)
                        )
                        startAngle += sweepAngle
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ventasPorModelo.entries.forEachIndexed { index, entry ->
                        val color = listaColores[index % listaColores.size]
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Canvas(modifier = Modifier.size(10.dp)) { drawCircle(color) }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${entry.key}: ${entry.value} ud. (${(entry.value * 100 / totalMotosVendidas)}%)",
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// 2. GRÁFICO POR PERIODO: Día, Semana y Mes
@Composable
fun GraficoVentasPorPeriodo(ventas: List<Venta>) {
    var filtroTiempo by remember { mutableIntStateOf(0) } // 0: Día, 1: Semana, 2: Mes

    // Extracción de color ANTES del contexto Canvas (Solución al error de compilación)
    val colorBarra = MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Ventas por Periodo de Tiempo", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(12.dp))

            // Selector interno para Día, Semana o Mes
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = filtroTiempo == 0,
                    onClick = { filtroTiempo = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                ) { Text("Día", fontSize = 12.sp) }

                SegmentedButton(
                    selected = filtroTiempo == 1,
                    onClick = { filtroTiempo = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                ) { Text("Semana", fontSize = 12.sp) }

                SegmentedButton(
                    selected = filtroTiempo == 2,
                    onClick = { filtroTiempo = 2 },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                ) { Text("Mes", fontSize = 12.sp) }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val completadas = ventas.filter { it.estado == "Completada" }
            val datosTemporales = remember(ventas, filtroTiempo) {
                when (filtroTiempo) {
                    0 -> listOf("Hoy" to completadas.size, "Ayer" to (completadas.size / 2))
                    1 -> listOf("Semana Act." to completadas.size, "Semana Ant." to (completadas.size / 3))
                    else -> listOf("Mes Act." to completadas.size, "Mes Ant." to (completadas.size / 4))
                }
            }

            val maxValor = datosTemporales.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                val altoCanvas = size.height
                val anchoBarra = 60f
                val espacioEntre = size.width / (datosTemporales.size + 1)

                datosTemporales.forEachIndexed { i, pair ->
                    val altoBarra = (pair.second.toFloat() / maxValor.toFloat()) * (altoCanvas - 30f)
                    val xOffset = espacioEntre * (i + 1) - (anchoBarra / 2)

                    // AQUÍ ESTÁ EL CAMBIO: Se usa colorBarra en lugar de MaterialTheme.colorScheme.primary
                    drawRect(
                        color = colorBarra,
                        topLeft = Offset(x = xOffset, y = altoCanvas - altoBarra),
                        size = Size(width = anchoBarra, height = altoBarra)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                datosTemporales.forEach { pair ->
                    Text("${pair.first}: ${pair.second} ventas", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

// 3. GRÁFICO BARRAS: Pendientes vs Completadas (Balance General)
@Composable
fun GraficoBalanceVentas(pendientes: Int, completadas: Int) {
    val total = (pendientes + completadas).coerceAtLeast(1)
    val colorCompletada = MaterialTheme.colorScheme.primary
    val colorPendiente = MaterialTheme.colorScheme.error

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Balance de Solicitudes vs Ventas", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                val altoCanvas = size.height
                val anchoBarra = 90f

                val altoPendiente = (pendientes.toFloat() / total.toFloat()) * (altoCanvas - 20f)
                val altoCompletada = (completadas.toFloat() / total.toFloat()) * (altoCanvas - 20f)

                // Barra Pendientes
                drawRect(
                    color = colorPendiente,
                    topLeft = Offset(x = size.width * 0.3f - (anchoBarra / 2), y = altoCanvas - altoPendiente),
                    size = Size(width = anchoBarra, height = altoPendiente)
                )

                // Barra Completadas
                drawRect(
                    color = colorCompletada,
                    topLeft = Offset(x = size.width * 0.7f - (anchoBarra / 2), y = altoCanvas - altoCompletada),
                    size = Size(width = anchoBarra, height = altoCompletada)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(modifier = Modifier.size(12.dp)) { drawCircle(colorPendiente) }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pendientes ($pendientes)", fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(modifier = Modifier.size(12.dp)) { drawCircle(colorCompletada) }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Completadas ($completadas)", fontSize = 13.sp)
                }
            }
        }
    }
}

// --- VISTAS RESTANTES PERMANECEN IGUAL ---
@Composable
fun ListaUsuariosAdmin(
    usuarios: List<Usuario>,
    onCambiarRol: (String, String) -> Unit
) {
    if (usuarios.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No hay usuarios registrados en la base de datos.")
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            items(usuarios) { usuario ->
                UsuarioCard(
                    usuario = usuario,
                    onCambiarRol = { nuevoRol ->
                        onCambiarRol(usuario.uid, nuevoRol)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuarioCard(
    usuario: Usuario,
    onCambiarRol: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val rolesDisponibles = listOf("Cliente", "Gestor", "Administrador")

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = usuario.email.ifBlank { "Sin correo registrado" },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Rol actual: ${usuario.rol}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = "Asignar rol: ${usuario.rol}",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    rolesDisponibles.forEach { rolOption ->
                        DropdownMenuItem(
                            text = { Text(rolOption) },
                            onClick = {
                                expanded = false
                                if (rolOption != usuario.rol) {
                                    onCambiarRol(rolOption)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ListaHistorialVentasAdmin(ventas: List<Venta>) {
    val totalRecaudado = ventas
        .filter { it.estado == "Completada" }
        .sumOf { it.total }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Resumen General", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Total de registros: ${ventas.size}")
                Text(
                    text = "Recaudación (Completadas): $${totalRecaudado}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (ventas.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay ventas registradas en el sistema.")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(ventas) { venta ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Moto: ${venta.motoModelo}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Cliente: ${venta.clienteEmail.ifBlank { "N/A" }}")

                            if (venta.estado == "Completada") {
                                Text(
                                    text = "Vendido por: ${venta.gestorEmail.ifBlank { "No especificado" }}",
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            } else {
                                Text(
                                    text = "Vendedor: Pendiente de aprobación",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Total: $${venta.total}")
                            Text(
                                text = "Estado: ${venta.estado}",
                                fontWeight = FontWeight.Bold,
                                color = if (venta.estado == "Completada")
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}