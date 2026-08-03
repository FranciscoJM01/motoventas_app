package com.example.motoventas.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun login(email: String, password: String, result: (Boolean, String?, String?) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            result(false, "Por favor llena todos los campos", null)
            return
        }

        try {
            auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: ""
                        // Busca el rol del usuario en Firestore
                        db.collection("usuarios").document(uid).get()
                            .addOnSuccessListener { doc ->
                                val rol = doc.getString("rol") ?: "Cliente"
                                result(true, null, rol)
                            }
                            .addOnFailureListener {
                                result(true, null, "Cliente")
                            }
                    } else {
                        result(false, task.exception?.localizedMessage ?: "Error al iniciar sesión", null)
                    }
                }
        } catch (e: Exception) {
            result(false, e.localizedMessage ?: "Formato de correo o datos inválidos", null)
        }
    }

    fun registerCliente(email: String, password: String, result: (Boolean, String?) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            result(false, "Por favor llena todos los campos")
            return
        }

        try {
            auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: ""
                        // Importante para crear usuario y que  sea cliente
                        val nuevoUsuario = hashMapOf(
                            "email" to email.trim(),
                            "rol" to "Cliente"
                        )
                        db.collection("usuarios").document(uid).set(nuevoUsuario)
                            .addOnSuccessListener { result(true, null) }
                            .addOnFailureListener { result(false, it.message) }
                    } else {
                        result(false, task.exception?.localizedMessage ?: "Error al registrar")
                    }
                }
        } catch (e: Exception) {
            result(false, e.localizedMessage ?: "Formato de datos inválido")
        }
    }

    fun logout() = auth.signOut()

    fun getCurrentUserEmail(): String = auth.currentUser?.email ?: ""

    fun isLogged() = auth.currentUser != null
}