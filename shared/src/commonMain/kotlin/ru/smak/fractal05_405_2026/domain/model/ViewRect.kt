package ru.smak.fractal05_405_2026.domain.model

import ru.smak.fractal05_405_2026.domain.plane.Plane

data class ViewRect(
    val xMin: Double,
    val xMax: Double,
    val yMin: Double,
    val yMax: Double
){
    init{
        require(xMax > xMin && yMax > yMin)
    }

    fun ToPlane(width: Int, height: Int): Plane {
        return Plane(
            xMin,
            xMax,
            yMin,
            yMax,
            width,
            height
        )
    }
}