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
import ru.smak.fractal05_405_2026.domain.FractalType
import ru.smak.fractal05_405_2026.domain.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.RenderConfig
import ru.smak.fractal05_405_2026.ui.rendering.Rect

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
        get() = RenderConfig(currentNMax, rSquared, currentFormulaType, currentColorType)

    var currentFormulaType by mutableStateOf(FractalType.SQUARE)
    var currentColorType by mutableStateOf(ColorSchemeType.ORIGINAL)
    var rSquared by mutableStateOf(4.0)
        private set

    // Сохраняем точное число итераций из файла до следующего перемещения/приближения.
    private var restoredNMax by mutableStateOf<Int?>(null)
    val baseNMax: Int get() = iterationsCalculator.baseNMax

    fun restoreFractal(savedPlane: Plane, config: RenderConfig, baseNMax: Int, dynamicIterations: Boolean) {
        iterationsCalculator = createIterationsCalculator(baseNMax)
        plane = savedPlane.copy(width = plane.width, height = plane.height)
        rSquared = config.rSquared
        currentFormulaType = config.fractalType
        currentColorType = config.colorScheme
        isDynamicIterationsEnabled = dynamicIterations
        restoredNMax = config.nMax
        showSelection = false
        selectionRect = Rect()
        endPan()
    }

    private fun createIterationsCalculator(baseNMax: Int) = DynamicIterationsCalculator(
        baseNMax = baseNMax,
        maxNMax = maxOf(4000, baseNMax),
        initialXLength = 3.0,
        initialYLength = 2.0,
    )

    private var iterationsCalculator by mutableStateOf(createIterationsCalculator(baseNMax))

    var isDynamicIterationsEnabled by mutableStateOf(true)
        private set

    val currentNMax: Int
        get() = restoredNMax ?: if (isDynamicIterationsEnabled) {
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
        if (dxScr != 0f || dyScr != 0f) restoredNMax = null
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
        restoredNMax = null
        isDynamicIterationsEnabled = enabled
    }

    fun toggleDynamicIterations() {
        setDynamicIterations(!isDynamicIterationsEnabled)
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
            restoredNMax = null
            val xMin = Converter.xScrToCrt(selectionRect.topLeft!!.x, plane)
            val yMax = Converter.yScrToCrt(selectionRect.topLeft!!.y, plane)
            val xMax = Converter.xScrToCrt(selectionRect.bottomRight!!.x, plane)
            val yMin = Converter.yScrToCrt(selectionRect.bottomRight!!.y, plane)

            plane = plane.copy(xMin, xMax, yMin, yMax)

        }

        selectionRect = selectionRect.clear()
    }
}