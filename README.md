
# ▶ p44rth

### YouTube. Without the distractions.

<p align="center">
  <strong>A minimalist, full-screen Android YouTube client built with Kotlin and Jetpack Compose.</strong>
  <br/>
  Browse YouTube in a clean, immersive interface with background audio, Picture-in-Picture, and automated ad handling.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" />
  <img src="https://img.shields.io/badge/Min%20SDK-24-orange?style=for-the-badge" />
</p>

<p align="center">
  <a href="#-features">Features</a> •
  <a href="#-technology-stack">Tech Stack</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-getting-started">Getting Started</a> •
  <a href="#-permissions">Permissions</a>
</p>

---

## ✨ Overview

**p44rth** is designed around one simple idea: your video experience should be immersive, not cluttered.

Instead of building another traditional browser, p44rth opens directly into YouTube using Android WebView, removes unnecessary browser UI, and adds Android-native playback capabilities.

No unnecessary navigation bars. No browser clutter. Just your content.

## 🚀 Features

| Feature | Description |
|---|---|
| 🎬 Full-Screen Experience | Edge-to-edge YouTube browsing with immersive video playback. |
| 🚫 Ad Handling | Request-level domain blocking, promotional overlay hiding, automatic skip controls and ad fast-forwarding. |
| 🎧 Background Audio | Continue playback after minimizing the app or turning off the screen. |
| 🪟 Picture-in-Picture | Automatic and manual PiP with playback controls. |
| ⚡ Smart Navigation | Intelligent back navigation that handles fullscreen video before browser history. |
| 📶 Offline Handling | Custom offline retry screen when connectivity is unavailable. |
| 📱 Adaptive Icon | Custom launcher icon supporting adaptive and legacy Android launchers. |
| 📊 Lightweight Interface | Minimal browser controls, edge-to-edge rendering and a thin loading indicator. |

### 🎧 Background Playback

- Foreground media playback service.
- CPU `PARTIAL_WAKE_LOCK` support.
- Page Visibility API overrides.
- Persistent playback notification.
- Quick Stop action.

### 🪟 Picture-in-Picture

- Automatic PiP when navigating away during playback.
- Manual PiP through a floating action button.
- 16:9 aspect ratio.
- Seamless resizing on Android 12+.
- Play/Pause remote controls within the PiP window.

---

## 🛠️ Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Kotlin 2.2.10 |
| UI Framework | Jetpack Compose |
| Design System | Material 3 |
| Browser Engine | Android WebView |
| Build System | Gradle Kotlin DSL |
| Android Gradle Plugin | 9.1.1 |
| Dependency Management | Gradle Version Catalog |
| Minimum Android Version | Android 7.0 (API 24) |
| Target Android Version | API 36 |
| Java Compatibility | Java 11 |
| Unit Testing | JUnit 4 |
| Test Environment | Robolectric 4.16.1 |

---

## 🏗️ Architecture

The application is organized into separate UI, activity and service layers.

```text
app/
└── src/
    └── main/
        ├── AndroidManifest.xml
        │
        ├── java/com/example/
        │   ├── MainActivity.kt
        │   │
        │   ├── service/
        │   │   └── BackgroundAudioService.kt
        │   │
        │   └── ui/
        │       ├── YouTubeBrowserScreen.kt
        │       │
        │       └── theme/
        │           ├── Color.kt
        │           ├── Theme.kt
        │           └── Type.kt
        │
        └── res/
            ├── drawable/
            ├── mipmap-mdpi/
            ├── mipmap-hdpi/
            ├── mipmap-xhdpi/
            ├── mipmap-xxhdpi/
            ├── mipmap-xxxhdpi/
            └── values/
                └── strings.xml
```

### Core Components

**MainActivity.kt**
- Application entry point.
- Edge-to-edge window configuration.
- PiP lifecycle and controls.
- Screen-off handling and broadcast receivers.

**YouTubeBrowserScreen.kt**
- Compose-based browser interface.
- WebView integration.
- JavaScript bridge.
- Ad-handling logic.
- Page visibility management.
- Fullscreen video support.

**BackgroundAudioService.kt**
- Foreground media playback service.
- CPU WakeLock management.
- Persistent playback notification.
- Background playback lifecycle.

---

## 🔐 Permissions

p44rth requests permissions required for network access and Android media playback.

| Permission | Purpose |
|---|---|
| `INTERNET` | Load YouTube and stream content. |
| `ACCESS_NETWORK_STATE` | Detect network connectivity. |
| `WAKE_LOCK` | Maintain CPU activity during background playback. |
| `FOREGROUND_SERVICE` | Run foreground playback service. |
| `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Declare media playback foreground service. |
| `POST_NOTIFICATIONS` | Display playback notification on Android 13+. |

---

## ⚙️ Getting Started

### Prerequisites

- Android Studio (Ladybug or newer recommended).
- Android SDK 36.
- JDK 11 or compatible newer JDK.
- Android device or emulator running API 24 or higher.

### 1. Clone the Repository

```bash
git clone https://github.com/<your-username>/p44rth.git
cd p44rth
```

### 2. Open the Project

Open the cloned directory in Android Studio and allow Gradle to synchronize dependencies.

### 3. Run the Application

Connect an Android device or launch an emulator and click **Run**.

### Build Using Terminal

```bash
gradle assembleDebug
```

Generated APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Run Tests

```bash
gradle :app:testDebugUnitTest
```

---

## ⚠️ Compatibility & Limitations

- Minimum supported Android version: Android 7.0 (API 24).
- Picture-in-Picture requires Android 8.0 (API 26) or later.
- Automatic PiP and seamless resizing depend on Android 12+ capabilities.
- Ad-handling behavior depends on YouTube's web implementation and may require selector updates.
- Background playback behavior may vary across Android versions and device manufacturers.

---

## 📌 Project Philosophy

p44rth is built around three principles:

- **Minimalism** — Remove unnecessary interface elements.
- **Control** — Make playback flexible across foreground and background states.
- **Performance** — Keep the application focused on its core purpose.

---

## 👨‍💻 Developer

**Paarth**

Developer interested in Android development, artificial intelligence, web technologies and building practical software.

<p align="center">
  <a href="https://p44rth.in">
    <img src="https://img.shields.io/badge/Portfolio-p44rth.in-181717?style=for-the-badge&logo=googlechrome&logoColor=white" />
  </a>
</p>

---

## 📄 License

This project is currently intended for personal and educational use.

If you plan to distribute or accept contributions, add an explicit license file defining the permissions and restrictions.

---

<p align="center">
  <strong>Made with Kotlin. Built for a cleaner viewing experience.</strong>
  <br/>
  ⭐ If you find this project interesting, consider giving it a star!
</p>
