# WFM App - Setup & Build Guide

## Prerequisites

### 1. Install JDK 17
- Download from: https://adoptium.net/temurin/releases/?version=17
- Select **Windows x64 → .msi** installer
- During installation, check "Set JAVA_HOME variable"
- Verify after install:
  ```
  java -version
  ```
  Should show `openjdk version "17.x.x"`

### 2. Install Android Studio
- Download from: https://developer.android.com/studio
- Run the installer with default settings
- On first launch, complete the **Setup Wizard** (downloads Android SDK automatically)
- SDK will install to: `C:\Users\<YourName>\AppData\Local\Android\Sdk`

### 3. Set Environment Variables
Add these to your System Environment Variables:

| Variable | Value |
|----------|-------|
| `JAVA_HOME` | `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot` |
| `ANDROID_HOME` | `C:\Users\<YourName>\AppData\Local\Android\Sdk` |

Add to `PATH`:
```
%JAVA_HOME%\bin
%ANDROID_HOME%\platform-tools
%ANDROID_HOME%\tools
```

---

## Open & Run the Project

### Option A: Android Studio (Recommended)

1. Open Android Studio
2. Click **File → Open**
3. Navigate to `c:\Users\rahulsharma45\Downloads\WFM\WFM`
4. Click **OK**
5. Wait for Gradle sync to complete (first time takes 5-10 minutes)
6. If prompted, accept SDK license agreements

#### Run on Emulator:
1. Go to **Tools → Device Manager**
2. Click **Create Device**
3. Select **Pixel 6** → Next
4. Download **API 34 (Android 14)** system image → Next → Finish
5. Click ▶️ to start emulator
6. Click green **Run ▶️** button in toolbar

#### Run on Physical Device:
1. On your Android phone:
   - Go to **Settings → About Phone**
   - Tap **Build Number** 7 times (enables Developer Options)
   - Go to **Settings → Developer Options**
   - Enable **USB Debugging**
2. Connect phone via USB cable
3. Accept the "Allow USB debugging" prompt on phone
4. Select your device in Android Studio toolbar
5. Click green **Run ▶️** button

### Option B: VS Code + Terminal

1. Install VS Code extensions:
   - **Kotlin Language** (mathiasfrohlich.Kotlin)
   - **Gradle for Java** (vscjava.vscode-gradle)
2. Open folder `WFM\WFM` in VS Code
3. Open terminal and run:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
4. APK output: `app\build\outputs\apk\debug\app-debug.apk`
5. Install on connected device:
   ```powershell
   adb install app\build\outputs\apk\debug\app-debug.apk
   ```

---

## Supabase Backend Setup

### 1. Create Supabase Project
1. Go to https://supabase.com → Sign up (free)
2. Click **New Project**
3. Set project name: `wfm-ugvcl`
4. Choose region: **Mumbai (ap-south-1)**
5. Set a database password → Create

### 2. Run Database Schema
1. In Supabase dashboard, go to **SQL Editor**
2. Open the file `supabase/schema.sql` from this project
3. Paste and run the entire SQL script
4. This creates all tables, RLS policies, and indexes

### 3. Get API Credentials
1. Go to **Settings → API**
2. Copy:
   - **Project URL** (e.g., `https://xxxxx.supabase.co`)
   - **anon/public key** (starts with `eyJ...`)

### 4. Update App Config
Edit `app/src/main/java/com/wfm/app/data/remote/SupabaseConfig.kt`:
```kotlin
object SupabaseConfig {
    const val SUPABASE_URL = "https://YOUR_PROJECT.supabase.co"  // ← paste URL
    const val SUPABASE_ANON_KEY = "YOUR_ANON_KEY"                // ← paste key
}
```

---

## Firebase Setup (OTP Authentication)

### 1. Create Firebase Project
1. Go to https://console.firebase.google.com
2. Click **Add Project** → name it `wfm-ugvcl`
3. Disable Google Analytics (optional) → Create

### 2. Add Android App
1. Click **Add App → Android**
2. Package name: `com.wfm.app`
3. App nickname: `WFM UGVCL`
4. Download `google-services.json`
5. Place it in: `app/google-services.json`

### 3. Enable Phone Auth
1. Go to **Authentication → Sign-in method**
2. Enable **Phone** provider
3. Add test phone numbers for development (optional)

---

## Build APK for Distribution

### Debug APK
```powershell
.\gradlew.bat assembleDebug
```
Output: `app\build\outputs\apk\debug\app-debug.apk`

### Release APK (Signed)
1. Generate keystore:
   ```powershell
   keytool -genkey -v -keystore wfm-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias wfm
   ```
2. Create `app/keystore.properties`:
   ```
   storeFile=../wfm-release.jks
   storePassword=your_password
   keyAlias=wfm
   keyPassword=your_password
   ```
3. Build release:
   ```powershell
   .\gradlew.bat assembleRelease
   ```
4. Output: `app\build\outputs\apk\release\app-release.apk`

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| `SDK location not found` | Create `local.properties` with `sdk.dir=C:\\Users\\<name>\\AppData\\Local\\Android\\Sdk` |
| `JAVA_HOME not set` | Set environment variable pointing to JDK 17 path |
| Gradle sync fails | File → Invalidate Caches → Restart Android Studio |
| `minSdk 26` error | Device/emulator must be Android 8.0+ (API 26+) |
| Build takes too long | First build downloads dependencies (~1GB). Subsequent builds are faster |
| `google-services.json missing` | Complete Firebase setup (Step above) or remove Firebase plugin temporarily |

---

## Project Structure Quick Reference

```
WFM/
├── app/
│   ├── build.gradle.kts          ← App dependencies
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/wfm/app/
│           ├── data/             ← Room DB, Supabase, Repositories
│           ├── domain/           ← Models, Use Cases, Interfaces
│           ├── presentation/     ← UI Screens (Compose)
│           ├── di/               ← Hilt Dependency Injection
│           └── util/             ← Helpers (Camera, GPS, CSV, etc.)
├── supabase/
│   └── schema.sql                ← Database schema
├── build.gradle.kts              ← Root build config
├── settings.gradle.kts           ← Module settings
└── SETUP.md                      ← This file
```

---

## Minimum Device Requirements

- Android 8.0 (API 26) or higher
- Camera (for meter photos & barcode scanning)
- GPS/Location services
- Internet connection (for sync; app works offline too)
