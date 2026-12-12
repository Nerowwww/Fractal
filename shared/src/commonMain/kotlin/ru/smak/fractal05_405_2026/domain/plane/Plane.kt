package ru.smak.fractal05_405_2026.domain.plane
import ru.smak.fractal05_405_2026.domain.model.ViewRect
data class Plane(
    var xMin: Double,
    var xMax: Double,
    var yMin: Double,
    var yMax: Double,
    var width: Int = 0,
    var height: Int = 0
){
    val xDen : Double
        get() = width / (xMax-xMin)
    val yDen : Double
        get() = height / (yMax-yMin)

    fun recomputePlane(newWidth: Int, newHeight: Int): Plane {
        if (newWidth <= 0 || newHeight <= 0) return copy(width = newWidth, height = newHeight)

        val targetRatio = newWidth.toDouble() / newHeight.toDouble()
        val baseW = xMax - xMin
        val baseH = yMax - yMin
        val baseRatio = baseW / baseH

        val nxMin: Double
        val nxMax: Double
        val nyMin: Double
        val nyMax: Double

        if (baseRatio > targetRatio) {
            val newH = baseW / targetRatio
            val extra = (newH - baseH) / 2.0
            nxMin = xMin
            nxMax = xMax
            nyMin = yMin - extra
            nyMax = yMax + extra
        } else {
            val newW = baseH * targetRatio
            val extra = (newW - baseW) / 2.0
            nxMin = xMin - extra
            nxMax = xMax + extra
            nyMin = yMin
            nyMax = yMax
        }

        return copy(
            xMin = nxMin,
            xMax = nxMax,
            yMin = nyMin,
            yMax = nyMax,
            width = newWidth,
            height = newHeight,
        )
    }
}

fun Plane.toViewRect(): ViewRect {
    return ViewRect(
        xMin = xMin,
        xMax = xMax,
        yMin = yMin,
        yMax = yMax
    )
}