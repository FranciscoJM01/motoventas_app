package com.example.motoventas.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.motoventas.data.Venta
import com.example.motoventas.viewmodel.AuthViewModel
import com.example.motoventas.viewmodel.GestorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestorScreen(
    authViewModel: AuthViewModel,
    gestorViewModel: GestorViewModel = viewModel(),
    onLogout: () -> Unit
) {
    val ventas by gestorViewModel.ventas.collectAsState()
    val mensaje by gestorViewModel.mensaje.collectAsState()
    val context = LocalContext.current

    var tabIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            gestorViewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel de Gestor") },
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
            PrimaryTabRow(selectedTabIndex = tabIndex) {
                Tab(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    text = { Text("Añadir Moto") }
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    text = { Text("Ventas / Solicitudes") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (tabIndex == 0) {
                FormularioAgregarMoto(gestorViewModel = gestorViewModel)
            } else {
                ListaVentasGestor(
                    ventas = ventas,
                    onAprobar = { ventaId ->
                        // 👈 PASAMOS EL EMAIL DEL GESTOR AUTENTICADO
                        val gestorEmail = authViewModel.getUserEmail()
                        gestorViewModel.completarVenta(ventaId, gestorEmail)
                    }
                )
            }
        }
    }
}

@Composable
fun FormularioAgregarMoto(gestorViewModel: GestorViewModel) {
    var modelo by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Registrar Nueva Moto", fontSize = 18.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = modelo,
            onValueChange = { modelo = it },
            label = { Text("Modelo de Moto") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = precio,
            onValueChange = { precio = it },
            label = { Text("Precio ($)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = stock,
            onValueChange = { stock = it },
            label = { Text("Cantidad en Stock") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                gestorViewModel.agregarMoto(modelo, precio, stock)
                modelo = ""
                precio = ""
                stock = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar en Inventario")
        }
    }
}

@Composable
fun ListaVentasGestor(
    ventas: List<Venta>,
    onAprobar: (String) -> Unit
) {
    if (ventas.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No hay solicitudes de venta aún.")
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(ventas) { venta ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Cliente: ${venta.clienteEmail.ifBlank { "N/A" }}", fontWeight = FontWeight.Bold)
                        Text(text = "Moto: ${venta.motoModelo}")
                        Text(text = "Monto Total: $${venta.total}")
                        Text(
                            text = "Estado: ${venta.estado}",
                            color = if (venta.estado == "Pendiente") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )

                        if (venta.estado == "Pendiente") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onAprobar(venta.id) },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Aprobar Venta")
                            }
                        }
                    }
                }
            }
        }
    }
}