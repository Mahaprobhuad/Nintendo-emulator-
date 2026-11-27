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

    @Test(expected = IllegalArgumentException::class)
    fun rejectsAddressesOutsideThe16BitAddressSpace() {
        Memory().read(0x10000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsValuesOutsideThe8BitRange() {
        Memory().write(0xC000, 0x100)
    }
}
