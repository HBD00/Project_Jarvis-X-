#!/bin/bash

set -e

BUILD_TYPE=${1:-debug}
PROJECT_DIR=$(pwd)
APK_OUTPUT="$PROJECT_DIR/android-app/app/build/outputs/apk"

echo "═══════════════════════════════════════════"
echo "🔧 JARVIS-X APK BUILD SCRIPT"
echo "═══════════════════════════════════════════"
echo ""
echo "Build Type: $BUILD_TYPE"
echo "Project Dir: $PROJECT_DIR"
echo ""

if [ ! -d "$ANDROID_HOME" ]; then
    echo "❌ ERROR: ANDROID_HOME not set"
    exit 1
fi

echo "✓ Android SDK found: $ANDROID_HOME"
echo ""

echo "🧹 Cleaning previous builds..."
cd "$PROJECT_DIR/android-app"
./gradlew clean

echo "🏗️  Building APK ($BUILD_TYPE)..."
if [ "$BUILD_TYPE" = "release" ]; then
    ./gradlew assembleRelease \
        -PversionCode=1 \
        -PversionName="1.0.0" \
        --build-cache
else
    ./gradlew assembleDebug \
        --build-cache
fi

if [ "$BUILD_TYPE" = "release" ]; then
    APK_FILE="$APK_OUTPUT/release/app-release.apk"
else
    APK_FILE="$APK_OUTPUT/debug/app-debug.apk"
fi

if [ -f "$APK_FILE" ]; then
    echo ""
    echo "✅ APK BUILD SUCCESSFUL!"
    echo "📦 Output: $APK_FILE"
    echo "📊 Size: $(du -h "$APK_FILE" | cut -f1)"
    echo ""
    echo "📋 Installation:"
    echo "   adb install -r '$APK_FILE'"
else
    echo "❌ ERROR: APK not found at $APK_FILE"
    exit 1
fi
