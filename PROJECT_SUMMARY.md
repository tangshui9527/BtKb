# Bluetooth Keyboard - Android to macOS

## Project Overview

This Android application turns your Android device into a Bluetooth keyboard that can connect to macOS (and other computers) via Bluetooth HID (Human Interface Device) profile.

## Project Structure

```
buleKeyboard/
├── app/
│   ├── build.gradle              # App-level build configuration
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/bluetooth/keyboard/
│           │   ├── MainActivity.kt    # Main UI and Bluetooth logic
│           │   └── KeyCodes.kt      # HID keycode definitions
│           └── res/
│               ├── layout/
│               │   └── activity_main.xml
│               └── values/
│                   └── strings.xml
├── gradle/wrapper/
│   └── gradle-wrapper.properties
├── build.gradle                  # Project-level build configuration
├── settings.gradle               # Project settings
├── local.properties              # SDK path configuration
├── setup.sh                      # Setup script
├── README.md                     # Detailed documentation
└── QUICKSTART.md                 # Quick start guide
```

## Key Features

1. **Bluetooth HID Keyboard**: Implements standard USB HID keyboard protocol over Bluetooth
2. **Pairing Interface**: Easy Bluetooth pairing with macOS and other devices
3. **Text Input**: Type text on your Android device and send it to the connected computer
4. **Full Character Support**: Supports letters, numbers, and common special characters

## Building the App

### Prerequisites

- Android Studio (latest version recommended)
- Android SDK (API 28+)
- JDK 17 or later

### Build Steps

1. **Open in Android Studio:**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the project folder

2. **Sync Gradle:**
   - Click "Sync Now" in the notification bar if prompted
   - Or click: File > Sync Project with Gradle Files

3. **Build:**
   - Build > Make Project (Cmd+F9 on macOS)
   - Or Build > Build Bundle(s) / APK(s) > Build APK(s)

4. **Install:**
   - Connect your Android device via USB with USB debugging enabled
   - Click the "Run" button (Cmd+R on macOS)

## Setting Up with macOS

1. **Install and Open App:**
   - Install the APK on your Android device
   - Open the Bluetooth Keyboard app

2. **Enable Bluetooth:**
   - Tap "Enable Bluetooth" if not already enabled

3. **Make Discoverable:**
   - Tap "Make Discoverable" (device will be discoverable for 5 minutes)

4. **Pair on macOS:**
   - Open System Settings > Bluetooth
   - Find your Android device in the list
   - Click "Connect"
   - Accept the pairing request on both devices

5. **Connect in App:**
   - In the Android app, tap on your macOS device in the "Paired Devices" list
   - Wait for "Connected" status

6. **Type and Send:**
   - Type text in the input box
   - Tap "Send"
   - The text will be typed on your macOS device!

## Troubleshooting

### "HID Service not available"
- Not all Android devices support the HID Device profile
- This is a hardware/firmware limitation
- Try using a different Android device

### "Connection failed"
- Ensure Bluetooth is enabled on both devices
- Make sure the devices are paired
- Try removing and re-pairing the devices

### Characters not sending correctly
- Only standard ASCII characters are fully supported
- Special characters and non-English characters may not work correctly

## Technical Details

### HID Report Descriptor

The app implements a standard USB HID keyboard report descriptor with:
- 8 modifier keys (Ctrl, Shift, Alt, GUI - left and right)
- 6 concurrent key presses (NKRO limitation)
- Standard USB HID keyboard protocol

### Bluetooth Profile

Uses `BluetoothHidDevice` profile (Android API 28+):
- HID over GATT (HOGP) for BLE devices
- HID over L2CAP for classic Bluetooth

### Security

- Bluetooth pairing with encryption
- MITM protection during pairing

## License

MIT License

## Acknowledgments

- USB HID Device Class Definition
- Bluetooth HID Profile Specification
- Android BluetoothHidDevice API