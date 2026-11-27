package com.example.gameboyemulator.core

import org.junit.Assert.assertEquals
import org.junit.Test

class CpuTest {
    @Test
    fun nopAdvancesProgramCounterAndUsesFourCycles() {
        val memory = Memory()
        memory.write(0x0000, 0x00)
        val cpu = Cpu(memory)

        assertEquals(4, cpu.step())
        assertEquals(1, cpu.pc)
    }

    @Test
    fun loadsImmediateWordsIntoRegisterPairs() {
        val memory = Memory()
        memory.write(0x0000, 0x21)
        memory.write(0x0001, 0x34)
        memory.write(0x0002, 0x12)
        val cpu = Cpu(memory)

        assertEquals(12, cpu.step())
        assertEquals(0x1234, cpu.hl)
        assertEquals(3, cpu.pc)
    }

    @Test
    fun loadsThroughHlAndTransfersBetweenRegisters() {
        val memory = Memory()
        val program = listOf(0x21, 0x00, 0xC0, 0x3E, 0x5A, 0x77, 0x7E)
        program.forEachIndexed { index, value -> memory.write(index, value) }
        val cpu = Cpu(memory)

        repeat(4) { cpu.step() }

        assertEquals(0x5A, memory.read(0xC000))
        assertEquals(0x5A, cpu.a)
        assertEquals(7, cpu.pc)
    }

    @Test
    fun addAndSubtractSetGameBoyFlags() {
        val memory = Memory()
        val program = listOf(0x3E, 0x10, 0xD6, 0x01, 0xC6, 0x01)
        program.forEachIndexed { index, value -> memory.write(index, value) }
        val cpu = Cpu(memory)

        cpu.step()
        cpu.step()
        assertEquals(0x0F, cpu.a)
        assertEquals(0x60, cpu.f)

        cpu.step()
        assertEquals(0x10, cpu.a)
        assertEquals(0x20, cpu.f)
    }

    @Test
    fun incrementAndDecrementUpdateFlagsAndPreserveCarry() {
        val memory = Memory()
        val program = listOf(0x3E, 0xFF, 0xC6, 0x01, 0x3C, 0x3D)
        program.forEachIndexed { index, value -> memory.write(index, value) }
        val cpu = Cpu(memory)

        repeat(3) { cpu.step() }
        assertEquals(0x01, cpu.a)
        assertEquals(0x10, cpu.f)

        cpu.step()
        assertEquals(0x00, cpu.a)
        assertEquals(0xD0, cpu.f)
    }

    @Test
    fun programCounterWrapsAtTheEndOfAddressSpace() {
        val memory = Memory()
        memory.write(0xFFFF, 0x00)
        val cpu = Cpu(memory)
        cpu.pc = 0xFFFF

        cpu.step()

        assertEquals(0x0000, cpu.pc)
    }

    @Test
    fun cpuFetchesInstructionsFromLoadedCartridge() {
        val image = ByteArray(0x8000)
        image[0] = 0x3E
        image[1] = 0x2A
        image[0x147] = 0x00
        image[0x148] = 0x00
        val memory = Memory()
        memory.loadCartridge(image)
        val cpu = Cpu(memory)

        cpu.step()

        assertEquals(0x2A, cpu.a)
        assertEquals(2, cpu.pc)
    }

    @Test(expected = UnsupportedOperationException::class)
    fun unsupportedOpcodesFailExplicitly() {
        val memory = Memory()
        memory.write(0x0000, 0xD3)

        Cpu(memory).step()
    }
}
