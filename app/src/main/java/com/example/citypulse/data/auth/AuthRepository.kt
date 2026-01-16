package com.example.citypulse.data.auth

import android.app.Activity
import com.example.citypulse.data.profile.ProfileRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val profileRepo: ProfileRepository = ProfileRepository()
) {

    fun currentSession(): UserSession? {
        val u = auth.currentUser ?: return null
        return UserSession(
            uid = u.uid,
            email = u.email ?: "",
            name = u.displayName ?: "User"
        )
    }

    fun currentUid(): String? = auth.currentUser?.uid

    suspend fun signIn(email: String, password: String): UserSession {
        auth.signInWithEmailAndPassword(email, password).await()
        return currentSession() ?: throw IllegalStateException("Login sukses tapi session null")
    }

    suspend fun register(name: String, email: String, password: String): UserSession {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user ?: throw IllegalStateException("Register sukses tapi user null")

        // set displayName (FirebaseAuth user profile)
        val req = UserProfileChangeRequest.Builder()
            .setDisplayName(name)
            .build()
        user.updateProfile(req).await()

        // simpan juga ke Firestore (profile/users)
        profileRepo.upsertProfile(uid = user.uid, fullName = name, email = user.email ?: email)

        return currentSession() ?: UserSession(uid = user.uid, email = user.email ?: email, name = name)
    }

    // ✅ Google Sign-In via idToken dari GoogleSignInAccount.idToken
    suspend fun signInWithGoogleIdToken(idToken: String): UserSession {
        val cred = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(cred).await()
        return currentSession() ?: throw IllegalStateException("Google login sukses tapi session null")
    }

    // ✅ Apple Sign-In (web flow) via OAuthProvider

    suspend fun signInWithApple(activity: Activity): UserSession {
        val provider = OAuthProvider.newBuilder("apple.com")
            .setScopes(listOf("email", "name"))
            .build()

        // mulai flow oauth (browser/custom tabs)
        auth.startActivityForSignInWithProvider(activity, provider).await()

        return currentSession() ?: throw IllegalStateException("Apple login sukses tapi session null")
    }

    suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    fun signOut() {
        auth.signOut()
    }
}
