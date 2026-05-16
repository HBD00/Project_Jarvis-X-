#!/bin/bash

set -e

echo "════════════════════════════════════════════"
echo "🔧 JARVIS-X TERMUX SETUP"
echo "════════════════════════════════════════════"
echo ""

echo "📦 Updating Termux packages..."
pkg update -y
pkg upgrade -y

echo "📦 Installing dependencies..."
pkg install -y \
    proot \
    proot-distro \
    python3 \
    python3-pip \
    wget \
    curl \
    git \
    nano \
    build-essential

echo "🐧 Setting up Ubuntu in proot-distro..."
if ! proot-distro list | grep -q ubuntu; then
    proot-distro install ubuntu
fi

echo "🔧 Installing Ollama in Ubuntu..."
proot-distro login ubuntu --isolated-root <<'EOF'
apt-get update
apt-get install -y curl wget gnupg2 software-properties-common

curl https://ollama.ai/install.sh | sh || true

echo "⬇️  Pulling lfm2.5-thinking model..."
ollama pull lfm2.5-thinking &

echo "⬇️  Pulling phi model..."
ollama pull phi &

echo "⬇️  Pulling tinyllama model..."
ollama pull tinyllama &

wait

echo "✅ All models pulled successfully!"
EOF

echo "🐍 Installing Python backend..."
pip install --upgrade pip
pip install -r termux-backend/requirements.txt

echo ""
echo "✅ SETUP COMPLETE!"
echo ""
echo "📋 Next steps:"
echo "1. Start Ollama: proot-distro login ubuntu -- ollama serve"
echo "2. In another Termux session: python3 termux-backend/main.py"
echo "3. Test API: curl http://localhost:5000/api/health"
echo ""
