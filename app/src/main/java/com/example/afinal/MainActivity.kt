package com.example.afinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.afinal.ui.theme.FinalTheme
import com.google.firebase.inappmessaging.FirebaseInAppMessaging

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Lab 14: Firebase In-App Messaging — enable automatic display
        FirebaseInAppMessaging.getInstance().isAutomaticDataCollectionEnabled = true

        setContent {
            FinalTheme {
                GalleryApp()
            }
        }
    }
}
