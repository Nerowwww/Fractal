package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.application.Converter
import ru.smak.fractal05_405_2026.domain.DynamicIterationsCalculator
import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.domain.RenderConfig
import ru.smak.fractal05_405_2026.ui.rendering.Rect
import ru.smak.fractal05_405_2026.domain.Complex


class MainViewModel(
    baseNMax: Int = 200,
) : ViewModel() {
    var plane: Plane by mutableStateOf(
        Plane(
            -2.0,
            1.0,
            -1.0,
            1.0
        )
    )

    val currentRenderConfig: RenderConfig
        get() = RenderConfig(nMax = currentNMax)

    private val iterationsCalculator = DynamicIterationsCalculator(
        baseNMax = baseNMax,
        maxNMax = 4000,
        initialXLength = 3.0,
        initialYLength = 2.0,
    )

    var isDynamicIterationsEnabled by mutableStateOf(true)
        private set

    val currentNMax: Int
        get() = if (isDynamicIterationsEnabled) {
            iterationsCalculator.calculate(plane)
        } else {
            iterationsCalculator.baseNMax
        }

    var showSelection by mutableStateOf(false)

    var selectionRect by mutableStateOf(Rect())

    private var panLastPoint: Offset? = null

    fun startPan(point: Offset) {
        panLastPoint = point
    }

    fun endPan() {
        panLastPoint = null
    }

    fun pan(point: Offset) {
        val last = panLastPoint ?: return
        val dxScr = point.x - last.x
        val dyScr = point.y - last.y
        panLastPoint = point

        // тянем изображение вправо (dxScr > 0) -> окно уезжает влево по x
        val dxCrt = -(dxScr / plane.xDen)
        val dyCrt =  (dyScr / plane.yDen)

        plane = plane.copy(
            xMin = plane.xMin + dxCrt,
            xMax = plane.xMax + dxCrt,
            yMin = plane.yMin + dyCrt,
            yMax = plane.yMax + dyCrt,
        )
    }

    fun setDynamicIterations(enabled: Boolean) {
        isDynamicIterationsEnabled = enabled
    }

    fun toggleDynamicIterations() {
        isDynamicIterationsEnabled = !isDynamicIterationsEnabled
    }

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

    var juliaPoint: Complex? by mutableStateOf(null)
        private set

    fun openJulia(point: Offset) {
        val x = Converter.xScrToCrt(point.x, plane)
        val y = Converter.yScrToCrt(point.y, plane)
        juliaPoint = Complex(x, y)
    }

    fun closeJulia() {
        juliaPoint = null
    }
}