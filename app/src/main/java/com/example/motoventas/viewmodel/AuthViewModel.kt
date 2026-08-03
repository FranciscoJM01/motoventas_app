package com.example.motoventas.viewmodel

import androidx.lifecycle.ViewModel
import com.example.motoventas.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {

    private val repo = AuthRepository()

    private val _state = MutableStateFlow("")
    val state: StateFlow<String> = _state

    private val _userRol = MutableStateFlow("Cliente")
    val userRol: StateFlow<String> = _userRol

    private val _logged = MutableStateFlow(repo.isLogged())
    val logged: StateFlow<Boolean> = _logged

    fun login(email: String, password: String) {
        repo.login(email, password) { success, error, rol ->
            if (success) {
                _userRol.value = rol ?: "Cliente"
                _logged.value = true
                _state.value = "SUCCESS"
            } else {
                _state.value = error ?: "ERROR"
            }
        }
    }

    fun register(email: String, password: String) {
        repo.registerCliente(email, password) { success, error ->
            if (success) {
                _userRol.value = "Cliente"
                _logged.value = true
                _state.value = "SUCCESS"
            } else {
                _state.value = error ?: "ERROR"
            }
        }
    }

    fun logout() {
        repo.logout()
        _logged.value = false
        _userRol.value = "Cliente"
        _state.value = ""
    }

    fun getUserEmail(): String = repo.getCurrentUserEmail()
}