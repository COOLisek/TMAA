package com.example.zapoctovyukol.core

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.example.zapoctovyukol.R
import kotlin.random.Random

class NotificationHandler(private val context: Context) {
    private val notificationManager = context.getSystemService(NotificationManager::class.java)
    private val notificationChannelID = "notification_channel_tomas"


    fun vypisNotifikaci(Title: String, Text: String) {
        val notification = NotificationCompat.Builder(context, notificationChannelID)
            .setContentTitle(Title)
            .setContentText(Text)
            .setSmallIcon(R.drawable.outline_circle_notifications_24)
            .setPriority(NotificationManager.IMPORTANCE_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(Random.nextInt(), notification)
    }
}
