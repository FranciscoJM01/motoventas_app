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
import com.example.motoventas.data.Moto
import com.example.motoventas.viewmodel.AuthViewModel
import com.example.motoventas.viewmodel.ClienteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteScreen(
    authViewModel: AuthViewModel,
    clienteViewModel: ClienteViewModel = viewModel(),
    onLogout: () -> Unit
) {
    val motos by clienteViewModel.motos.collectAsState()
    val mensaje by clienteViewModel.mensaje.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            clienteViewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo de Motos") },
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
                .padding(16.dp)
        ) {
            Text(
                text = "Bienvenido: ${authViewModel.getUserEmail()}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (motos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay motos disponibles por el momento.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(motos) { moto ->
                        MotoCard(
                            moto = moto,
                            onComprar = {
                                clienteViewModel.comprarMoto(
                                    clienteEmail = authViewModel.getUserEmail(),
                                    moto = moto
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MotoCard(
    moto: Moto,
    onComprar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = moto.modelo,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Precio: $${moto.precio}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Stock: ${moto.stock} unidades",
                fontSize = 14.sp,
                color = if (moto.stock > 0) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onComprar,
                enabled = moto.stock > 0,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(if (moto.stock > 0) "Comprar / Solicitar" else "Agotado")
            }
        }
    }
}