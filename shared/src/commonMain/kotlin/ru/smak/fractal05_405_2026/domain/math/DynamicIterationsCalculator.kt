package ru.smak.fractal05_405_2026.domain.math

import ru.smak.fractal05_405_2026.domain.plane.Plane
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.ulp

class DynamicIterationsCalculator(
    val baseNMax: Int = 200,
    val maxNMax: Int = 4000,
    private val initialXLength: Double = 3.0,
    private val initialYLength: Double = 2.0,
) {
    fun calculate(plane: Plane): Int {
        val dx = plane.xMax - plane.xMin
        val dy = plane.yMax - plane.yMin
        if (dx <= 0.0 || dy <= 0.0) return baseNMax

        val zoomX = initialXLength / dx
        val zoomY = initialYLength / dy
        val zoom = maxOf(zoomX, zoomY)
        if (!zoom.isFinite() || zoom <= 1.0) return baseNMax

        val maxCoord = maxOf(
            abs(plane.xMin),
            abs(plane.xMax),
            abs(plane.yMin),
            abs(plane.yMax),
            0.25,
        )
        val pixelSpan = maxOf(plane.width, plane.height, 1000)
        val precisionLimitLength = maxCoord.ulp * pixelSpan * 2.0

        val referenceInitialLength = if (zoomX >= zoomY) initialXLength else initialYLength
        val maxZoom = referenceInitialLength / precisionLimitLength
        if (!maxZoom.isFinite() || maxZoom <= 1.0) return maxNMax

        val progress = (ln(zoom) / ln(maxZoom)).coerceIn(0.0, 1.0)
        val result = baseNMax + (maxNMax - baseNMax) * progress.pow(1.3)
        return result.toInt().coerceIn(baseNMax, maxNMax)
    }
}