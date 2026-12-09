package ru.smak.fractal05_405_2026.domain

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.pow

object ColorSchemes {
    // 1. Оригинальная схема, по умолчанию
    val Original: (Float) -> Int = { value ->
        if (value == 1f) 0xFF000000.toInt()
        else {
            fun channel(v: Float): Int = (v.coerceIn(0f, 1f) * 255f).toInt()
            val r = channel((cos(12f * value) + 1f) / 2f)
            val g = channel((sin(17f * value) * cos(18f * (1f - value)) + 1f) / 2f)
            val b = channel(cos(11f * value) * cos(11f * value))
            (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
    }

    // 2. Огонь
    val Fire: (Float) -> Int = { value ->
        if (value == 1f) 0xFF000000.toInt()
        else {
            fun channel(v: Float): Int = (v.coerceIn(0f, 1f) * 255f).toInt()
            val r = channel((cos(4f * value) + 1f) / 2f)
            val g = channel((sin(4f * value) + 1f) / 2f)
            val b = channel((cos(8f * value) + 1f) / 4f)
            (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
    }

    // 3. Океан
    val Ocean: (Float) -> Int = { value ->
        if (value == 1f) 0xFF000000.toInt()
        else {
            fun channel(v: Float): Int = (v.coerceIn(0f, 1f) * 255f).toInt()
            val r = channel((cos(5f * value) + 1f) / 6f)
            val g = channel((sin(6f * value) + 1f) / 2f)
            val b = channel((cos(4f * value) + 1f) / 2f)
            (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
    }
}