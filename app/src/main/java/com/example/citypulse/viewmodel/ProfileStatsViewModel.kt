package com.example.citypulse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citypulse.data.profile.ProfileStats
import com.example.citypulse.data.profile.ProfileStatsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProfileStatsState(
    val loading: Boolean = false,
    val error: String? = null,
    val stats: ProfileStats = ProfileStats()
)

class ProfileStatsViewModel(
    private val repo: ProfileStatsRepository = ProfileStatsRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileStatsState())
    val state: StateFlow<ProfileStatsState> = _state

    private var job: Job? = null

    fun observe(uid: String) {
        if (uid.isBlank()) return

        job?.cancel()
        _state.value = _state.value.copy(loading = true, error = null)

        job = viewModelScope.launch {
            try {
                repo.observe(uid).collect { stats ->
                    _state.value = _state.value.copy(
                        loading = false,
                        stats = stats,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Failed to observe stats"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        job?.cancel()
    }
}
