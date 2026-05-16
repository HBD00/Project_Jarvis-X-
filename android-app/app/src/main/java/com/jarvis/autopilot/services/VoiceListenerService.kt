package com.jarvis.autopilot.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import android.speech.RecognizerIntent
import android.util.Log
import java.util.Locale

class VoiceListenerService : Service(), RecognitionListener {
    
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false
    
    companion object {
        const val TAG = "VoiceListener"
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isListening) {
            startListening()
        }
        return START_STICKY
    }
    
    private fun startListening() {
        try {
            if (SpeechRecognizer.isRecognitionAvailable(this)) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                    setRecognitionListener(this@VoiceListenerService)
                    startListening(createRecognitionIntent())
                    isListening = true
                }
                Log.d(TAG, "✓ Voice listener started")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting voice listener", e)
        }
    }
    
    private fun createRecognitionIntent() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().language)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
    }
    
    override fun onReadyForSpeech(params: android.os.Bundle?) {
        Log.d(TAG, "Ready for speech input")
    }
    
    override fun onBeginningOfSpeech() {
        Log.d(TAG, "🎙️ Speech detected")
    }
    
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    
    override fun onError(error: Int) {
        Log.e(TAG, "Voice recognition error: $error")
        if (isListening) {
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                startListening()
            }, 1000)
        }
    }
    
    override fun onResults(results: android.os.Bundle?) {
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        if (!matches.isNullOrEmpty()) {
            val topResult = matches[0].lowercase(Locale.getDefault())
            Log.d(TAG, "Recognized: $topResult")
            
            if (topResult.contains("jarvis") || topResult.contains("active")) {
                activateJarvis()
            }
        }
        
        if (isListening) {
            startListening()
        }
    }
    
    override fun onPartialResults(partialResults: android.os.Bundle?) {}
    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
    
    private fun activateJarvis() {
        Log.d(TAG, "🔴 JARVIS ACTIVATED!")
        sendBroadcast(Intent("com.jarvis.ACTIVATED"))
        
        val hudIntent = Intent(this, JarvisMainService::class.java).apply {
            action = "SHOW_HUD"
        }
        startService(hudIntent)
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
        isListening = false
    }
}
