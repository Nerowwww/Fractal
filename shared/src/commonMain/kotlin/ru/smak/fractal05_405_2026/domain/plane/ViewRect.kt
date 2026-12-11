package ru.smak.fractal05_405_2026.domain.plane

data class ViewRect(
    val xMin: Double,
    val xMax: Double,
    val yMin: Double,
    val yMax: Double
) {
    val centerX: Double get() = (xMin + xMax) / 2.0
    val centerY: Double get() = (yMin + yMax) / 2.0
    val spanX: Double get() = xMax - xMin
    val spanY: Double get() = yMax - yMin

    fun toPlane(width: Int, height: Int): Plane {
        return Plane(xMin, xMax, yMin, yMax, width, height)
    }
}