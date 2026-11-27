package com.example.gameboyemulator.core

class Memory {
    private val bytes = ByteArray(ADDRESS_SPACE_SIZE)

    fun read(address: Int): Int {
        require(address in 0..MAX_ADDRESS) { "Address must be a 16-bit value" }

        if (address in UNUSABLE_START..UNUSABLE_END) {
            return UNUSABLE_READ_VALUE
        }

        return bytes[backingAddress(address)].toInt() and BYTE_MASK
    }

    fun write(address: Int, value: Int) {
        require(address in 0..MAX_ADDRESS) { "Address must be a 16-bit value" }
        require(value in 0..BYTE_MASK) { "Value must be an 8-bit value" }

        if (address in UNUSABLE_START..UNUSABLE_END) {
            return
        }

        bytes[backingAddress(address)] = value.toByte()
    }

    private fun backingAddress(address: Int): Int =
        if (address in ECHO_START..ECHO_END) address - ECHO_OFFSET else address

    private companion object {
        const val ADDRESS_SPACE_SIZE = 0x10000
        const val MAX_ADDRESS = 0xFFFF
        const val BYTE_MASK = 0xFF
        const val ECHO_START = 0xE000
        const val ECHO_END = 0xFDFF
        const val ECHO_OFFSET = 0x2000
        const val UNUSABLE_START = 0xFEA0
        const val UNUSABLE_END = 0xFEFF
        const val UNUSABLE_READ_VALUE = 0xFF
    }
}
