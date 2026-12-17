package com.example.battery_level

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

const val TOPIC = "battery_log"

class MainActivity : FlutterActivity() {
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "battery_logger")
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    // Subscribing lets you send pushes to the topic instead of copying the token.
                    "subscribe" -> FirebaseMessaging.getInstance().subscribeToTopic(TOPIC)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Log.i(TAG, "Subscribed to topic $TOPIC")
                                result.success(TOPIC)
                            } else {
                                result.error("SUBSCRIBE_FAILED", task.exception?.message, null)
                            }
                        }

                    "getToken" -> FirebaseMessaging.getInstance().token
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Log.i(TAG, "FCM token: ${task.result}")
                                result.success(task.result)
                            } else {
                                result.error("TOKEN_FAILED", task.exception?.message, null)
                            }
                        }

                    "logNow" -> Thread {
                        val r = NotionLogger.logBattery(applicationContext, "manual")
                        mainHandler.post {
                            if (r.ok) result.success(r.message)
                            else result.error("NOTION_FAILED", r.message, null)
                        }
                    }.start()

                    else -> result.notImplemented()
                }
            }
    }
}
