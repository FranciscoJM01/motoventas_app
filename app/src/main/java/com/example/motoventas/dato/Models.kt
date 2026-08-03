package com.example.motoventas.data

data class Usuario(
    val uid: String = "",
    val email: String = "",
    val rol: String = "Cliente"
)

data class Moto(
    val id: String = "",
    val modelo: String = "",
    val precio: Double = 0.0,
    val stock: Int = 0
)

data class Venta(
    val id: String = "",
    val motoId: String = "",
    val motoModelo: String = "",
    val clienteUid: String = "",
    val clienteEmail: String = "",
    val gestorUid: String = "",
    val gestorEmail: String = "",
    val total: Double = 0.0,
    val estado: String = "Pendiente",
    val fecha: String = ""
)