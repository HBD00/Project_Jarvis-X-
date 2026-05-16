#!/usr/bin/env python3

"""
Jarvis-X Termux Backend
Local Ollama Integration + Command Router
"""

import subprocess
import json
import os
import sys
import time
import logging
from flask import Flask, request, jsonify
import requests

# Setup logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger("JarvisBackend")

# Configuration
OLLAMA_URL = "http://localhost:11434"
MODELS = ["lfm2.5-thinking", "phi", "tinyllama"]
FLASK_PORT = 5000

app = Flask(__name__)

class OllamaManager:
    def __init__(self):
        self.current_model_idx = 0
        self.models = MODELS
    
    def check_connection(self):
        try:
            response = requests.get(f"{OLLAMA_URL}/api/tags", timeout=5)
            return response.status_code == 200
        except:
            return False
    
    def get_next_model(self):
        model = self.models[self.current_model_idx % len(self.models)]
        self.current_model_idx += 1
        return model
    
    def generate(self, prompt: str, model: str = None):
        if not model:
            model = self.get_next_model()
        
        try:
            logger.info(f"🤖 Generating with {model}: {prompt[:50]}...")
            
            payload = {
                "model": model,
                "prompt": prompt,
                "stream": False,
                "temperature": 0.7
            }
            
            response = requests.post(
                f"{OLLAMA_URL}/api/generate",
                json=payload,
                timeout=120
            )
            
            if response.status_code == 200:
                data = response.json()
                result = data.get("response", "")
                logger.info(f"✓ Generated response ({model})")
                return {"success": True, "response": result, "model": model}
            else:
                logger.error(f"❌ Ollama error: {response.status_code}")
                return {"success": False, "error": f"HTTP {response.status_code}"}
        
        except Exception as e:
            logger.error(f"Error: {str(e)}")
            return {"success": False, "error": str(e)}

ollama_manager = OllamaManager()

@app.route("/api/health", methods=["GET"])
def health():
    connected = ollama_manager.check_connection()
    return jsonify({
        "status": "healthy" if connected else "disconnected",
        "ollama_connected": connected,
        "models": MODELS
    })

@app.route("/api/generate", methods=["POST"])
def generate():
    data = request.json
    prompt = data.get("prompt", "")
    model = data.get("model", None)
    
    if not prompt:
        return jsonify({"success": False, "error": "No prompt provided"}), 400
    
    result = ollama_manager.generate(prompt, model)
    return jsonify(result)

@app.route("/api/models", methods=["GET"])
def list_models():
    try:
        response = requests.get(f"{OLLAMA_URL}/api/tags", timeout=5)
        if response.status_code == 200:
            return jsonify(response.json())
        else:
            return jsonify({"error": "Cannot fetch models"}), 500
    except Exception as e:
        return jsonify({"error": str(e)}), 500

@app.route("/api/pull-model", methods=["POST"])
def pull_model():
    data = request.json
    model = data.get("model", "")
    
    if not model:
        return jsonify({"success": False, "error": "No model specified"}), 400
    
    try:
        logger.info(f"⬇️  Pulling model: {model}")
        response = requests.post(
            f"{OLLAMA_URL}/api/pull",
            json={"name": model},
            timeout=600
        )
        
        if response.status_code == 200:
            logger.info(f"✓ Model pulled: {model}")
            return jsonify({"success": True, "model": model})
        else:
            return jsonify({"success": False, "error": f"HTTP {response.status_code}"}), 500
    
    except Exception as e:
        logger.error(f"Pull error: {str(e)}")
        return jsonify({"success": False, "error": str(e)}), 500

@app.route("/api/command", methods=["POST"])
def handle_command():
    data = request.json
    command = data.get("command", "")
    cmd_type = data.get("type", "query")
    
    if cmd_type == "query":
        result = ollama_manager.generate(command)
        return jsonify(result)
    
    elif cmd_type == "system":
        try:
            output = subprocess.check_output(command, shell=True, text=True, timeout=30)
            return jsonify({"success": True, "output": output})
        except Exception as e:
            return jsonify({"success": False, "error": str(e)}), 500
    
    else:
        return jsonify({"success": False, "error": "Unknown command type"}), 400

def setup_models():
    """Pull required models"""
    logger.info("📦 Setting up Ollama models...")
    for model in MODELS:
        try:
            response = requests.post(
                f"{OLLAMA_URL}/api/pull",
                json={"name": model},
                timeout=600
            )
            if response.status_code == 200:
                logger.info(f"✓ Model available: {model}")
        except Exception as e:
            logger.warning(f"⚠️  Could not pull {model}: {str(e)}")

if __name__ == "__main__":
    logger.info("🚀 Jarvis-X Backend Starting...")
    
    if not ollama_manager.check_connection():
        logger.error("❌ Cannot connect to Ollama at " + OLLAMA_URL)
        logger.info("Start Ollama with: ollama serve")
        sys.exit(1)
    
    logger.info(f"✓ Ollama connected")
    setup_models()
    
    logger.info(f"🌐 Starting Jarvis-X API server on port {FLASK_PORT}...")
    app.run(host="0.0.0.0", port=FLASK_PORT, debug=False)
