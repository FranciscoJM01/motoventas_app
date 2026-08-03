package com.example.motoventas.viewmodel

import androidx.lifecycle.ViewModel
import com.example.motoventas.data.Usuario
import com.example.motoventas.data.Venta
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AdminViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    // Corregido: tipo List<Usuario>
    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios

    private val _historialVentas = MutableStateFlow<List<Venta>>(emptyList())
    val historialVentas: StateFlow<List<Venta>> = _historialVentas

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    init {
        cargarUsuarios()
        cargarHistorialVentas()
    }

    private fun cargarUsuarios() {
        db.collection("usuarios").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                val lista = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Usuario::class.java)?.copy(uid = doc.id)
                }
                _usuarios.value = lista
            }
        }
    }

    private fun cargarHistorialVentas() {
        db.collection("ventas")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    _historialVentas.value = emptyList()
                    return@addSnapshotListener
                }
                val lista = snapshot.documents.mapNotNull { doc ->
                    val venta = doc.toObject(Venta::class.java)
                    venta?.copy(id = doc.id)
                }
                _historialVentas.value = lista
            }
    }

    fun cambiarRolUsuario(uid: String, nuevoRol: String) {
        db.collection("usuarios").document(uid)
            .update("rol", nuevoRol)
            .addOnSuccessListener { _mensaje.value = "Rol actualizado correctamente" }
            .addOnFailureListener { _mensaje.value = "Error al actualizar rol" }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}