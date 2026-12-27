package com.example

import android.app.Application
import com.example.data.repository.FirestoreRepository

class AniDonghuaApp : Application() {
    val firestoreRepository: FirestoreRepository by lazy {
        FirestoreRepository(this)
    }

    override fun onCreate() {
        super.onCreate()
    }
}
