# 📱 Jarvis-X Installation Guide (Roman Urdu)

## **Installation Steps** / **انسٹالیشن کے مراحل**

### **Step 1: Phone Preparation** / **فون تیار کریں**

1. **Phone unlock / bootloader unlocked ہونا چاہیے**
   ```
   Settings → About Phone → Check if Bootloader is Unlocked
   ```

2. **Enable Developer Options:**
   ```
   Settings → About Phone → Build Number (7 بار ٹیپ کریں)
   → Developer Options → USB Debugging (چالو کریں)
   ```

### **Step 2: Download APK** / **APK ڈاؤن لوڈ کریں**

GitHub releases سے download کریں:
```
https://github.com/HBD00/Project_Jarvis-X-/releases
```

### **Step 3: Install APK** / **APK انسٹال کریں**

**Method A - ADB سے (PC سے):**
```bash
adb install -r JarvisX-v1.0.0.apk
```

**Method B - Phone پر براہ راست:**
1. APK فائل ڈاؤن لوڈ کریں
2. فائل منیجر کھولیں
3. APK پر ٹیپ کریں
4. "Install" دبائیں
5. Allow permissions

### **Step 4: Enable Permissions** / **اجازتیں دیں**

Jarvis-X app کھولیں اور یہ enable کریں:

- ✅ **Microphone** (آواز سننے کے لیے)
- ✅ **Accessibility Service** (automation کے لیے)
- ✅ **Display over other apps** (HUD کے لیے)
- ✅ **Internet** (AI سے connect کے لیے)
- ✅ **Audio recording** (voice commands)

### **Step 5: Termux Setup** / **Termux سیٹ اپ**

1. **Termux install کریں:**
   ```
   Google Play / F-Droid سے Termux download کریں
   ```

2. **Termux کھولیں اور رن کریں:**
   ```bash
   bash setup-termux.sh
   ```

3. **یہ خود کریں گے:**
   - Ubuntu setup (proot-distro)
   - Ollama install
   - Models download (lfm2.5-thinking, phi, tinyllama)
   - Python backend setup

### **Step 6: Start Services** / **سروسز شروع کریں**

**Termux میں 2 الگ الگ sessions میں:**

**Session 1 - Ollama چلائیں:**
```bash
proot-distro login ubuntu -- ollama serve
```

یہ output ہونا چاہیے:
```
Listening on 127.0.0.1:11434
```

**Session 2 - Backend start کریں:**
```bash
python3 termux-backend/main.py
```

یہ output ہونا چاہیے:
```
🚀 Jarvis-X Backend Starting...
✓ Ollama connected
🌐 Starting Jarvis-X API server on port 5000...
```

### **Step 7: Test کریں** / **ٹیسٹ کریں**

**Phone پر:**
1. Jarvis-X app کھولیں
2. Status میں "✓ Jarvis-X Active" دیکھیں
3. کہیں: **"Jarvis Active"**
4. HUD activate ہونا چاہیے

**Termux میں (اختیاری):**
```bash
curl http://localhost:5000/api/health
```

---

## **Troubleshooting** / **مسائل حل کریں**

### **Problem: APK install نہیں ہو رہا**

**Solution:**
```bash
# Unknown sources enable کریں
adb shell settings put secure install_non_market_apps 1

# پھر install کریں
adb install -g JarvisX-v1.0.0.apk
```

### **Problem: Accessibility Service enable نہیں ہو رہی**

**Solution:**
1. Settings → Accessibility
2. Jarvis-X تلاش کریں
3. Service کو enable کریں
4. "Allow" کلک کریں
5. App restart کریں

### **Problem: Voice recognize نہیں ہو رہی**

**Solution:**
1. Microphone permissions check کریں
2. System settings میں microphone test کریں
3. App restart کریں
4. صاف آواز میں دوبارہ کہیں

### **Problem: Ollama connect نہیں ہو رہا**

**Solution:**
```bash
# Termux میں check کریں
curl http://localhost:11434/api/tags

# اگر error آئے تو:
ollama serve
# دوبارہ start کریں
```

---

## **Advanced Setup** / **Advanced سیٹ اپ**

### **Custom Model استعمال کریں**

```bash
# Termux میں
proot-distro login ubuntu -- ollama pull [model-name]
```

### **Backend logs دیکھیں**

```bash
# جہاں backend چل رہا ہے
python3 termux-backend/main.py 2>&1 | tee jarvis.log
```

---

**یہ سب ہو جانے کے بعد آپ کا Jarvis-X مکمل طور پر کام کر رہا ہوگا!** 🚀
