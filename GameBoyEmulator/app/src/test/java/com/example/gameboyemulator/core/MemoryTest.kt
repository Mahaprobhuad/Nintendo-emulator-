package com.example.gameboyemulator.core

import org.junit.Assert.assertEquals
import org.junit.Test

class MemoryTest {
    @Test
    fun readsAndWritesUnsignedBytes() {
        val memory = Memory()

        memory.write(0xC000, 0xA5)

        assertEquals(0xA5, memory.read(0xC000))
    }

    @Test
    fun echoRamMirrorsWorkRamInBothDirections() {
        val memory = Memory()

        memory.write(0xC000, 0x42)
        assertEquals(0x42, memory.read(0xE000))

        memory.write(0xE001, 0xA5)
        assertEquals(0xA5, memory.read(0xC001))
    }

    @Test
    fun unusableMemoryReadsAsFFAndIgnoresWrites() {
        val memory = Memory()

        memory.write(0xFEA0, 0x12)

        assertEquals(0xFF, memory.read(0xFEA0))
    }

    @Test
    fun loadedCartridgeProvidesReadOnlyRomAndNoCartridgeRam() {
        val image = validRom()
        image[0x0100] = 0xA5.toByte()
        val memory = Memory()
        memory.loadCartridge(image)

        memory.write(0x0100, 0x12)
        memory.write(0xA000, 0x34)

        assertEquals(0xA5, memory.read(0x0100))
        assertEquals(0xFF, memory.read(0xA000))
    }

    @Test
    fun invalidCartridgeDoesNotReplacePreviouslyLoadedCartridge() {
        val image = validRom()
        image[0x0100] = 0x5A.toByte()
        val memory = Memory()
        memory.loadCartridge(image)

        try {
            memory.loadCartridge(byteArrayOf(0x00))
        } catch (_: IllegalArgumentException) {
            assertEquals(0x5A, memory.read(0x0100))
            return
        }

        throw AssertionError("Expected an invalid cartridge image to be rejected")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsAddressesOutsideThe16BitAddressSpace() {
        Memory().read(0x10000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsValuesOutsideThe8BitRange() {
        Memory().write(0xC000, 0x100)
    }

    private fun validRom(): ByteArray = ByteArray(ROM_SIZE_BYTES).apply {
        this[CARTRIDGE_TYPE_OFFSET] = ROM_ONLY_TYPE.toByte()
        this[ROM_SIZE_OFFSET] = ROM_ONLY_SIZE_CODE.toByte()
    }

    private companion object {
        const val ROM_SIZE_BYTES = 0x8000
        const val CARTRIDGE_TYPE_OFFSET = 0x147
        const val ROM_SIZE_OFFSET = 0x148
        const val ROM_ONLY_TYPE = 0x00
        const val ROM_ONLY_SIZE_CODE = 0x00
    }
}
