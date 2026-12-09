package ru.smak.fractal05_405_2026.domain

import org.jetbrains.skia.TextBlob
import ru.smak.fractal05_405_2026.application.Converter
import kotlin.concurrent.thread
import kotlin.math.cos
import kotlin.math.sin

class FractalRenderer(
    private val fractal: AlgebraicFractal,
    private val colorScheme: (Float) -> Int, // Принимаем цветовую схему
) {
    fun render(plane: Plane): IntArray {
        val width = plane.width
        val height = plane.height

        require(width > 0 && height > 0)

        val pixels = IntArray(width * height)
        val threadCount = minOf(
            Runtime.getRuntime().availableProcessors().coerceAtLeast(1),
            height
        )
        (0..<threadCount).map{ t ->
            thread {
                for (y in t ..< height step threadCount) {
                    val yC = Converter.yScrToCrt(y.toFloat(), plane)
                    for (x in 0..<width){
                        val xC = Converter.xScrToCrt(x.toFloat(), plane)
                        val value = fractal.isInSet(Complex(xC, yC))
                        pixels[y * width + x] = colorScheme(value) // используем colorScheme
                    }
                }
            }
        }.forEach { it.join() }
        return pixels
    }

}