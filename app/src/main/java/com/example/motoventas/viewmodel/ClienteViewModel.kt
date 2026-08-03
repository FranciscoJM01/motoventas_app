package com.example.motoventas.viewmodel

import androidx.lifecycle.ViewModel
import com.example.motoventas.dato.ClienteRepository
import com.example.motoventas.data.Moto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ClienteViewModel : ViewModel() {

    private val repo = ClienteRepository()

    private val _motos = MutableStateFlow<List<Moto>>(emptyList())
    val motos: StateFlow<List<Moto>> = _motos

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    init {
        cargarMotos()
    }

    fun cargarMotos() {
        repo.getMotos { lista ->
            _motos.value = lista
        }
    }

    fun comprarMoto(clienteEmail: String, moto: Moto) {
        repo.comprarMoto(clienteEmail, moto) { exito, msg ->
            _mensaje.value = msg
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}