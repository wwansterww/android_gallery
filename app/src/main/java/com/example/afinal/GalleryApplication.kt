package com.example.afinal

import android.app.Application
import com.example.afinal.data.repository.MediaRepositoryImpl
import com.example.afinal.di.appModules
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.yandex.mapkit.MapKitFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GalleryApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Firebase init (Labs 11-14)
        FirebaseApp.initializeApp(this)

        // Yandex MapKit init (Lab 6) — replace with your actual API key
        MapKitFactory.setApiKey("497cd1f1-4c18-4ae3-b2c7-fdeaeaea46de")
        MapKitFactory.initialize(this)

        // Koin DI init (Labs 3-4)
        startKoin {
            androidContext(this@GalleryApplication)
            modules(appModules)
        }

        // Seed DB on first launch
        CoroutineScope(Dispatchers.IO).launch {
            (get<com.example.afinal.domain.repository.MediaRepository>() as? MediaRepositoryImpl)
                ?.seedIfEmpty()
        }

        // Firebase Cloud Messaging token (for In-App Messaging, Lab 14)
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                // Log token or send to backend if needed
                android.util.Log.d("FCM", "Token: $token")
            }
        }
    }
}
