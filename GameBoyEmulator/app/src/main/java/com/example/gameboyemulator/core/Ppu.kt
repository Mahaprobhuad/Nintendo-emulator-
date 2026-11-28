package com.example.gameboyemulator.core

class Ppu(private val memory: Memory) {
    fun renderFrame(): IntArray {
        val pixels = IntArray(FRAME_WIDTH * FRAME_HEIGHT)
        val lcdControl = memory.read(LCD_CONTROL_REGISTER)
        if ((lcdControl and LCD_ENABLE_MASK) == 0) {
            pixels.fill(SHADES[0])
            return pixels
        }

        val backgroundPalette = memory.read(BACKGROUND_PALETTE_REGISTER)
        if ((lcdControl and BACKGROUND_ENABLE_MASK) == 0) {
            pixels.fill(SHADES[backgroundPalette and COLOR_ID_MASK])
            return pixels
        }

        val scrollY = memory.read(SCROLL_Y_REGISTER)
        val scrollX = memory.read(SCROLL_X_REGISTER)
        val tileMapBase = if ((lcdControl and BACKGROUND_MAP_MASK) != 0) {
            BACKGROUND_MAP_HIGH
        } else {
            BACKGROUND_MAP_LOW
        }

        for (y in 0 until FRAME_HEIGHT) {
            val backgroundY = (y + scrollY) and BYTE_MASK
            val tileY = backgroundY ushr TILE_SHIFT
            val tileRow = backgroundY and TILE_PIXEL_MASK

            for (x in 0 until FRAME_WIDTH) {
                val backgroundX = (x + scrollX) and BYTE_MASK
                val tileX = backgroundX ushr TILE_SHIFT
                val tileNumber = memory.read(tileMapBase + tileY * TILE_MAP_WIDTH + tileX)
                val tileRowAddress = tileRowAddress(lcdControl, tileNumber, tileRow)
                val bit = TILE_PIXEL_MASK - (backgroundX and TILE_PIXEL_MASK)
                val colorId = ((memory.read(tileRowAddress) ushr bit) and 1) or
                    (((memory.read(tileRowAddress + 1) ushr bit) and 1) shl 1)
                val shade = (backgroundPalette ushr (colorId * BITS_PER_COLOR_ID)) and COLOR_ID_MASK
                pixels[y * FRAME_WIDTH + x] = SHADES[shade]
            }
        }

        return pixels
    }

    private fun tileRowAddress(lcdControl: Int, tileNumber: Int, tileRow: Int): Int {
        val tileAddress = if ((lcdControl and UNSIGNED_TILE_DATA_MASK) != 0) {
            UNSIGNED_TILE_DATA_BASE + tileNumber * TILE_BYTES
        } else {
            val signedTileNumber = if (tileNumber < 0x80) tileNumber else tileNumber - 0x100
            SIGNED_TILE_DATA_BASE + signedTileNumber * TILE_BYTES
        }
        return tileAddress + tileRow * BYTES_PER_TILE_ROW
    }

    companion object {
        const val FRAME_WIDTH = 160
        const val FRAME_HEIGHT = 144

        private const val BYTE_MASK = 0xFF
        private const val TILE_SHIFT = 3
        private const val TILE_PIXEL_MASK = 0x07
        private const val TILE_BYTES = 16
        private const val BYTES_PER_TILE_ROW = 2
        private const val TILE_MAP_WIDTH = 32
        private const val COLOR_ID_MASK = 0x03
        private const val BITS_PER_COLOR_ID = 2
        private const val LCD_CONTROL_REGISTER = 0xFF40
        private const val SCROLL_Y_REGISTER = 0xFF42
        private const val SCROLL_X_REGISTER = 0xFF43
        private const val BACKGROUND_PALETTE_REGISTER = 0xFF47
        private const val LCD_ENABLE_MASK = 0x80
        private const val BACKGROUND_ENABLE_MASK = 0x01
        private const val BACKGROUND_MAP_MASK = 0x08
        private const val UNSIGNED_TILE_DATA_MASK = 0x10
        private const val BACKGROUND_MAP_LOW = 0x9800
        private const val BACKGROUND_MAP_HIGH = 0x9C00
        private const val UNSIGNED_TILE_DATA_BASE = 0x8000
        private const val SIGNED_TILE_DATA_BASE = 0x9000
        private val SHADES = intArrayOf(
            0xFFFFFFFF.toInt(),
            0xFFAAAAAA.toInt(),
            0xFF555555.toInt(),
            0xFF000000.toInt()
        )
    }
}
