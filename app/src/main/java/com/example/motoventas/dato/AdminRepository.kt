package com.example.motoventas.data

import com.google.firebase.firestore.FirebaseFirestore

class AdminRepository {

    private val db = FirebaseFirestore.getInstance()

    // 1. Obtener la lista de usuarios en tiempo real desde Firestore
    fun getUsuarios(onUsuariosReceived: (List<Usuario>) -> Unit) {
        db.collection("usuarios")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onUsuariosReceived(emptyList())
                    return@addSnapshotListener
                }
                val lista = snapshot.documents.mapNotNull { doc ->
                    val usuario = doc.toObject(Usuario::class.java)
                    usuario?.copy(uid = doc.id)
                }
                onUsuariosReceived(lista)
            }
    }

    // 2. Cambiar el rol de un usuario en Firestore
    fun cambiarRolUsuario(uid: String, nuevoRol: String, result: (Boolean, String?) -> Unit) {
        if (uid.isBlank()) {
            result(false, "ID de usuario inválido")
            return
        }

        db.collection("usuarios").document(uid)
            .update("rol", nuevoRol)
            .addOnSuccessListener {
                result(true, "Rol actualizado a $nuevoRol")
            }
            .addOnFailureListener {
                result(false, it.localizedMessage ?: "Error al cambiar el rol")
            }
    }
}