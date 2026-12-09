# B List

A local-first Android to-do list built with Kotlin, Jetpack Compose, Material 3 Expressive, and Room. Tasks and lists stay on-device; the app has no accounts, sync services, or network permission. JSON backup and restore are user-initiated through Android's document picker.

## Build

- JDK 17 or newer
- Android SDK Platform 37 and Build Tools 37.0.0

Build a debug APK with `./gradlew :app:assembleDebug`. The Room compiler runs through KSP.
