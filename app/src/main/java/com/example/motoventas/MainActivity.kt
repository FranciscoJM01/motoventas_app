package com.example.motoventas

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.motoventas.ui.AdminScreen
import com.example.motoventas.ui.ClienteScreen
import com.example.motoventas.ui.GestorScreen
import com.example.motoventas.ui.LoginScreen
import com.example.motoventas.ui.RegisterScreen
import com.example.motoventas.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val userRol by authViewModel.userRol.collectAsState()
    val context = LocalContext.current

    NavHost(navController = navController, startDestination = "login") {

        // 1. Pantalla de Login
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = {
                    // Redirección según el rol asignado en Firestore
                    when (userRol) {
                        "Cliente" -> {
                            navController.navigate("cliente_screen") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                        "Gestor" -> {
                            navController.navigate("gestor_screen") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                        else -> {
                            // Cuentas con rol "Administrador"
                            navController.navigate("admin_screen") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        // 2. Pantalla de Registro
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate("cliente_screen") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }

        // 3. Pantalla del Cliente (Catálogo y Solicitud de Compras)
        composable("cliente_screen") {
            ClienteScreen(
                authViewModel = authViewModel,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("cliente_screen") { inclusive = true }
                    }
                    Toast.makeText(context, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // 4. Pantalla del Gestor (Inventario de Motos y Solicitudes de Venta)
        composable("gestor_screen") {
            GestorScreen(
                authViewModel = authViewModel,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("gestor_screen") { inclusive = true }
                    }
                    Toast.makeText(context, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // 5. Pantalla del Administrador (Gestión de Usuarios y Roles)
        composable("admin_screen") {
            AdminScreen(
                authViewModel = authViewModel,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("admin_screen") { inclusive = true }
                    }
                    Toast.makeText(context, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}