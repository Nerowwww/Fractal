package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.application.Converter
import ru.smak.fractal05_405_2026.domain.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.ui.rendering.Rect
import kotlin.collections.copy
import ru.smak.fractal05_405_2026.domain.FractalType
import ru.smak.fractal05_405_2026.domain.ColorSchemeType

class MainViewModel: ViewModel() {
    var plane: Plane by mutableStateOf(Plane(
        -2.0,
        1.0,
        -1.0,
        1.0
    ))

    var showSelection by mutableStateOf(false)

    var selectionRect by mutableStateOf(Rect())

    var currentFormulaType by mutableStateOf(FractalType.SQUARE)
    var currentColorType by mutableStateOf(ColorSchemeType.ORIGINAL)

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