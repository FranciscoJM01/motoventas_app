package com.example.motoventas.data

import com.google.firebase.firestore.FirebaseFirestore

class GestorRepository {

    private val db = FirebaseFirestore.getInstance()

    // 1. Agregar una nueva moto
    fun agregarMoto(modelo: String, precio: Double, stock: Int, result: (Boolean, String?) -> Unit) {
        if (modelo.isBlank() || precio <= 0 || stock < 0) {
            result(false, "Por favor ingresa datos válidos")
            return
        }

        val nuevaMoto = hashMapOf(
            "modelo" to modelo.trim(),
            "precio" to precio,
            "stock" to stock
        )

        db.collection("motos").add(nuevaMoto)
            .addOnSuccessListener { result(true, "Moto agregada correctamente") }
            .addOnFailureListener { result(false, it.localizedMessage ?: "Error al agregar") }
    }

    // 2. Escuchar la lista de ventas registradas
    fun getVentas(onVentasReceived: (List<Venta>) -> Unit) {
        db.collection("ventas")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onVentasReceived(emptyList())
                    return@addSnapshotListener
                }
                val lista = snapshot.documents.mapNotNull { doc ->
                    val venta = doc.toObject(Venta::class.java)
                    venta?.copy(id = doc.id)
                }
                onVentasReceived(lista)
            }
    }

    // 3. Aprobar/Completar una venta guardando el correo del gestor
    fun completarVenta(ventaId: String, gestorEmail: String, result: (Boolean, String?) -> Unit) {
        val ventaRef = db.collection("ventas").document(ventaId)

        db.runTransaction { transaction ->
            val ventaSnapshot = transaction.get(ventaRef)
            val motoId = ventaSnapshot.getString("motoId")
                ?: throw Exception("No se encontró la moto asociada a esta venta")
            val estadoActual = ventaSnapshot.getString("estado") ?: "Pendiente"

            if (estadoActual == "Completada") {
                throw Exception("Esta venta ya fue completada previamente")
            }

            val motoRef = db.collection("motos").document(motoId)
            val motoSnapshot = transaction.get(motoRef)
            val stockActual = motoSnapshot.getLong("stock")?.toInt() ?: 0

            if (stockActual <= 0) {
                throw Exception("No hay suficiente stock para completar la venta")
            }

            transaction.update(motoRef, "stock", stockActual - 1)

            transaction.update(
                ventaRef, mapOf(
                    "estado" to "Completada",
                    "gestorEmail" to gestorEmail
                )
            )
        }.addOnSuccessListener {
            result(true, "Venta completada y stock actualizado correctamente")
        }.addOnFailureListener { exception ->
            result(false, exception.message ?: "Error al procesar la transacción")
        }
    }
}