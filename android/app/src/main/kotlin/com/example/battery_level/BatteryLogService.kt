package com.example.battery_level

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Android starts this service when an FCM message arrives, even if the app was swiped away.
 * A data-only message (no "notification" block) is delivered here silently; nothing is shown.
 */
class BatteryLogService : FirebaseMessagingService() {

    // Already runs on a background thread; FCM allows ~20 s, enough for one HTTP call.
    override fun onMessageReceived(message: RemoteMessage) {
        Log.i(TAG, "FCM message received: data=${message.data}, priority=${message.priority}")
        if (message.data["action"] == "log_battery") {
            NotionLogger.logBattery(applicationContext, "push")
        }
    }

    override fun onNewToken(token: String) {
        Log.i(TAG, "New FCM token: $token")
    }
}
