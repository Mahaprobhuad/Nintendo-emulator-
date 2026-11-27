package com.example.gameboyemulator.core

import org.junit.Assert.assertEquals
import org.junit.Test

class CartridgeTest {
    @Test
    fun readsUnsignedBytesAndParsesTheTitle() {
        val image = validRom()
        image[0] = 0xA5.toByte()
        image[0x7FFF] = 0xD2.toByte()
        "TEST".toByteArray(Charsets.US_ASCII).copyInto(image, TITLE_OFFSET)

        val cartridge = Cartridge.fromBytes(image)

        assertEquals("TEST", cartridge.title)
        assertEquals(0xA5, cartridge.readRom(0x0000))
        assertEquals(0xD2, cartridge.readRom(0x7FFF))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsImagesTooSmallForAHeader() {
        Cartridge.fromBytes(ByteArray(0x14F))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnsupportedMapperTypes() {
        val image = validRom()
        image[CARTRIDGE_TYPE_OFFSET] = 0x01

        Cartridge.fromBytes(image)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnsupportedRomSizes() {
        val image = validRom()
        image[ROM_SIZE_OFFSET] = 0x01

        Cartridge.fromBytes(image)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsImageSizeThatDoesNotMatchItsRomHeader() {
        Cartridge.fromBytes(validRom().copyOf(0x8001))
    }

    private fun validRom(): ByteArray = ByteArray(ROM_SIZE_BYTES).apply {
        this[CARTRIDGE_TYPE_OFFSET] = ROM_ONLY_TYPE.toByte()
        this[ROM_SIZE_OFFSET] = ROM_ONLY_SIZE_CODE.toByte()
    }

    private companion object {
        const val ROM_SIZE_BYTES = 0x8000
        const val TITLE_OFFSET = 0x134
        const val CARTRIDGE_TYPE_OFFSET = 0x147
        const val ROM_SIZE_OFFSET = 0x148
        const val ROM_ONLY_TYPE = 0x00
        const val ROM_ONLY_SIZE_CODE = 0x00
    }
}
