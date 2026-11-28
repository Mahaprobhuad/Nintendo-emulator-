# Game Boy Emulator starter

A beginner-friendly Android starter project for building a Game Boy emulator in Kotlin.
It currently includes a simple memory bus, ROM-only cartridge loading, an early LR35902 CPU
instruction subset, and a first-pass background renderer.

The CPU supports NOP, 8-bit and 16-bit loads, loads through BC/DE/HL, HL auto-increment and
decrement, 8-bit and 16-bit increment/decrement, and basic ADD/SUB operations. Unsupported
opcodes throw an exception instead of silently behaving as no-ops.

The cartridge loader currently accepts 32 KiB ROM-only images (cartridge type `0x00`) and rejects
unsupported mappers or ROM sizes. The Android app does not have a ROM picker yet.

The PPU can render a 160-by-144 Game Boy background from tile data, the background tile map, scroll
registers, and the grayscale background palette. It does not yet emulate PPU timing, window layers,
sprites, interrupts, or display ROM frames in the Android app.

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
