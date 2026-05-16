package com.jarvis.autopilot.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class TermuxBridgeService : Service() {
    
    companion object {
        const val TAG = "TermuxBridge"
        const val OLLAMA_API = "http://127.0.0.1:11434/api"
    }
    
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()
    
    private val models = listOf("lfm2.5-thinking", "phi", "tinyllama")
    private var currentModelIndex = 0
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "CHECK_BACKEND" -> checkTermuxBackend()
            "SEND_COMMAND" -> {
                val command = intent.getStringExtra("command") ?: return START_STICKY
                sendToOllama(command)
            }
            "PULL_MODELS" -> pullOllamaModels()
            else -> checkTermuxBackend()
        }
        return START_STICKY
    }
    
    private fun checkTermuxBackend() {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("$OLLAMA_API/tags")
                    .get()
                    .build()
                
                val response = httpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    Log.d(TAG, "✓ Ollama Backend Connected\n$body")
                    sendBroadcast(Intent("com.jarvis.BACKEND.CONNECTED").apply {
                        putExtra("response", body)
                    })
                } else {
                    Log.w(TAG, "⚠️ Ollama not responding: ${response.code}")
                    sendBroadcast(Intent("com.jarvis.BACKEND.DISCONNECTED"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "✗ Cannot connect to Ollama: ${e.message}")
                sendBroadcast(Intent("com.jarvis.BACKEND.DISCONNECTED"))
            }
        }
    }
    
    private fun pullOllamaModels() {
        GlobalScope.launch(Dispatchers.IO) {
            models.forEach { model ->
                try {
                    Log.d(TAG, "⬇️  Pulling model: $model")
                    val request = Request.Builder()
                        .url("$OLLAMA_API/pull")
                        .post(
                            JSONObject().apply {
                                put("name", model)
                            }.toString().toRequestBody("application/json".toMediaType())
                        )
                        .build()
                    
                    val response = httpClient.newCall(request).execute()
                    if (response.isSuccessful) {
                        Log.d(TAG, "✓ Model pulled: $model")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error pulling model $model: ${e.message}")
                }
            }
        }
    }
    
    private fun sendToOllama(command: String) {
        GlobalScope.launch(Dispatchers.IO) {
            try {
                val model = models[currentModelIndex % models.size]
                currentModelIndex++
                
                Log.d(TAG, "🤖 Sending to model: $model")
                
                val payload = JSONObject().apply {
                    put("model", model)
                    put("prompt", command)
                    put("stream", false)
                    put("temperature", 0.7)
                }.toString()
                
                val request = Request.Builder()
                    .url("$OLLAMA_API/generate")
                    .post(payload.toRequestBody("application/json".toMediaType()))
                    .build()
                
                val response = httpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    val result = response.body?.string()
                    val json = JSONObject(result)
                    val responseText = json.getString("response")
                    
                    Log.d(TAG, "📝 Response: $responseText")
                    broadcastResult(responseText, model)
                } else {
                    Log.e(TAG, "Error: ${response.code}")
                    broadcastError("Ollama error: ${response.code}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending command: ${e.message}", e)
                broadcastError("Error: ${e.message}")
            }
        }
    }
    
    private fun broadcastResult(result: String, model: String) {
        val resultIntent = Intent("com.jarvis.AI_RESPONSE").apply {
            putExtra("response", result)
            putExtra("model", model)
            putExtra("timestamp", System.currentTimeMillis())
        }
        sendBroadcast(resultIntent)
    }
    
    private fun broadcastError(error: String) {
        val errorIntent = Intent("com.jarvis.AI_ERROR").apply {
            putExtra("error", error)
        }
        sendBroadcast(errorIntent)
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}
