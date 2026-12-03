package com.example.gameboyemulator

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.gameboyemulator.core.Memory
import com.example.gameboyemulator.core.Ppu

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val memory = createGraphicsDemoMemory()
        val display = PpuDisplayView(this).apply {
            displayFrame(Ppu(memory).renderFrame())
            contentDescription = "Built-in Game Boy graphics test pattern"
            background = roundedBackground(COLOR_DISPLAY, 14)
            clipToOutline = true
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(24), dp(24), dp(32))
            setBackgroundColor(COLOR_BACKGROUND)
        }

        val brand = TextView(this).apply {
            text = "GB"
            textSize = 16f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setTextColor(COLOR_BRAND_TEXT)
            background = roundedBackground(COLOR_BRAND, 16)
        }
        content.addView(brand, LinearLayout.LayoutParams(dp(48), dp(48)))

        content.addView(
            label("GAME BOY", 12f, COLOR_SECONDARY, bold = true).apply {
                letterSpacing = 0.12f
                gravity = Gravity.CENTER
            },
            spaced(matchWidth(), top = 18)
        )
        content.addView(
            label("Graphics preview", 30f, COLOR_TEXT, bold = true).apply {
                gravity = Gravity.CENTER
                setLineSpacing(0f, 1.04f)
            },
            spaced(matchWidth(), top = 8)
        )
        content.addView(
            label("A first look at the Game Boy picture processor.", 15f, COLOR_SECONDARY)
                .apply {
                    gravity = Gravity.CENTER
                    setLineSpacing(dp(3).toFloat(), 1f)
                },
            spaced(matchWidth(), top = 8, bottom = 24)
        )

        val previewCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = roundedBackground(COLOR_SURFACE, 24, COLOR_BORDER)
        }
        val previewHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        previewHeader.addView(
            label("DISPLAY", 12f, COLOR_SECONDARY, bold = true).apply {
                letterSpacing = 0.08f
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        previewHeader.addView(
            label("160 × 144", 12f, COLOR_BRAND_TEXT, bold = true).apply {
                setPadding(dp(10), dp(6), dp(10), dp(6))
                background = roundedBackground(COLOR_BRAND, 20)
            }
        )
        previewCard.addView(previewHeader, matchWidth())

        val frameWidth = minOf(
            resources.displayMetrics.widthPixels - dp(80),
            dp(MAX_PREVIEW_WIDTH_DP)
        )
        val frameHeight = frameWidth * Ppu.FRAME_HEIGHT / Ppu.FRAME_WIDTH
        previewCard.addView(
            display,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                frameHeight
            ).apply {
                topMargin = dp(14)
                gravity = Gravity.CENTER_HORIZONTAL
            }
        )
        content.addView(previewCard, matchWidth())

        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = roundedBackground(COLOR_INFO_SURFACE, 20)
        }
        val infoIcon = TextView(this).apply {
            text = "i"
            textSize = 15f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setTextColor(COLOR_BRAND_TEXT)
            background = roundedBackground(COLOR_BRAND, 20)
        }
        infoCard.addView(infoIcon, LinearLayout.LayoutParams(dp(30), dp(30)))
        val infoText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        infoText.addView(label("Built-in test pattern", 14f, COLOR_TEXT, bold = true))
        infoText.addView(
            label(
                "ROM loading and gameplay aren’t available yet.",
                13f,
                COLOR_SECONDARY
            ).apply {
                setLineSpacing(dp(2).toFloat(), 1f)
            },
            spaced(matchWidth(), top = 3)
        )
        infoCard.addView(
            infoText,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )
        content.addView(infoCard, spaced(matchWidth(), top = 16))

        val page = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(COLOR_BACKGROUND)
            addView(content, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        setContentView(page)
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

    private fun label(
        textValue: String,
        sizeSp: Float,
        color: Int,
        bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = textValue
        textSize = sizeSp
        setTextColor(color)
        if (bold) {
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
    }

    private fun roundedBackground(
        color: Int,
        radiusDp: Int,
        strokeColor: Int? = null
    ): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
        if (strokeColor != null) {
            setStroke(dp(1), strokeColor)
        }
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun spaced(
        params: LinearLayout.LayoutParams,
        top: Int = 0,
        bottom: Int = 0
    ) = params.apply {
        topMargin = dp(top)
        bottomMargin = dp(bottom)
    }

    private companion object {
        const val MAX_PREVIEW_WIDTH_DP = 480
        val COLOR_BACKGROUND = Color.rgb(248, 249, 250)
        val COLOR_SURFACE = Color.WHITE
        val COLOR_INFO_SURFACE = Color.rgb(241, 245, 249)
        val COLOR_BORDER = Color.rgb(232, 234, 237)
        val COLOR_TEXT = Color.rgb(32, 33, 36)
        val COLOR_SECONDARY = Color.rgb(95, 99, 104)
        val COLOR_BRAND = Color.rgb(232, 240, 232)
        val COLOR_BRAND_TEXT = Color.rgb(43, 82, 52)
        val COLOR_DISPLAY = Color.rgb(220, 232, 220)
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
