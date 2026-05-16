# 🚀 Jarvis-X Autopilot System

**Complete AI Agent Autopilot for Non-Rooted Android**

![Status](https://img.shields.io/badge/Status-Alpha%20v1.0-orange)
![License](https://img.shields.io/badge/License-MIT-green)
![Android](https://img.shields.io/badge/Android-8.0+-blue)

## 📋 Overview

Jarvis-X is a **complete cloud-first AI autopilot system** for Android phones that:

✅ Works on **non-rooted Android** (bootloader unlocked)  
✅ **Voice control** - "Jarvis Active" to wake up  
✅ **Local AI models** - lfm2.5-thinking, phi, tinyllama via Ollama  
✅ **System-level automation** - Accessibility Service based  
✅ **Futuristic HUD UI** - Dark theme with live status  
✅ **Background service** - Works even when phone locked/screen off  
✅ **Termux integration** - Direct Ubuntu + Ollama support  
✅ **Always-on assistant** - Auto-start on boot  

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────┐
│  Android Phone (Non-Rooted)            │
├─────────────────────────────────────────┤
│                                         │
│  ┌───────────────────────────────────┐  │
│  │  Jarvis-X Autopilot App (Kotlin)  │  │
│  │  - Voice Listener Service         │  │
│  │  - Accessibility Service          │  │
│  │  - Main Foreground Service        │  │
│  │  - Floating HUD Overlay           │  │
│  └───────────────────────────────────┘  │
│              ↓↓↓                         │
│  ┌───────────────────────────────────┐  │
│  │  Termux Terminal                  │  │
│  │  - Ubuntu (proot-distro)          │  │
│  │  - Ollama (Local LLM)             │  │
│  │  - Python Flask Backend           │  │
│  │  - Command Router                 │  │
│  └───────────────────────────────────┘  │
│              ↓↓↓                         │
│  ┌───────────────────────────────────┐  │
│  │  Automation Layer                 │  │
│  │  - App Control                    │  │
│  │  - Shortcuts & Routines           │  │
│  │  - Notifications                  │  │
│  │  - System Commands                │  │
│  └───────────────────────────────────┘  │
│                                         │
└─────────────────────────────────────────┘
```

---

## 📦 Installation

### Step 1: Install APK

```bash
adb install releases/JarvisX-v1.0.0.apk
```

Or manually download from GitHub releases and install.

### Step 2: Enable Permissions

1. Open Jarvis-X app
2. Grant these permissions:
   - ✅ Accessibility Service
   - ✅ Display over other apps
   - ✅ Microphone
   - ✅ Audio recording
   - ✅ Internet

### Step 3: Setup Termux Backend

```bash
# In Termux
bash setup-termux.sh
```

This will:
- Setup Ubuntu in proot-distro
- Install Ollama
- Pull AI models (lfm2.5-thinking, phi, tinyllama)
- Install Python Flask backend

### Step 4: Start Services

**Terminal 1 - Start Ollama:**
```bash
proot-distro login ubuntu -- ollama serve
```

**Terminal 2 - Start Backend:**
```bash
python3 termux-backend/main.py
```

**Terminal 3 - Keep Termux alive (if needed):**
```bash
while true; do sleep 1; done
```

---

## 🎙️ Usage

### Voice Activation

1. Unlock phone (or screen on)
2. Say: **"Jarvis Active"**
3. Wait for HUD activation
4. Say voice commands:
   - "Open WhatsApp"
   - "Search YouTube"
   - "Set reminder"
   - "Call [contact]"
   - Ask questions to AI

### Manual Activation

1. Open Jarvis-X app
2. Click "🎙️ Activate Voice Mode"
3. Start giving commands

---

## 🔧 Building from Source

### Build Debug APK

```bash
cd android-app
./gradlew assembleDebug
```

Output: `android-app/app/build/outputs/apk/debug/app-debug.apk`

### Build Release APK

```bash
cd android-app
./gradlew assembleRelease
```

Output: `android-app/app/build/outputs/apk/release/app-release.apk`

---

## 📡 API Endpoints (Backend)

### Health Check
```bash
curl http://localhost:5000/api/health
```

### Generate with AI
```bash
curl -X POST http://localhost:5000/api/generate \
  -H "Content-Type: application/json" \
  -d '{"prompt": "What is AI?", "model": "phi"}'
```

### List Available Models
```bash
curl http://localhost:5000/api/models
```

### Pull Model
```bash
curl -X POST http://localhost:5000/api/pull-model \
  -H "Content-Type: application/json" \
  -d '{"model": "tinyllama"}'
```

---

## 🐛 Troubleshooting

### APK won't install
- Check Android version (minimum: Android 8.0)
- Enable "Unknown sources" in Settings
- Try: `adb install -g JarvisX-v1.0.0.apk`

### Accessibility Service not working
- Go: Settings → Accessibility → Installed services → Jarvis-X
- Enable the service
- Restart app

### Voice recognition issues
- Check microphone permission
- Test mic in system settings
- Restart Jarvis-X app

### Ollama not connecting
- Ensure Ollama is running: `ollama serve`
- Check port: `netstat -an | grep 11434`
- Try: `curl http://localhost:11434/api/tags`

---

## 📊 Supported Models

| Model | Size | Speed | Quality | Use Case |
|-------|------|-------|---------|----------|
| tinyllama | 275MB | ⚡⚡⚡ Fast | Good | Quick responses |
| phi | 1.6GB | ⚡⚡ Medium | Excellent | Reasoning |
| lfm2.5-thinking | 4GB+ | ⚡ Slow | Best | Complex tasks |

---

## 🚀 Future Features

- [ ] Multi-language support
- [ ] Custom voice profiles
- [ ] Advanced automation workflows
- [ ] Integration with smart home
- [ ] Offline model optimization
- [ ] Gesture controls
- [ ] Root/Custom ROM support
- [ ] Wearable integration
- [ ] Advanced memory system
- [ ] Multi-device sync

---

## 📄 License

MIT License - See LICENSE file

---

## 🤝 Support

For issues, questions, or suggestions: [GitHub Issues](https://github.com/HBD00/Project_Jarvis-X-/issues)

---

**Made with ❤️ by Hamza (HBD00)**

🎯 Status: **Alpha Phase - Working MVP**
