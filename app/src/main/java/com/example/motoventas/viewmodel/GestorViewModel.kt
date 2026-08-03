package com.example.motoventas.viewmodel

import androidx.lifecycle.ViewModel
import com.example.motoventas.data.GestorRepository
import com.example.motoventas.data.Venta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class GestorViewModel : ViewModel() {

    private val repo = GestorRepository()

    private val _ventas = MutableStateFlow<List<Venta>>(emptyList())
    val ventas: StateFlow<List<Venta>> = _ventas

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    init {
        cargarVentas()
    }

    fun cargarVentas() {
        repo.getVentas { lista ->
            _ventas.value = lista
        }
    }

    fun agregarMoto(modelo: String, precioStr: String, stockStr: String) {
        val precio = precioStr.toDoubleOrNull() ?: 0.0
        val stock = stockStr.toIntOrNull() ?: -1

        repo.agregarMoto(modelo, precio, stock) { exito, msg ->
            _mensaje.value = msg
        }
    }

    // Actualizado: ahora recibe el correo del gestor autenticado
    fun completarVenta(ventaId: String, gestorEmail: String) {
        repo.completarVenta(ventaId, gestorEmail) { exito, msg ->
            _mensaje.value = msg
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}