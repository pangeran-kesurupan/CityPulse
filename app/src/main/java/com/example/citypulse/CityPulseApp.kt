package com.example.citypulse

import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

class CityPulseApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // ✅ Firestore offline persistence (cache otomatis)
        val db = FirebaseFirestore.getInstance()
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        db.firestoreSettings = settings
    }
}
