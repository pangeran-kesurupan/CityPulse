package com.example.citypulse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citypulse.data.complaints.Complaint
import com.example.citypulse.data.complaints.ComplaintRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ComplaintsState(
    val loading: Boolean = false,
    val error: String? = null,
    val items: List<Complaint> = emptyList(),
    val selectedStatus: String = "All",
    val created: Boolean = false
)

class ComplaintsViewModel(
    private val repo: ComplaintRepository = ComplaintRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ComplaintsState())
    val state: StateFlow<ComplaintsState> = _state

    private var observeJob: Job? = null

    /** ✅ Realtime observe (status ikut selectedStatus) */
    fun observe(uid: String) {
        if (uid.isBlank()) return

        observeJob?.cancel()
        _state.value = _state.value.copy(loading = true, error = null)

        val status = _state.value.selectedStatus

        observeJob = viewModelScope.launch {
            try {
                repo.observe(uid, status).collect { items ->
                    _state.value = _state.value.copy(
                        loading = false,
                        items = items,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Failed to observe complaints"
                )
            }
        }
    }

    /** ✅ Ganti tab -> update filter -> observe lagi */
    fun setFilter(uid: String, status: String) {
        _state.value = _state.value.copy(selectedStatus = status)
        observe(uid)
    }

    /** (Opsional) Manual load sekali (kalau kamu masih butuh) */
    fun load(uid: String) {
        if (uid.isBlank()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val items = repo.load(uid, _state.value.selectedStatus)
                _state.value = _state.value.copy(loading = false, items = items)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Gagal load complaints"
                )
            }
        }
    }

    /** ✅ Create complaint -> set created true (UI popBackStack) */
    fun create(uid: String, title: String, category: String, description: String) {
        if (uid.isBlank()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, created = false)
            try {
                repo.create(uid, title, category, description)
                _state.value = _state.value.copy(loading = false, created = true)
                // listener observe akan otomatis menangkap item baru
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Gagal membuat complaint"
                )
            }
        }
    }

    fun consumeCreated() {
        _state.value = _state.value.copy(created = false)
    }

    /** ✅ Update status -> biarkan realtime listener yang update list */
    fun updateStatus(uid: String, complaintId: String, newStatus: String) {
        viewModelScope.launch {
            try {
                repo.updateStatus(complaintId, newStatus)
                // Tidak perlu load(); realtime listener akan update otomatis.
                // Tapi kalau tab sekarang "Open" dan status jadi "Resolved",
                // observe yang aktif akan otomatis menghilangkan item dari list.
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message ?: "Gagal update status")
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    override fun onCleared() {
        super.onCleared()
        observeJob?.cancel()
    }
}
