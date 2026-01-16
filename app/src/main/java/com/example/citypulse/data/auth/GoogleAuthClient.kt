package com.example.citypulse.data.auth

import android.app.Activity
import android.content.Context
import com.example.citypulse.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions

class GoogleAuthClient(context: Context) {
    private val appCtx = context.applicationContext

    fun client(): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            // default_web_client_id harus berasal dari google-services
            .requestIdToken(appCtx.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        return GoogleSignIn.getClient(appCtx, gso)
    }
}
