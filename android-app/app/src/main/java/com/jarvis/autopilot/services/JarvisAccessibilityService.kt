package com.jarvis.autopilot.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class JarvisAccessibilityService : AccessibilityService() {
    
    companion object {
        const val TAG = "JarvisAccessibility"
    }
    
    private lateinit var commandReceiver: BroadcastReceiver
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Accessibility Service Connected ✓")
        
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPES_ALL_MASK
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 100
        }
        setServiceInfo(info)
        
        registerCommandReceiver()
    }
    
    private fun registerCommandReceiver() {
        commandReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    "com.jarvis.COMMAND.OPEN_APP" -> {
                        val appName = intent.getStringExtra("app_name")
                        openApp(appName)
                    }
                    "com.jarvis.COMMAND.LAUNCH_URL" -> {
                        val url = intent.getStringExtra("url")
                        launchUrl(url)
                    }
                    "com.jarvis.COMMAND.BACK" -> performBackAction()
                    "com.jarvis.COMMAND.HOME" -> performGlobalAction(GLOBAL_ACTION_HOME)
                    "com.jarvis.COMMAND.RECENTS" -> performGlobalAction(GLOBAL_ACTION_RECENTS)
                }
            }
        }
        
        registerReceiver(commandReceiver, IntentFilter().apply {
            addAction("com.jarvis.COMMAND.OPEN_APP")
            addAction("com.jarvis.COMMAND.LAUNCH_URL")
            addAction("com.jarvis.COMMAND.BACK")
            addAction("com.jarvis.COMMAND.HOME")
            addAction("com.jarvis.COMMAND.RECENTS")
        }, Context.RECEIVER_EXPORTED)
    }
    
    private fun openApp(appName: String?) {
        if (appName.isNullOrEmpty()) return
        
        val packageManager = packageManager
        val intent = packageManager.getLaunchIntentForPackage(appName)
        if (intent != null) {
            startActivity(intent)
            Log.d(TAG, "Opened app: $appName ✓")
        }
    }
    
    private fun launchUrl(url: String?) {
        if (url.isNullOrEmpty()) return
        
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = android.net.Uri.parse(url)
        }
        startActivity(intent)
        Log.d(TAG, "Launched URL: $url ✓")
    }
    
    private fun performBackAction() {
        performGlobalAction(GLOBAL_ACTION_BACK)
        Log.d(TAG, "Back button pressed ✓")
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Handle accessibility events
    }
    
    override fun onInterrupt() {
        Log.d(TAG, "Accessibility Service Interrupted")
    }
    
    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(commandReceiver)
        } catch (e: Exception) {
            Log.e(TAG, "Error unregistering receiver", e)
        }
    }
}
