package com.jarvis.autopilot.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.jarvis.autopilot.services.TermuxBridgeService

class CommandReceiver : BroadcastReceiver() {
    
    companion object {
        const val TAG = "CommandReceiver"
    }
    
    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            "com.jarvis.ACTIVATED" -> {
                Log.d(TAG, "🎙️ Jarvis activated via broadcast")
                // Handle activation
            }
            "com.jarvis.COMMAND" -> {
                val command = intent.getStringExtra("command") ?: return
                Log.d(TAG, "Command received: $command")
                
                val bridgeIntent = Intent(context, TermuxBridgeService::class.java).apply {
                    action = "SEND_COMMAND"
                    putExtra("command", command)
                }
                context?.startService(bridgeIntent)
            }
        }
    }
}
