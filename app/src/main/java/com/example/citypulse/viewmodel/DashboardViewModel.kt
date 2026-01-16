package com.example.citypulse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citypulse.data.dashboard.DashboardData
import com.example.citypulse.data.dashboard.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardState(
    val loading: Boolean = false,
    val error: String? = null,
    val data: DashboardData = DashboardData()
)

class DashboardViewModel(
    private val repo: DashboardRepository = DashboardRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state

    fun loadGlobal() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val data = repo.loadGlobalDashboard()
                _state.value = _state.value.copy(loading = false, data = data)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Gagal load dashboard global"
                )
            }
        }
    }

    fun load(uid: String) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val data = repo.loadDashboard(uid)
                _state.update { it.copy(loading = false, data = data) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "Gagal load dashboard") }
            }
        }
    }
}
