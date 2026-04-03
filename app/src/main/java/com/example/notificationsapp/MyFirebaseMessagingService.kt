package com.example.notificationsapp

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        remoteMessage.notification?.let {
            NotificationHelper.showFcmNotification(this, it.title ?: "Cloud Reminder", it.body ?: "")
        } ?: remoteMessage.data["title"]?.let { title ->
            NotificationHelper.showFcmNotification(this, title, remoteMessage.data["body"] ?: "")
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New token: $token")
    }
}
