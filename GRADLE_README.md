# Gradle Build System - Auto Branding Android App

This document explains the Gradle build system setup for the Auto Branding Android application.

## 📁 Project Structure

```
Auto Branding/
├── build.gradle                    # Project-level build configuration
├── settings.gradle                 # Project settings and modules
├── gradle.properties               # Gradle and Android properties
├── gradlew                         # Gradle wrapper script (Unix/Linux/macOS)
├── gradlew.bat                     # Gradle wrapper script (Windows)
├── build.sh                        # Build helper script (Unix/Linux/macOS)
├── build.bat                       # Build helper script (Windows)
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.properties
│       └── gradle-wrapper.jar
└── app/
    └── build.gradle                # App module build configuration
```

## 🚀 Quick Start

### Prerequisites

- **Java Development Kit (JDK)**: Version 8 or higher
- **Android SDK**: API level 24+ (Android 7.0)
- **Android Studio**: Arctic Fox or later (recommended)

### Building the Project

#### Using Build Scripts (Recommended)

**Unix/Linux/macOS:**
```bash
# Make build script executable
chmod +x build.sh

# Build debug APK
./build.sh debug

# Build and install to connected device
./build.sh install

# Clean project
./build.sh clean
```

**Windows:**
```cmd
# Build debug APK
build.bat debug

# Build and install to connected device
build.bat install

# Clean project
build.bat clean
```

#### Using Gradle Wrapper Directly

**Unix/Linux/macOS:**
```bash
# Make gradlew executable
chmod +x gradlew

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Install to connected device
./gradlew installDebug

# Clean project
./gradlew clean
```

**Windows:**
```cmd
# Build debug APK
gradlew.bat assembleDebug

# Build release APK
gradlew.bat assembleRelease

# Install to connected device
gradlew.bat installDebug

# Clean project
gradlew.bat clean
```

## 🔧 Build Commands

### Available Commands

| Command | Description | Gradle Task |
|---------|-------------|-------------|
| `clean` | Clean the project | `clean` |
| `build` | Build the project | `build` |
| `debug` | Build debug APK | `assembleDebug` |
| `release` | Build release APK | `assembleRelease` |
| `install` | Install debug APK | `installDebug` |
| `test` | Run unit tests | `test` |
| `connected` | Run connected tests | `connectedAndroidTest` |
| `info` | Show project info | `projects` + `tasks` |

### Common Gradle Tasks

```bash
# View all available tasks
./gradlew tasks

# View build tasks only
./gradlew tasks --group="build"

# View verification tasks
./gradlew tasks --group="verification"

# View help for a specific task
./gradlew help --task=assembleDebug
```

## 📦 Build Variants

### Debug Build
- **Purpose**: Development and testing
- **Features**: Debug symbols, logging, development tools
- **Location**: `app/build/outputs/apk/debug/app-debug.apk`

```bash
./gradlew assembleDebug
```

### Release Build
- **Purpose**: Production deployment
- **Features**: Optimized, signed, minified
- **Location**: `app/build/outputs/apk/release/app-release.apk`

```bash
./gradlew assembleRelease
```

## 🔐 Signing Configuration

### Debug Signing
- Uses default debug keystore
- Automatically configured by Android Gradle Plugin

### Release Signing
To build a signed release APK, you need to configure signing in `app/build.gradle`:

```gradle
android {
    signingConfigs {
        release {
            storeFile file("path/to/keystore.jks")
            storePassword "your-store-password"
            keyAlias "your-key-alias"
            keyPassword "your-key-password"
        }
    }
    
    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

## 🧪 Testing

### Unit Tests
```bash
# Run all unit tests
./gradlew test

# Run tests for specific variant
./gradlew testDebugUnitTest
```

### Instrumented Tests
```bash
# Run connected tests (requires device/emulator)
./gradlew connectedAndroidTest

# Run tests for specific variant
./gradlew connectedDebugAndroidTest
```

## 📊 Build Reports

### Build Scan
Enable build scans for detailed build analysis:

```bash
./gradlew build --scan
```

### Build Reports
View build reports in:
- `app/build/reports/` - Test reports, lint reports, etc.
- `app/build/outputs/` - Generated APKs, bundles, etc.

## 🔍 Troubleshooting

### Common Issues

#### 1. Gradle Wrapper Not Found
```bash
# Error: gradlew not found
# Solution: Ensure you're in the project root directory
ls -la gradlew*
```

#### 2. Permission Denied (Unix/Linux/macOS)
```bash
# Error: Permission denied
# Solution: Make gradlew executable
chmod +x gradlew
```

#### 3. Java Version Issues
```bash
# Check Java version
java -version

# Should be Java 8 or higher
# If using multiple Java versions, set JAVA_HOME
export JAVA_HOME=/path/to/java8
```

#### 4. Android SDK Issues
```bash
# Check Android SDK location
echo $ANDROID_HOME

# Set Android SDK location if needed
export ANDROID_HOME=/path/to/android/sdk
```

#### 5. Build Cache Issues
```bash
# Clear Gradle cache
./gradlew cleanBuildCache

# Clear Android build cache
rm -rf app/build/
```

### Performance Optimization

#### 1. Enable Gradle Daemon
Add to `gradle.properties`:
```properties
org.gradle.daemon=true
```

#### 2. Enable Parallel Execution
Add to `gradle.properties`:
```properties
org.gradle.parallel=true
```

#### 3. Increase Memory
Add to `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx4096m -XX:MaxPermSize=512m -XX:+HeapDumpOnOutOfMemoryError -Dfile.encoding=UTF-8
```

## 📋 Build Configuration

### Project-level `build.gradle`
- Gradle and Android Gradle Plugin versions
- Repository configurations
- Global dependencies

### App-level `build.gradle`
- Application ID and version
- Build types and signing configs
- Dependencies and plugins
- Compile and target SDK versions

### `gradle.properties`
- Android-specific properties
- Gradle performance settings
- Build configuration flags

## 🔄 Continuous Integration

### GitHub Actions Example
```yaml
name: Android CI

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v2
    
    - name: Set up JDK 11
      uses: actions/setup-java@v2
      with:
        java-version: '11'
        distribution: 'adopt'
    
    - name: Grant execute permission for gradlew
      run: chmod +x gradlew
    
    - name: Build with Gradle
      run: ./gradlew build
    
    - name: Run tests
      run: ./gradlew test
```

## 📚 Additional Resources

- [Gradle User Guide](https://docs.gradle.org/current/userguide/userguide.html)
- [Android Gradle Plugin](https://developer.android.com/studio/build)
- [Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html)
- [Android Build Variants](https://developer.android.com/studio/build/build-variants)

---

**Note**: Always ensure you have the latest Android SDK tools and build tools installed for optimal compatibility. 