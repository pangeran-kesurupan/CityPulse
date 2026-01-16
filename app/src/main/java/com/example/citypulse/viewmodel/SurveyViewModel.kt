package com.example.citypulse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citypulse.data.surveys.Survey
import com.example.citypulse.data.surveys.SurveyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SurveyState(
    val loading: Boolean = false,
    val error: String? = null,
    val created: Boolean = false,
    val items: List<Survey> = emptyList()
)

class SurveyViewModel(
    private val repo: SurveyRepository = SurveyRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(SurveyState())
    val state: StateFlow<SurveyState> = _state

    private var observeJob: Job? = null

    fun create(
        uid: String,
        service: String,
        region: String,
        rating: Int,
        tags: List<String>,
        comment: String
    ) {
        if (uid.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, created = false) }
            try {
                repo.createSurvey(uid, service, region, rating, tags, comment)
                _state.update { it.copy(loading = false, created = true) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "Gagal submit survey") }
            }
        }
    }

    /** ✅ REALTIME: dipakai di HistoryScreen */
    fun observe(uid: String) {
        if (uid.isBlank()) return

        observeJob?.cancel()
        _state.update { it.copy(loading = true, error = null) }

        observeJob = viewModelScope.launch {
            try {
                repo.observeByUid(uid).collect { list ->
                    _state.update { it.copy(loading = false, items = list, error = null) }
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "Gagal observe history") }
            }
        }
    }

    /** (opsional) load sekali (tanpa realtime) */
    fun loadOnce(uid: String) {
        if (uid.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val list = repo.listSurveysByUid(uid)
                _state.update { it.copy(loading = false, items = list, error = null) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "Gagal load history") }
            }
        }
    }

    fun consumeCreated() {
        _state.update { it.copy(created = false) }
    }

    override fun onCleared() {
        super.onCleared()
        observeJob?.cancel()
    }
}
