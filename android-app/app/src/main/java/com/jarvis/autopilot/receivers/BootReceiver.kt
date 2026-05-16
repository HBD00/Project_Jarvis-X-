package com.jarvis.autopilot.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.jarvis.autopilot.services.JarvisMainService

class BootReceiver : BroadcastReceiver() {
    
    companion object {
        const val TAG = "BootReceiver"
    }
    
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d(TAG, "📱 Device boot detected - Starting Jarvis-X...")
            
            val startIntent = Intent(context, JarvisMainService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context?.startForegroundService(startIntent)
            } else {
                context?.startService(startIntent)
            }
        }
    }
}
