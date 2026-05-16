package com.jarvis.autopilot

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.widget.Button
import android.widget.TextView
import android.app.AlertDialog
import com.jarvis.autopilot.services.JarvisMainService
import com.jarvis.autopilot.services.VoiceListenerService

class JarvisMainActivity : AppCompatActivity() {
    
    private val PERMISSION_REQUEST_CODE = 100
    
    private val requiredPermissions = listOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.INTERNET,
        Manifest.permission.SYSTEM_ALERT_WINDOW,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Manifest.permission.QUERY_ALL_PACKAGES
        } else {
            null
        }
    ).filterNotNull().toTypedArray()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        checkAndRequestPermissions()
        setupUI()
        startJarvisServices()
    }
    
    private fun checkAndRequestPermissions() {
        val missingPermissions = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()
        
        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missingPermissions, PERMISSION_REQUEST_CODE)
        }
        
        if (!isAccessibilityServiceEnabled()) {
            showAccessibilityDialog()
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            showOverlayDialog()
        }
    }
    
    private fun setupUI() {
        val statusText = findViewById<TextView>(R.id.status_text)
        val activateButton = findViewById<Button>(R.id.activate_button)
        val settingsButton = findViewById<Button>(R.id.settings_button)
        val stopButton = findViewById<Button>(R.id.stop_button)
        
        statusText.text = "Jarvis-X Autopilot System\nInitializing..."
        
        activateButton.setOnClickListener {
            startVoiceMode()
        }
        
        settingsButton.setOnClickListener {
            openSettings()
        }
        
        stopButton.setOnClickListener {
            stopJarvisServices()
        }
    }
    
    private fun startJarvisServices() {
        val mainServiceIntent = Intent(this, JarvisMainService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(mainServiceIntent)
        } else {
            startService(mainServiceIntent)
        }
        
        val voiceServiceIntent = Intent(this, VoiceListenerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(voiceServiceIntent)
        } else {
            startService(voiceServiceIntent)
        }
        
        val statusText = findViewById<TextView>(R.id.status_text)
        statusText.text = "✓ Jarvis-X Active\n🎙️ Listening for: 'Jarvis Active'\n📡 Status: Online"
    }
    
    private fun startVoiceMode() {
        val voiceIntent = Intent(this, VoiceListenerService::class.java)
        voiceIntent.action = "START_VOICE_MODE"
        startService(voiceIntent)
    }
    
    private fun stopJarvisServices() {
        stopService(Intent(this, JarvisMainService::class.java))
        stopService(Intent(this, VoiceListenerService::class.java))
        val statusText = findViewById<TextView>(R.id.status_text)
        statusText.text = "Jarvis-X Stopped"
    }
    
    private fun openSettings() {
        val settingsIntent = Intent(Settings.ACTION_SETTINGS)
        startActivity(settingsIntent)
    }
    
    private fun isAccessibilityServiceEnabled(): Boolean {
        val accessibilityManager = getSystemService(ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
        return accessibilityManager.isEnabled
    }
    
    private fun showAccessibilityDialog() {
        AlertDialog.Builder(this)
            .setTitle("Enable Accessibility Service")
            .setMessage("Jarvis-X needs Accessibility Service for full automation control.")
            .setPositiveButton("Enable") { _, _ ->
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showOverlayDialog() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AlertDialog.Builder(this)
                .setTitle("Enable Overlay Permission")
                .setMessage("Jarvis-X needs permission to display on top of other apps.")
                .setPositiveButton("Enable") { _, _ ->
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                    startActivity(intent)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            val allGranted = grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (!allGranted) {
                val statusText = findViewById<TextView>(R.id.status_text)
                statusText.text = "⚠️ Some permissions denied.\nJarvis-X may not work fully."
            }
        }
    }
}
