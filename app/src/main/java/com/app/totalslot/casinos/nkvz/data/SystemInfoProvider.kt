package com.app.totalslot.casinos.nkvz.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import java.util.Locale

class SystemInfoProvider(private val context: Context) {
    
    fun getOsVersion(): String {
        return "Android ${Build.VERSION.RELEASE}"
    }
    
    fun getLanguage(): String {
        return Locale.getDefault().language
    }
    
    fun getRegion(): String {
        return Locale.getDefault().country
    }
    
    fun getDeviceModel(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL}"
    }
    
    fun getBatteryStatus(): String {
        val batteryStatus = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        
        return when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "NotCharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            else -> "Unknown"
        }
    }
    
    fun getBatteryLevel(): String {
        val batteryStatus = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        
        if (level == -1 || scale == -1) {
            return "0"
        }
        
        val batteryPct = level.toFloat() / scale.toFloat()
        return if (batteryPct >= 1.0f) {
            "1"
        } else {
            batteryPct.toString()
        }
    }
    
    fun buildServerQuery(): String {
        val baseAddress = "https://wallen-eatery.space/a-vdm-8/server.php"
        val params = mapOf(
            "p" to "Jh675eYuunk85",
            "os" to getOsVersion(),
            "lng" to getLanguage(),
            "loc" to getRegion(),
            "devicemodel" to getDeviceModel(),
            "bs" to getBatteryStatus(),
            "bl" to getBatteryLevel()
        )
        
        val queryString = params.entries.joinToString("&") { "${it.key}=${it.value}" }
        return "$baseAddress?$queryString"
    }
}

