# 🏍️ MotoVentas - App de Gestión y Venta de Motocicletas

**MotoVentas** es una aplicación móvil nativa para Android diseñada para gestionar el catálogo, las solicitudes de compra y el control de inventario de una tienda de motocicletas en tiempo real. 

El sistema implementa un control de acceso basado en roles (**Cliente**, **Gestor/Vendedor** y **Administrador**) y utiliza **Firebase** como infraestructura en la nube.

---

## 📱 Funcionalidades por Rol

### 🛒 Cliente
* **Catálogo en tiempo real:** Explora las motocicletas disponibles con su precio y stock.
* **Solicitud de compra:** Envía órdenes de compra en tiempo real validando la disponibilidad en inventario.

### 💼 Gestor / Vendedor
* **Control de inventario:** Añade nuevos modelos de motocicletas especificando precio y stock inicial.
* **Aprobación de ventas:** Aprueba solicitudes de compra pendientes mediante transacciones atómicas que descuentan el stock automáticamente y vinculan al gestor responsable.

### 🛡️ Administrador
* **Control de usuarios:** Visualiza el listado completo de usuarios registrados y modifica sus roles dentro de la plataforma.
* **Historial global:** Consulta la bitácora completa de ventas realizadas en la aplicación.

---

## 🛠️ Arquitectura y Tecnologías

El proyecto fue desarrollado siguiendo las mejores prácticas de desarrollo en Android recomendado por Google:

* **Lenguaje:** [Kotlin](https://kotlinlang.org/)
* **Arquitectura:** MVVM (Model-View-ViewModel) con arquitectura limpia por capas (`data`, `viewmodel`, `ui`).
* **Manejo de Estado Reactivo:** `StateFlow` y `MutableStateFlow` (Corrutinas de Kotlin).
* **Backend como Servicio (BaaS):** 
  * **Firebase Auth:** Autenticación segura de usuarios.
  * **Firebase Firestore:** Base de datos NoSQL con sincronización en tiempo real (`addSnapshotListener`) y transacciones atómicas (`runTransaction`).

---

## 📂 Estructura del Proyecto

```text
com.example.motoventas/
├── data/ / dato/        # Modelos de datos (Moto, Venta, Usuario) y Repositorios con Firebase
├── viewmodel/           # ViewModels con flujos de estado para cada rol (Auth, Cliente, Gestor, Admin)
└── ui/                  # Componentes de la interfaz de usuario (Vistas y Pantallas)
