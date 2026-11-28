package com.example.gameboyemulator.core

import org.junit.Assert.assertEquals
import org.junit.Test

class PpuTest {
    @Test
    fun rendersTilePixelsUsingTheBackgroundPalette() {
        val memory = Memory()
        memory.write(LCD_CONTROL_REGISTER, LCD_ENABLED or BACKGROUND_ENABLED or UNSIGNED_TILE_DATA)
        memory.write(BACKGROUND_PALETTE_REGISTER, IDENTITY_PALETTE)
        memory.write(TILE_DATA_BASE, 0x80)
        memory.write(TILE_DATA_BASE + 1, 0x40)
        val frame = Ppu(memory).renderFrame()

        assertEquals(FRAME_WIDTH * FRAME_HEIGHT, frame.size)
        assertEquals(LIGHT_GRAY, frame[0])
        assertEquals(DARK_GRAY, frame[1])
        assertEquals(WHITE, frame[2])
    }

    @Test
    fun scrollsAcrossTheTileMapAndWrapsBackgroundCoordinates() {
        val memory = Memory()
        memory.write(LCD_CONTROL_REGISTER, LCD_ENABLED or BACKGROUND_ENABLED or UNSIGNED_TILE_DATA)
        memory.write(BACKGROUND_PALETTE_REGISTER, IDENTITY_PALETTE)
        memory.write(SCROLL_X_REGISTER, 0xFF)
        memory.write(SCROLL_Y_REGISTER, 0xFF)
        memory.write(BACKGROUND_MAP_BASE + 31 * TILE_MAP_WIDTH + 31, 1)
        memory.write(TILE_DATA_BASE + TILE_BYTES * 2 - 2, 0x01)

        val frame = Ppu(memory).renderFrame()

        assertEquals(LIGHT_GRAY, frame[0])
    }

    @Test
    fun usesSignedTileNumbersWhenLcdcSelectsSignedTileData() {
        val memory = Memory()
        memory.write(LCD_CONTROL_REGISTER, LCD_ENABLED or BACKGROUND_ENABLED)
        memory.write(BACKGROUND_PALETTE_REGISTER, IDENTITY_PALETTE)
        memory.write(BACKGROUND_MAP_BASE, 0xFF)
        memory.write(0x8FF0, 0x80)

        val frame = Ppu(memory).renderFrame()

        assertEquals(LIGHT_GRAY, frame[0])
    }

    @Test
    fun returnsWhiteFrameWhenLcdIsDisabled() {
        val frame = Ppu(Memory()).renderFrame()

        assertEquals(FRAME_WIDTH * FRAME_HEIGHT, frame.size)
        assertEquals(WHITE, frame.first())
        assertEquals(WHITE, frame.last())
    }

    @Test
    fun usesBackgroundColorZeroWhenBackgroundIsDisabled() {
        val memory = Memory()
        memory.write(LCD_CONTROL_REGISTER, LCD_ENABLED)
        memory.write(BACKGROUND_PALETTE_REGISTER, 0x03)

        val frame = Ppu(memory).renderFrame()

        assertEquals(BLACK, frame.first())
        assertEquals(BLACK, frame.last())
    }

    private companion object {
        const val FRAME_WIDTH = Ppu.FRAME_WIDTH
        const val FRAME_HEIGHT = Ppu.FRAME_HEIGHT
        const val TILE_MAP_WIDTH = 32
        const val TILE_BYTES = 16
        const val LCD_CONTROL_REGISTER = 0xFF40
        const val BACKGROUND_PALETTE_REGISTER = 0xFF47
        const val SCROLL_Y_REGISTER = 0xFF42
        const val SCROLL_X_REGISTER = 0xFF43
        const val LCD_ENABLED = 0x80
        const val BACKGROUND_ENABLED = 0x01
        const val UNSIGNED_TILE_DATA = 0x10
        const val IDENTITY_PALETTE = 0xE4
        const val BACKGROUND_MAP_BASE = 0x9800
        const val TILE_DATA_BASE = 0x8000
        const val WHITE = -1
        const val LIGHT_GRAY = -0x555556
        const val DARK_GRAY = -0xAAAAAB
        const val BLACK = -0x1000000
    }
}
