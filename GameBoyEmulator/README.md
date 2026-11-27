# Game Boy Emulator starter

A beginner-friendly Android starter project for building a Game Boy emulator in Kotlin.
The first component is a simple 64 KB memory bus with echo RAM and unusable-area behavior.

## Open and run

Open this folder in Android Studio, let Gradle sync, then run the `app` configuration on an
Android emulator or connected phone.

To run the memory unit tests from PowerShell:

```powershell
.\gradlew.bat test
```

The Android app is currently a placeholder screen. The memory implementation also treats
cartridge, video, and hardware-register regions as ordinary storage for now; implement those
as dedicated components as the emulator grows. No game ROMs are included.
