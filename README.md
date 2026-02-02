# Bluetooth Keyboard for Android

Turn your Android device into a Bluetooth keyboard for macOS and other computers.

## Features

- **Bluetooth HID Keyboard**: Implements standard USB HID keyboard protocol
- **Pairing Interface**: Easy Bluetooth pairing with macOS and other devices
- **Text Input**: Type text on your Android device and send it to the connected computer
- **Full Character Support**: Supports letters, numbers, and common special characters

## Requirements

- Android 9.0 (API 28) or higher (Android 15/16 fully supported)
- Bluetooth Low Energy (BLE) support
- HID Device profile support (most Android 9+ devices)

## Building the App

### Using Android Studio

1. Open the project in Android Studio
2. Sync project with Gradle files
3. Build > Build Bundle(s) / APK(s) > Build APK(s)

### Using Command Line

```bash
# Make gradlew executable (on macOS/Linux)
chmod +x gradlew

# Build the APK
./gradlew assembleDebug

# Or build release
./gradlew assembleRelease
```

The APK will be located at:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release-unsigned.apk`

## Setting Up on macOS

1. **Install the App**: Install the APK on your Android device

2. **Enable Bluetooth**: Open the app and enable Bluetooth

3. **Make Discoverable**: Tap "Make Discoverable" in the app

4. **Pair on macOS**:
   - Open System Settings > Bluetooth
   - Look for your Android device
   - Click "Connect"
   - Accept the pairing request on both devices

5. **Connect**: In the Android app, tap on the paired macOS device in the list

6. **Type and Send**: Type text in the input box and tap "Send"

## Troubleshooting

### "HID Service not available"
Not all Android devices support the HID Device profile. This is a hardware/firmware limitation.

### Connection fails
- Ensure Bluetooth is enabled on both devices
- Make sure the devices are paired
- Try making the Android device discoverable again
- Restart Bluetooth on both devices

### Characters not sending correctly
- Only standard ASCII characters are supported (a-z, A-Z, 0-9, common symbols)
- Special characters and non-English characters may not work

## Technical Details

- **HID Protocol**: Implements USB HID Keyboard Protocol over Bluetooth
- **Report Descriptor**: Standard 8-byte keyboard input report
- **GATT Services**: Uses HID over GATT (HOGP) profile
- **Security**: Supports Bluetooth pairing with encryption

## License

MIT License - See LICENSE file for details

## Acknowledgments

- USB HID Device Class Definition
- Bluetooth HID Profile Specification
- Android BluetoothHidDevice API