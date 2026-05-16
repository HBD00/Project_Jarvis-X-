#!/bin/bash

# Jarvis-X APK Build Script
# Usage: ./build-apk.sh [debug|release]

set -e

BUILD_TYPE=${1:-debug}
PROJECT_DIR=$(pwd)
APK_OUTPUT="$PROJECT_DIR/android-app/app/build/outputs/apk"

# Clean build
cd "$PROJECT_DIR/android-app"
./gradlew clean --no-daemon

if [ "$BUILD_TYPE" = "release" ]; then
    ./gradlew assembleRelease --no-daemon
    APK_FILE="$APK_OUTPUT/release/app-release.apk"
else
    ./gradlew assembleDebug --no-daemon
    APK_FILE="$APK_OUTPUT/debug/app-debug.apk"
fi

if [ -f "$APK_FILE" ]; then
    echo "APK built: $APK_FILE"
else
    echo "Build failed: $APK_FILE not found"
    exit 1
fi
