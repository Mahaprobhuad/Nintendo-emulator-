package com.example.gameboyemulator.core

class Cartridge private constructor(
    private val rom: ByteArray,
    val title: String
) {
    fun readRom(address: Int): Int {
        require(address in ROM_START..ROM_END) {
            "Cartridge ROM address must be in the range 0x0000..0x7FFF"
        }

        return rom[address].toInt() and BYTE_MASK
    }

    companion object {
        private const val BYTE_MASK = 0xFF
        private const val ROM_START = 0x0000
        private const val ROM_END = 0x7FFF
        private const val ROM_SIZE_BYTES = 0x8000
        private const val HEADER_END = 0x150
        private const val TITLE_OFFSET = 0x134
        private const val TITLE_LENGTH = 16
        private const val CARTRIDGE_TYPE_OFFSET = 0x147
        private const val ROM_SIZE_OFFSET = 0x148
        private const val ROM_ONLY_TYPE = 0x00
        private const val ROM_ONLY_SIZE_CODE = 0x00

        fun fromBytes(image: ByteArray): Cartridge {
            require(image.size >= HEADER_END) {
                "Cartridge image is too small to contain a complete Game Boy header"
            }

            val cartridgeType = image[CARTRIDGE_TYPE_OFFSET].toInt() and BYTE_MASK
            require(cartridgeType == ROM_ONLY_TYPE) {
                "Unsupported cartridge type 0x${cartridgeType.toString(16).padStart(2, '0')}; " +
                    "only ROM-only cartridges are supported"
            }

            val romSizeCode = image[ROM_SIZE_OFFSET].toInt() and BYTE_MASK
            require(romSizeCode == ROM_ONLY_SIZE_CODE) {
                "Only 32 KiB ROM-only cartridge images are supported"
            }
            require(image.size == ROM_SIZE_BYTES) {
                "ROM-only cartridge image must be exactly $ROM_SIZE_BYTES bytes"
            }

            val title = String(image, TITLE_OFFSET, TITLE_LENGTH, Charsets.US_ASCII)
                .trimEnd('\u0000', ' ')
            return Cartridge(image.copyOf(), title)
        }
    }
}
