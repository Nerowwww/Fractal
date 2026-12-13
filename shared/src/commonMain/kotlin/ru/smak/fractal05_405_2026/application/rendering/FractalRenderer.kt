package ru.smak.fractal05_405_2026.application.rendering

import ru.smak.fractal05_405_2026.domain.color.ColorSchemes
import ru.smak.fractal05_405_2026.domain.math.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.math.Complex
import ru.smak.fractal05_405_2026.domain.plane.Converter
import ru.smak.fractal05_405_2026.domain.plane.Plane
import java.util.stream.IntStream

class FractalRenderer(
    private val fractal: AlgebraicFractal,
    private val colorScheme: (Float) -> Int = ColorSchemes.Original,
) {
    fun render(plane: Plane, nMax: Int? = null): IntArray {
        val width = plane.width
        val height = plane.height

        require(width > 0 && height > 0)

        val pixels = IntArray(width * height)
        // Parallel streams reuse JVM workers instead of starting new threads per frame.
        IntStream.range(0, height).parallel().forEach { y ->
            val yC = Converter.yScrToCrt(y.toFloat(), plane)
            for (x in 0 until width) {
                val xC = Converter.xScrToCrt(x.toFloat(), plane)
                val point = Complex(xC, yC)
                val value = if (nMax != null) {
                    fractal.isInSet(point, nMax)
                } else {
                    fractal.isInSet(point)
                }
                pixels[y * width + x] = colorScheme(value)
            }
        }
        return pixels
    }

}
