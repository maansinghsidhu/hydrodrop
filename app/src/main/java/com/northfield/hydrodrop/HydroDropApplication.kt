package com.northfield.hydrodrop

import android.app.Application
import com.google.firebase.FirebaseApp

class HydroDropApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val hasGoogleAppId = resources.getIdentifier("google_app_id", "string", packageName) != 0
        if (hasGoogleAppId && FirebaseApp.getApps(this).isEmpty()) {
            runCatching { FirebaseApp.initializeApp(this) }
        }
    }
}
