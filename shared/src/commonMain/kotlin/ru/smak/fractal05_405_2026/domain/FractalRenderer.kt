package ru.smak.fractal05_405_2026.domain

import ru.smak.fractal05_405_2026.application.Converter
import kotlin.concurrent.thread
import kotlin.math.cos
import kotlin.math.sin

class FractalRenderer(
    private val fractal: AlgebraicFractal,
) {
    fun render(plane: Plane, nMax: Int? = null): IntArray {
        val width = plane.width
        val height = plane.height

        require(width > 0 && height > 0)

        val pixels = IntArray(width * height)
        val threadCount = minOf(
            Runtime.getRuntime().availableProcessors().coerceAtLeast(1),
            height
        )
        (0..<threadCount).map { t ->
            thread {
                for (y in t..<height step threadCount) {
                    val yC = Converter.yScrToCrt(y.toFloat(), plane)
                    for (x in 0..<width) {
                        val xC = Converter.xScrToCrt(x.toFloat(), plane)
                        val point = Complex(xC, yC)
                        val value = if (nMax != null) {
                            fractal.isInSet(point, nMax)
                        } else {
                            fractal.isInSet(point)
                        }
                        pixels[y * width + x] = colorFor(value)
                    }
                }
            }
        }.forEach { it.join() }
        return pixels
    }

    private fun colorFor(value: Float): Int {
        if (value == 1f) return 0xFF000000.toInt()

        fun channel(v: Float): Int = (v.coerceIn(0f, 1f) * 255f).toInt()

        val r = channel((cos(12f * value) + 1f) / 2f)
        val g = channel((sin(17f * value) * cos(18f * (1f - value)) + 1f) / 2f)
        val cosValue = cos(11f * value)
        val b = channel(cosValue * cosValue)

        return 0xFF shl 24 or (r shl 16) or (g shl 8) or b
    }
}