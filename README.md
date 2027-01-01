# Air List

Air List is a local-first Android to-do list built with Kotlin, Jetpack Compose, Material 3 Expressive, and Room. Tasks, subtasks, and lists stay on-device; the app has no accounts, sync services, or network permission. JSON backup and restore are user-initiated through Android's document picker and include subtasks. Older backups without subtasks can still be restored.

## Build

- JDK 17 or newer
- Android SDK Platform 37 and Build Tools 37.0.0

Build a debug APK with `./gradlew :app:assembleDebug`. The Room compiler runs through KSP.

List icons include [Material Symbols](https://github.com/google/material-design-icons) by Google, licensed under the Apache License 2.0. A copy of the license is included in [MaterialIcons-LICENSE.txt](app/src/main/assets/MaterialIcons-LICENSE.txt).
