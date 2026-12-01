# Game Boy Emulator starter

A beginner-friendly Android starter project for building a Game Boy emulator in Kotlin.
It currently includes a simple memory bus, ROM-only cartridge loading, an early LR35902 CPU
instruction subset, and a first-pass background renderer.

The CPU supports NOP, 8-bit and 16-bit loads, loads through BC/DE/HL, HL auto-increment and
decrement, 8-bit and 16-bit increment/decrement, and basic ADD/SUB operations. Unsupported
opcodes throw an exception instead of silently behaving as no-ops.

The cartridge loader currently accepts 32 KiB ROM-only images (cartridge type `0x00`) and rejects
unsupported mappers or ROM sizes. The Android app does not yet load game ROMs.

The PPU can render a 160-by-144 Game Boy background from tile data, the background tile map, scroll
registers, and the grayscale background palette. The Android app displays a built-in PPU graphics
test on launch; it does not yet load or run game ROMs. PPU timing, window layers, sprites, and
interrupts are also not implemented.

## Open and run

Open this folder in Android Studio, let Gradle sync, then run the `app` configuration on an
Android emulator or connected phone. The app opens the built-in graphics test screen.

To run the memory and graphics unit tests from PowerShell:

```powershell
.\gradlew.bat test
```

No game ROMs are included. Current memory mapping treats video and hardware-register regions as
ordinary storage; those still need dedicated hardware behavior for a playable emulator.
