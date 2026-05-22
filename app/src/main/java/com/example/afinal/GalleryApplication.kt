package com.example.afinal

import android.app.Application
import com.example.afinal.di.appModules
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.yandex.mapkit.MapKitFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GalleryApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Firebase init (Labs 11-14)
        FirebaseApp.initializeApp(this)

        // Yandex MapKit init (Lab 6)
        MapKitFactory.setApiKey("497cd1f1-4c18-4ae3-b2c7-fdeaeaea46de")
        MapKitFactory.initialize(this)

        // Koin DI init (Labs 3-4)
        startKoin {
            androidContext(this@GalleryApplication)
            modules(appModules)
        }

        // Firebase Cloud Messaging token (Lab 14)
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                android.util.Log.d("FCM", "Token: ${task.result}")
            }
        }
    }
}