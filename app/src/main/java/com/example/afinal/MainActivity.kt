package com.example.afinal

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.example.afinal.ui.theme.FinalTheme
import com.google.firebase.inappmessaging.FirebaseInAppMessaging

class MainActivity : ComponentActivity() {

    // Запрос разрешений на чтение медиа
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* разрешения получены — MediaStore сам обновится */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Запрашиваем разрешения
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            ))
        } else {
            permissionLauncher.launch(arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            ))
        }

        // Lab 14: Firebase In-App Messaging
        FirebaseInAppMessaging.getInstance().isAutomaticDataCollectionEnabled = true

        setContent {
            FinalTheme {
                GalleryApp()
            }
        }
    }
}