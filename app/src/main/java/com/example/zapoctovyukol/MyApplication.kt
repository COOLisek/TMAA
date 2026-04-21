package com.example.zapoctovyukol

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.example.zapoctovyukol.core.database.AppDatabase
import com.example.zapoctovyukol.futures.categorylist.data.CategoryRepository

class MyApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { CategoryRepository(database.categoryDao()) }

    override fun onCreate() {
        super.onCreate()
        val notificationChannel = NotificationChannel(
            "notification_channel_tomas",
            "Notification",
            NotificationManager.IMPORTANCE_HIGH
        )
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        // Setting up the channel
        notificationManager.createNotificationChannel(notificationChannel)
    }
}