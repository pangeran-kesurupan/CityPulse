package com.example.citypulse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citypulse.data.profile.ProfileRepository
import com.example.citypulse.data.profile.UserProfile
import com.example.citypulse.data.stats.StatsRepository
import com.example.citypulse.data.stats.UserStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProfileState(
    val loading: Boolean = false,
    val error: String? = null,
    val profile: UserProfile? = null,
    val stats: UserStats = UserStats()
)

class ProfileViewModel(
    private val profileRepo: ProfileRepository = ProfileRepository(),
    private val statsRepo: StatsRepository = StatsRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state

    fun load(uid: String) {
        if (uid.isBlank()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val p = profileRepo.load(uid)
                val s = statsRepo.load(uid)
                _state.value = ProfileState(profile = p, stats = s)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Gagal load profile"
                )
            }
        }
    }
}
