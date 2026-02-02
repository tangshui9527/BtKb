#!/bin/bash
# Setup script for Bluetooth Keyboard Android project

set -e

echo "Setting up Bluetooth Keyboard Android project..."

# Create necessary directories
mkdir -p gradle/wrapper
mkdir -p app/src/main/res/mipmap-hdpi
mkdir -p app/src/main/res/mipmap-mdpi
mkdir -p app/src/main/res/mipmap-xhdpi
mkdir -p app/src/main/res/mipmap-xxhdpi
mkdir -p app/src/main/res/mipmap-xxxhdpi

echo "Downloading Gradle wrapper..."

# Download gradle wrapper files
if command -v curl &> /dev/null; then
    curl -L -o gradle/wrapper/gradle-wrapper.jar https://raw.githubusercontent.com/gradle/gradle/v8.5.0/gradle/wrapper/gradle-wrapper.jar || true
elif command -v wget &> /dev/null; then
    wget -O gradle/wrapper/gradle-wrapper.jar https://raw.githubusercontent.com/gradle/gradle/v8.5.0/gradle/wrapper/gradle-wrapper.jar || true
fi

# Create gradlew script if wrapper jar doesn't exist
if [ ! -f "gradle/wrapper/gradle-wrapper.jar" ]; then
    echo "Gradle wrapper jar not downloaded. Creating fallback gradlew script..."

    cat > gradlew << 'EOF'
#!/bin/bash
# Fallback gradlew that uses system gradle

if command -v gradle &> /dev/null; then
    exec gradle "$@"
else
    echo "Error: Gradle not found. Please install Gradle or download the wrapper."
    echo "Visit: https://gradle.org/install/"
    exit 1
fi
EOF
    chmod +x gradlew
else
    echo "Gradle wrapper downloaded successfully."
fi

echo ""
echo "Setup complete!"
echo ""
echo "Next steps:"
echo "1. Open this folder in Android Studio, OR"
echo "2. Run the following command to build:"
echo "   ./gradlew assembleDebug"
echo ""
echo "To install on your device:"
echo "   adb install app/build/outputs/apk/debug/app-debug.apk"
echo ""