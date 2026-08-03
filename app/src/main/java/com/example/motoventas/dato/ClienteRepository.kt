package com.example.motoventas.dato

import com.example.motoventas.data.Moto
import com.google.firebase.firestore.FirebaseFirestore

class ClienteRepository {

    private val db = FirebaseFirestore.getInstance()


    fun getMotos(onMotosReceived: (List<Moto>) -> Unit) {
        db.collection("motos")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onMotosReceived(emptyList())
                    return@addSnapshotListener
                }
                val lista = snapshot.documents.mapNotNull { doc ->
                    val moto = doc.toObject(Moto::class.java)
                    moto?.copy(id = doc.id)
                }
                onMotosReceived(lista)
            }
    }


    fun comprarMoto(clienteEmail: String, moto: Moto, result: (Boolean, String?) -> Unit) {
        if (moto.stock <= 0) {
            result(false, "Esta moto no tiene stock disponible")
            return
        }

        val nuevaVenta = hashMapOf(
            "motoId" to moto.id,
            "clienteEmail" to clienteEmail,
            "motoModelo" to moto.modelo,
            "total" to moto.precio,
            "estado" to "Pendiente"
        )

        db.collection("ventas").add(nuevaVenta)
            .addOnSuccessListener {
                result(true, "¡Solicitud de compra enviada!")
            }
            .addOnFailureListener {
                result(false, it.localizedMessage ?: "Error al realizar la compra")
            }
    }
}