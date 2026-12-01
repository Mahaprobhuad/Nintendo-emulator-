package com.example.gameboyemulator

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.example.gameboyemulator.core.Memory
import com.example.gameboyemulator.core.Ppu

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val memory = createGraphicsDemoMemory()
        val display = PpuDisplayView(this).apply {
            displayFrame(Ppu(memory).renderFrame())
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(24, 28, 36))
            setPadding(dp(20), dp(28), dp(20), dp(20))
            addView(TextView(this@MainActivity).apply {
                text = "Game Boy Emulator"
                textSize = 24f
                setTextColor(Color.WHITE)
            })
            addView(TextView(this@MainActivity).apply {
                text = "Graphics test - no game ROM is running"
                textSize = 14f
                setTextColor(Color.LTGRAY)
                setPadding(0, dp(8), 0, dp(16))
            })
            addView(display, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            ))
            addView(TextView(this@MainActivity).apply {
                text = "This screen displays a built-in tile pattern through the PPU. " +
                    "Game ROM loading and gameplay are not implemented yet."
                textSize = 14f
                setTextColor(Color.LTGRAY)
                setPadding(0, dp(16), 0, 0)
            })
        }

        setContentView(content)
    }

    private fun createGraphicsDemoMemory(): Memory {
        val memory = Memory()
        memory.write(LCD_CONTROL_REGISTER, LCD_ENABLED or BACKGROUND_ENABLED or UNSIGNED_TILE_DATA)
        memory.write(BACKGROUND_PALETTE_REGISTER, IDENTITY_PALETTE)

        for (tile in 0 until DEMO_TILE_COUNT) {
            for (row in 0 until TILE_SIZE) {
                var lowPlane = 0
                var highPlane = 0
                for (column in 0 until TILE_SIZE) {
                    val colorId = (column / 2 + row / 2 + tile) % COLOR_COUNT
                    val bit = TILE_SIZE - 1 - column
                    lowPlane = lowPlane or ((colorId and 1) shl bit)
                    highPlane = highPlane or (((colorId ushr 1) and 1) shl bit)
                }
                val rowAddress = TILE_DATA_BASE + tile * BYTES_PER_TILE + row * BYTES_PER_TILE_ROW
                memory.write(rowAddress, lowPlane)
                memory.write(rowAddress + 1, highPlane)
            }
        }

        for (tileY in 0 until TILE_MAP_SIZE) {
            for (tileX in 0 until TILE_MAP_SIZE) {
                val tileNumber = (tileX + tileY) % DEMO_TILE_COUNT
                val mapAddress = BACKGROUND_MAP_BASE + tileY * TILE_MAP_SIZE + tileX
                memory.write(mapAddress, tileNumber)
            }
        }
        return memory
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val LCD_CONTROL_REGISTER = 0xFF40
        const val BACKGROUND_PALETTE_REGISTER = 0xFF47
        const val LCD_ENABLED = 0x80
        const val BACKGROUND_ENABLED = 0x01
        const val UNSIGNED_TILE_DATA = 0x10
        const val IDENTITY_PALETTE = 0xE4
        const val TILE_DATA_BASE = 0x8000
        const val BACKGROUND_MAP_BASE = 0x9800
        const val TILE_SIZE = 8
        const val TILE_MAP_SIZE = 32
        const val DEMO_TILE_COUNT = 4
        const val COLOR_COUNT = 4
        const val BYTES_PER_TILE = 16
        const val BYTES_PER_TILE_ROW = 2
    }
}
package com.example.gameboyemulator

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val message = TextView(this).apply {
            text = "Game Boy Emulator\n\nStarter project\n\nNext: connect the CPU to the memory bus."
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        setContentView(message)
    }
}
