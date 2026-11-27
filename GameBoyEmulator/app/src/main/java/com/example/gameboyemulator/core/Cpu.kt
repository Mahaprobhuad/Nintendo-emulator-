package com.example.gameboyemulator.core

class Cpu(private val memory: Memory) {
    var a = 0
        private set
    var f = 0
        private set
    var b = 0
        private set
    var c = 0
        private set
    var d = 0
        private set
    var e = 0
        private set
    var h = 0
        private set
    var l = 0
        private set
    var pc = 0
        set(value) {
            require(value in 0..MAX_WORD) { "PC must be a 16-bit value" }
            field = value
        }
    var sp = 0
        private set

    val af: Int
        get() = (a shl BYTE_SHIFT) or f
    val bc: Int
        get() = (b shl BYTE_SHIFT) or c
    val de: Int
        get() = (d shl BYTE_SHIFT) or e
    val hl: Int
        get() = (h shl BYTE_SHIFT) or l

    fun step(): Int {
        val opcodeAddress = pc
        val opcode = fetchByte()

        return when {
            opcode == 0x00 -> 4
            opcode in LOAD_WORD_IMMEDIATE_OPCODES -> {
                setPair((opcode ushr 4) and PAIR_INDEX_MASK, fetchWord())
                12
            }
            opcode == 0x02 -> {
                memory.write(bc, a)
                8
            }
            opcode == 0x0A -> {
                a = memory.read(bc)
                8
            }
            opcode == 0x12 -> {
                memory.write(de, a)
                8
            }
            opcode == 0x1A -> {
                a = memory.read(de)
                8
            }
            opcode == 0x22 -> {
                memory.write(hl, a)
                setPair(HL_PAIR_INDEX, (hl + 1) and MAX_WORD)
                8
            }
            opcode == 0x2A -> {
                a = memory.read(hl)
                setPair(HL_PAIR_INDEX, (hl + 1) and MAX_WORD)
                8
            }
            opcode == 0x32 -> {
                memory.write(hl, a)
                setPair(HL_PAIR_INDEX, (hl - 1) and MAX_WORD)
                8
            }
            opcode == 0x3A -> {
                a = memory.read(hl)
                setPair(HL_PAIR_INDEX, (hl - 1) and MAX_WORD)
                8
            }
            opcode == ADD_IMMEDIATE_OPCODE -> {
                add(fetchByte())
                8
            }
            opcode == SUBTRACT_IMMEDIATE_OPCODE -> {
                subtract(fetchByte())
                8
            }
            opcode in REGISTER_TO_REGISTER_OPCODES -> executeRegisterLoad(opcode)
            (opcode and REGISTER_OPCODE_MASK) == LOAD_BYTE_IMMEDIATE_PATTERN -> {
                val destination = (opcode ushr 3) and REGISTER_INDEX_MASK
                writeRegister(destination, fetchByte())
                if (destination == MEMORY_REGISTER_INDEX) 12 else 8
            }
            (opcode and REGISTER_OPCODE_MASK) == INCREMENT_REGISTER_PATTERN ->
                executeIncrement(opcode)
            (opcode and REGISTER_OPCODE_MASK) == DECREMENT_REGISTER_PATTERN ->
                executeDecrement(opcode)
            (opcode and PAIR_OPCODE_MASK) == INCREMENT_PAIR_PATTERN -> {
                val pairIndex = (opcode ushr 4) and PAIR_INDEX_MASK
                setPair(pairIndex, (readPair(pairIndex) + 1) and MAX_WORD)
                8
            }
            (opcode and PAIR_OPCODE_MASK) == DECREMENT_PAIR_PATTERN -> {
                val pairIndex = (opcode ushr 4) and PAIR_INDEX_MASK
                setPair(pairIndex, (readPair(pairIndex) - 1) and MAX_WORD)
                8
            }
            opcode in ADD_REGISTER_OPCODES -> {
                add(readRegister(opcode and REGISTER_INDEX_MASK))
                if ((opcode and REGISTER_INDEX_MASK) == MEMORY_REGISTER_INDEX) 8 else 4
            }
            opcode in SUBTRACT_REGISTER_OPCODES -> {
                subtract(readRegister(opcode and REGISTER_INDEX_MASK))
                if ((opcode and REGISTER_INDEX_MASK) == MEMORY_REGISTER_INDEX) 8 else 4
            }
            else -> throw UnsupportedOperationException(
                "Unsupported opcode 0x${opcode.toString(16).padStart(2, '0')} " +
                    "at 0x${opcodeAddress.toString(16).padStart(4, '0')}"
            )
        }
    }

    private fun executeRegisterLoad(opcode: Int): Int {
        val destination = (opcode ushr 3) and REGISTER_INDEX_MASK
        val source = opcode and REGISTER_INDEX_MASK

        if (opcode == HALT_OPCODE) {
            throw UnsupportedOperationException(
                "Unsupported opcode 0x${opcode.toString(16).padStart(2, '0')} " +
                    "at 0x${((pc - 1) and MAX_WORD).toString(16).padStart(4, '0')}"
            )
        }

        writeRegister(destination, readRegister(source))
        return if (destination == MEMORY_REGISTER_INDEX || source == MEMORY_REGISTER_INDEX) 8 else 4
    }

