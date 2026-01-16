package com.example.citypulse.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citypulse.data.auth.AuthRepository
import com.example.citypulse.data.auth.UserSession
import com.example.citypulse.data.users.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val loading: Boolean = false,
    val error: String? = null,
    val session: UserSession? = null,
    val success: Boolean = false,
    val message: String? = null,

    // ✅ onboarding flag
    val needsOnboarding: Boolean = false
)

class AuthViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val userRepo: UserRepository = UserRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState(session = authRepo.currentSession()))
    val state: StateFlow<AuthState> = _state

    init {
        // ✅ kalau sudah ada session (auto login), tentukan apakah onboarding perlu
        val sess = authRepo.currentSession()
        if (sess != null) {
            viewModelScope.launch {
                try {
                    val onboarded = userRepo.isOnboardingDone(sess.uid)
                    _state.value = _state.value.copy(
                        session = sess,
                        needsOnboarding = !onboarded
                    )
                } catch (_: Exception) {
                    // kalau gagal read, biarkan false dulu
                }
            }
        }
    }

    // ===== helpers untuk NavGraph =====
    fun currentUid(): String? = _state.value.session?.uid ?: authRepo.currentSession()?.uid
    fun isLoggedIn(): Boolean = _state.value.session != null || authRepo.currentSession() != null

    // ===== UI helpers =====
    fun consumeSuccess() {
        _state.value = _state.value.copy(success = false)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearMessage() {
        _state.value = _state.value.copy(message = null)
    }

    // ✅ dipanggil saat user klik "Get Started" di onboarding
    fun finishOnboarding() {
        val uid = currentUid() ?: return
        viewModelScope.launch {
            try {
                userRepo.setOnboardingDone(uid)
                _state.value = _state.value.copy(needsOnboarding = false)
            } catch (_: Exception) {
                // kalau gagal, bisa coba lagi nanti
            }
        }
    }

    // ===== auth actions =====
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null,
                message = null,
                success = false
            )
            try {
                val session = authRepo.signIn(email.trim(), password)

                val uid = session.uid
                val emailReal = session.email.ifBlank { email.trim() }

                // Ambil fullName dari Firestore users/{uid}
                val fullName = userRepo.getFullName(uid)
                    ?: session.name.takeIf { it.isNotBlank() }
                    ?: emailReal.substringBefore("@").replaceFirstChar { it.titlecase() }

                // Pastikan users/{uid} ada (merge)
                userRepo.upsertUser(uid = uid, email = emailReal, fullName = fullName)

                // ✅ cek onboarding done
                val onboarded = userRepo.isOnboardingDone(uid)

                _state.value = _state.value.copy(
                    loading = false,
                    session = UserSession(uid = uid, email = emailReal, name = fullName),
                    success = true,
                    needsOnboarding = !onboarded
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Login gagal"
                )
            }
        }
    }

    fun register(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null,
                message = null,
                success = false
            )
            try {
                val nameClean = fullName.trim()
                val emailClean = email.trim()

                val session = authRepo.register(nameClean, emailClean, password)
                val uid = session.uid
                val emailReal = session.email.ifBlank { emailClean }

                // ✅ akun baru: set onboardingDone=false
                userRepo.upsertUser(
                    uid = uid,
                    email = emailReal,
                    fullName = nameClean,
                    onboardingDone = false
                )

                _state.value = _state.value.copy(
                    loading = false,
                    session = UserSession(uid = uid, email = emailReal, name = nameClean),
                    success = true,
                    needsOnboarding = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Register gagal"
                )
            }
        }
    }

    fun signOut() {
        authRepo.signOut()
        _state.value = AuthState(session = null)
    }

    // ===== social sign-in =====
    fun signInGoogle(idToken: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, message = null, success = false)
            try {
                val session = authRepo.signInWithGoogleIdToken(idToken)

                val fullName = userRepo.getFullName(session.uid)
                    ?: session.name.takeIf { it.isNotBlank() }
                    ?: session.email.substringBefore("@").replaceFirstChar { it.titlecase() }

                userRepo.upsertUser(uid = session.uid, email = session.email, fullName = fullName)

                _state.value = _state.value.copy(
                    loading = false,
                    session = UserSession(session.uid, session.email, fullName),
                    success = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Google login gagal")
            }
        }
    }

    fun signInApple(activity: Activity) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, message = null, success = false)
            try {
                val session = authRepo.signInWithApple(activity)

                val fullName = userRepo.getFullName(session.uid)
                    ?: session.name.takeIf { it.isNotBlank() }
                    ?: "User"

                userRepo.upsertUser(uid = session.uid, email = session.email, fullName = fullName)

                _state.value = _state.value.copy(
                    loading = false,
                    session = UserSession(session.uid, session.email, fullName),
                    success = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Apple login gagal")
            }
        }
    }


    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, message = null)
            try {
                authRepo.sendPasswordReset(email.trim())
                _state.value = _state.value.copy(
                    loading = false,
                    message = "Reset link sent to ${email.trim()}"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Failed to send reset link"
                )
            }
        }
    }
}
