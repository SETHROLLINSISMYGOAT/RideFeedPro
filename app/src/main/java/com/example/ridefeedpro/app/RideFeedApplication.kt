package com.example.ridefeedpro.app

import android.app.Application

class RideFeedApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase init automatically works
    }
}