    private fun executeIncrement(opcode: Int): Int {
        val register = (opcode ushr 3) and REGISTER_INDEX_MASK
        val value = readRegister(register)
        val result = (value + 1) and BYTE_MASK
        writeRegister(register, result)
        f = (f and CARRY_FLAG) or
            (if (result == 0) ZERO_FLAG else 0) or
            (if ((value and NIBBLE_MASK) == NIBBLE_MASK) HALF_CARRY_FLAG else 0)
        return if (register == MEMORY_REGISTER_INDEX) 12 else 4
    }

    private fun executeDecrement(opcode: Int): Int {
        val register = (opcode ushr 3) and REGISTER_INDEX_MASK
        val value = readRegister(register)
        val result = (value - 1) and BYTE_MASK
        writeRegister(register, result)
        f = (f and CARRY_FLAG) or SUBTRACT_FLAG or
            (if (result == 0) ZERO_FLAG else 0) or
            (if ((value and NIBBLE_MASK) == 0) HALF_CARRY_FLAG else 0)
        return if (register == MEMORY_REGISTER_INDEX) 12 else 4
    }

    private fun add(value: Int) {
        val result = a + value
        f = (if ((result and BYTE_MASK) == 0) ZERO_FLAG else 0) or
            (if ((a and NIBBLE_MASK) + (value and NIBBLE_MASK) > NIBBLE_MASK) {
                HALF_CARRY_FLAG
            } else {
                0
            }) or
            (if (result > BYTE_MASK) CARRY_FLAG else 0)
        a = result and BYTE_MASK
    }

    private fun subtract(value: Int) {
        val result = a - value
        f = SUBTRACT_FLAG or
            (if ((result and BYTE_MASK) == 0) ZERO_FLAG else 0) or
            (if ((a and NIBBLE_MASK) < (value and NIBBLE_MASK)) HALF_CARRY_FLAG else 0) or
            (if (a < value) CARRY_FLAG else 0)
        a = result and BYTE_MASK
    }

    private fun fetchByte(): Int {
        val value = memory.read(pc)
        pc = (pc + 1) and MAX_WORD
        return value
    }

    private fun fetchWord(): Int {
        val low = fetchByte()
        val high = fetchByte()
        return (high shl BYTE_SHIFT) or low
    }

    private fun readRegister(index: Int): Int = when (index) {
        0 -> b
        1 -> c
        2 -> d
        3 -> e
        4 -> h
        5 -> l
        MEMORY_REGISTER_INDEX -> memory.read(hl)
        else -> a
    }

    private fun writeRegister(index: Int, value: Int) {
        val byteValue = value and BYTE_MASK
        when (index) {
            0 -> b = byteValue
            1 -> c = byteValue
            2 -> d = byteValue
            3 -> e = byteValue
            4 -> h = byteValue
            5 -> l = byteValue
            MEMORY_REGISTER_INDEX -> memory.write(hl, byteValue)
            else -> a = byteValue
        }
    }

    private fun readPair(index: Int): Int = when (index) {
        0 -> bc
        1 -> de
        HL_PAIR_INDEX -> hl
        else -> sp
    }

    private fun setPair(index: Int, value: Int) {
        val wordValue = value and MAX_WORD
        when (index) {
            0 -> {
                b = wordValue ushr BYTE_SHIFT
                c = wordValue and BYTE_MASK
            }
            1 -> {
                d = wordValue ushr BYTE_SHIFT
                e = wordValue and BYTE_MASK
            }
            HL_PAIR_INDEX -> {
                h = wordValue ushr BYTE_SHIFT
                l = wordValue and BYTE_MASK
            }
            else -> sp = wordValue
        }
    }

    private companion object {
        const val BYTE_SHIFT = 8
        const val BYTE_MASK = 0xFF
        const val MAX_WORD = 0xFFFF
        const val NIBBLE_MASK = 0x0F
        const val REGISTER_INDEX_MASK = 0x07
        const val PAIR_INDEX_MASK = 0x03
        const val REGISTER_OPCODE_MASK = 0xC7
        const val PAIR_OPCODE_MASK = 0xCF
        const val LOAD_BYTE_IMMEDIATE_PATTERN = 0x06
        const val INCREMENT_REGISTER_PATTERN = 0x04
        const val DECREMENT_REGISTER_PATTERN = 0x05
        const val INCREMENT_PAIR_PATTERN = 0x03
        const val DECREMENT_PAIR_PATTERN = 0x0B
        const val MEMORY_REGISTER_INDEX = 6
        const val HL_PAIR_INDEX = 2
        const val HALT_OPCODE = 0x76
        const val ZERO_FLAG = 0x80
        const val SUBTRACT_FLAG = 0x40
        const val HALF_CARRY_FLAG = 0x20
        const val CARRY_FLAG = 0x10
        val LOAD_WORD_IMMEDIATE_OPCODES = setOf(0x01, 0x11, 0x21, 0x31)
        val REGISTER_TO_REGISTER_OPCODES = 0x40..0x7F
        val ADD_REGISTER_OPCODES = 0x80..0x87
        val SUBTRACT_REGISTER_OPCODES = 0x90..0x97
        const val ADD_IMMEDIATE_OPCODE = 0xC6
        const val SUBTRACT_IMMEDIATE_OPCODE = 0xD6
    }
}
