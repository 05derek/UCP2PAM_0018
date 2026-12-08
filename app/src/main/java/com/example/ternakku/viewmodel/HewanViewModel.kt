package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.api.RetrofitClient
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class HewanState {
    object Loading : HewanState()
    data class Success(val data: List<Hewan>) : HewanState()
    data class Error(val message: String) : HewanState()
}

class HewanViewModel(tokenManager: TokenManager) : ViewModel() {

    private val apiService = RetrofitClient.getApiService(tokenManager)

    private val _hewanState = MutableStateFlow<HewanState>(HewanState.Loading)
    val hewanState: StateFlow<HewanState> = _hewanState
    var selectedHewan: Hewan? = null

    fun fetchHewan() {
        _hewanState.value = HewanState.Loading
        viewModelScope.launch {
            try {
                val response = apiService.getAllHewan()
                if (response.isSuccessful && response.body() != null) {
                    // Tambahkan .data di sini
                    val listHewan = response.body()!!.data
                    _hewanState.value = HewanState.Success(listHewan)
                } else {
                    _hewanState.value = HewanState.Error("Gagal mengambil data hewan")
                }
            } catch (e: Exception) {
                _hewanState.value = HewanState.Error("Koneksi error: ${e.message}")
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            try {
                apiService.deleteHewan(id)
                fetchHewan() // Refresh data setelah hapus
            } catch (e: Exception) {
                // Handle error
            }
        }
    }


    // State untuk menampung status proses (Tambah/Edit)
    private val _actionState = MutableStateFlow<Boolean>(false)
    val actionState: StateFlow<Boolean> = _actionState

    fun createHewan(nama: String, jenis: String, tanggal_lahir: String, harga: Int, status: String) {
        viewModelScope.launch {
            try {
                val newHewan = Hewan(null, nama, jenis, tanggal_lahir, harga, status)
                val response = apiService.createHewan(newHewan)
                if (response.isSuccessful) {
                    _actionState.value = true
                    fetchHewan()
                }
            } catch (e: Exception) { }
        }
    }

    fun updateHewan(id: Int, nama: String, jenis: String, tanggal_lahir: String, harga: Int, status: String) {
        viewModelScope.launch {
            try {
                val updatedHewan = Hewan(id, nama, jenis, tanggal_lahir, harga, status)
                val response = apiService.updateHewan(id, updatedHewan)
                if (response.isSuccessful) {
                    _actionState.value = true
                    fetchHewan()
                }
            } catch (e: Exception) { /* Handle error */ }
        }
    }

    // Reset state setelah selesai
    fun resetActionState() {
        _actionState.value = false
    }
}