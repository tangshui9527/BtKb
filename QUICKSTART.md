# Quick Start Guide

## Building the App

### Option 1: Android Studio (Recommended)

1. Open Android Studio
2. Select "Open an existing project"
3. Navigate to this folder and click "Open"
4. Wait for Gradle sync to complete
5. Connect your Android device or start an emulator
6. Click the "Run" button (green triangle) or press Shift+F10

### Option 2: Command Line

**Prerequisites:**
- Install Android SDK (via Android Studio or command line tools)
- Set `ANDROID_HOME` environment variable

**Build Commands:**

```bash
# Navigate to project directory
cd /path/to/BluetoothKeyboard

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

The APK will be at:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`

## Installing the App

### Method 1: ADB (Android Debug Bridge)

```bash
# Connect your device via USB with USB debugging enabled
adb devices  # Check device is connected

# Install the APK
adb install app/build/outputs/apk/debug/app-debug.apk

# Or reinstall if already installed
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Method 2: Transfer and Install

1. Transfer the APK to your Android device via USB, email, or file sharing
2. On Android device, enable "Install from Unknown Sources" in Settings > Security
3. Use a file manager to locate and tap the APK to install

## Setting Up with macOS

1. **Enable Bluetooth**: Open the app and enable Bluetooth
2. **Make Discoverable**: Tap "Make Discoverable"
3. **Pair on macOS**:
   - System Settings > Bluetooth
   - Find your Android device and click "Connect"
4. **Connect**: In the app, tap the paired macOS device
5. **Type**: Enter text and tap "Send"

## Troubleshooting

### Build Errors

**"SDK location not found"**: Set ANDROID_HOME in your shell profile:
```bash
export ANDROID_HOME=$HOME/Library/Android/sdk
export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools
```

**"Permission denied" for gradlew**:
```bash
chmod +x gradlew
```

### Runtime Issues

**"HID Service not available"**: Your device doesn't support the HID Device profile (common on some Samsung devices and older phones).

**"Connection failed"**: Make sure devices are paired. On macOS, remove and re-pair the device if needed.

## Support

For issues and feature requests, please create an issue on the project repository.