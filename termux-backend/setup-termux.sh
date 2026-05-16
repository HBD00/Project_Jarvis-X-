#!/bin/bash

set -e

# Jarvis-X Termux Setup Script
# Run this in Termux to setup Ubuntu + Ollama + Python backend

echo "════════════════════════════════════════════"
echo "🔧 JARVIS-X TERMUX SETUP"
echo "════════════════════════════════════════════"
echo ""

pkg update -y
pkg upgrade -y

pkg install -y proot proot-distro python wget curl git nano

# Install Python packages
pip install --upgrade pip || true
pip install flask requests || true

# Setup proot-distro Ubuntu if not present
if ! proot-distro list | grep -q ubuntu; then
    proot-distro install ubuntu
fi

echo "To complete Ollama installation, enter the Ubuntu distro and run:
    curl https://ollama.ai/install.sh | sh
Then run: ollama serve
"

mkdir -p "$HOME/jarvis-backend"
cd "$HOME/jarvis-backend"

cat > main.py << 'PYEOF'
# Copy: main.py content in repo
PYEOF

echo "✅ SETUP SCRIPT CREATED."
