package com.example.battery_level

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

data class BatteryStatus(val percent: Int, val charging: Boolean)

object BatteryReader {
    fun read(context: Context): BatteryStatus {
        // ACTION_BATTERY_CHANGED is a sticky broadcast: passing a null receiver just
        // returns the latest value without registering anything.
        val sticky: Intent? = context.applicationContext
            .registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        var percent = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        if (percent !in 0..100 && sticky != null) {
            // Some devices don't support the property; fall back to the broadcast.
            val level = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) percent = level * 100 / scale
        }

        val status = sticky?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        return BatteryStatus(percent, charging)
    }
}
