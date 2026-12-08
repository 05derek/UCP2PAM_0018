package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tenakku.utils.ErrorParser
import com.example.ternakku.data.api.RetrofitClient
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.utils.TokenManager
import com.example.ternakku.utils.Validator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(private val tokenManager: TokenManager) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val apiService = RetrofitClient.getApiService(tokenManager)

    fun login(email: String, password: String) {
        // 1. VALIDASI LOKAL (Mencegah request jika form jelas-jelas salah)
        if (!Validator.isValidEmail(email)) {
            _authState.value = AuthState.Error("Format email tidak valid")
            return
        }
        if (!Validator.isValidPassword(password)) {
            _authState.value = AuthState.Error("Password minimal 8 karakter")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = apiService.login(LoginRequest(email, password))

                if (response.isSuccessful && response.body() != null) {
                    // Simpan token dengan aman
                    response.body()?.token?.let { tokenManager.saveToken(it) }
                    _authState.value = AuthState.Success
                } else {
                    // 2. TANGKAP ERROR ASLI DARI BACKEND
                    val errorMsg = ErrorParser.getErrorMessage(response)
                    _authState.value = AuthState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Koneksi error: ${e.message}")
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        // 1. VALIDASI LOKAL
        if (username.isBlank()) {
            _authState.value = AuthState.Error("Username tidak boleh kosong")
            return
        }
        if (!Validator.isValidEmail(email)) {
            _authState.value = AuthState.Error("Format email tidak valid")
            return
        }
        if (!Validator.isValidPassword(password)) {
            _authState.value = AuthState.Error("Password minimal 8 karakter")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = apiService.register(RegisterRequest(username, email, password))

                if (response.isSuccessful) {
                    // Jika register sukses, arahkan user untuk login
                    _authState.value = AuthState.Success
                } else {
                    // 2. TANGKAP ERROR ASLI DARI BACKEND (Ganti pesan hardcode)
                    val errorMsg = ErrorParser.getErrorMessage(response)
                    _authState.value = AuthState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Koneksi error: ${e.message}")
            }
        }
    }

    // Fungsi untuk mereset state agar pesan error tidak nyangkut saat pindah screen
    fun resetState() {
        _authState.value = AuthState.Idle
    }
}