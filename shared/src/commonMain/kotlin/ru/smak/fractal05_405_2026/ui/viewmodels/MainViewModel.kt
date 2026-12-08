package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.application.Converter
import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.ui.rendering.Rect

class MainViewModel: ViewModel() {
    var plane: Plane by mutableStateOf(Plane(
        -2.0,
        1.0,
        -1.0,
        1.0
    ))

    var nMax by mutableStateOf(200)
        private set
    var rSquared by mutableStateOf(4.0)
        private set

    fun restoreFractal(savedPlane: Plane, iterations: Int, escapeRadiusSquared: Double) {
        plane = savedPlane.copy(width = plane.width, height = plane.height)
        nMax = iterations
        rSquared = escapeRadiusSquared
        showSelection = false
        selectionRect = Rect()
    }

    var showSelection by mutableStateOf(false)

    var selectionRect by mutableStateOf(Rect())

    fun onCanvasSizeChange(size: IntSize) {
        if (size.width <= 0 || size.height <= 0) return
        plane = plane.copy(width = size.width, height = size.height)
    }

    fun addSelectionPoint(point: Offset) {
        selectionRect = selectionRect.addPoint(point)
    }

    fun clearSelection() {
        if (selectionRect.isDefined) {
            val xMin = Converter.xScrToCrt(selectionRect.topLeft!!.x, plane)
            val yMax = Converter.yScrToCrt(selectionRect.topLeft!!.y, plane)
            val xMax = Converter.xScrToCrt(selectionRect.bottomRight!!.x, plane)
            val yMin = Converter.yScrToCrt(selectionRect.bottomRight!!.y, plane)

            plane = plane.copy(xMin, xMax, yMin, yMax)

        }

        selectionRect = selectionRect.clear()
    }
}