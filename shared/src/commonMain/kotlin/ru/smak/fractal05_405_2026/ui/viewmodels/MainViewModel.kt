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
import kotlin.collections.copy
import ru.smak.fractal05_405_2026.domain.FractalType
import ru.smak.fractal05_405_2026.domain.ColorSchemeType

class MainViewModel(
    baseNMax: Int = 200,
) : ViewModel() {
    private val undoHistory = mutableListOf<Plane>()
    private var actionStartPlane: Plane? = null

    var canUndo by mutableStateOf(false)
        private set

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

    var currentFormulaType by mutableStateOf(FractalType.SQUARE)
    var currentColorType by mutableStateOf(ColorSchemeType.ORIGINAL)

    private var panLastPoint: Offset? = null

    private fun beginUserAction() {
        if (actionStartPlane == null) actionStartPlane = plane.copy()
    }

    private fun finishUserAction() {
        val before = actionStartPlane ?: return
        actionStartPlane = null
        if (before.xMin == plane.xMin && before.xMax == plane.xMax &&
            before.yMin == plane.yMin && before.yMax == plane.yMax
        ) return

        if (undoHistory.size == MAX_UNDO_STEPS) undoHistory.removeAt(0)
        undoHistory.add(before)
        canUndo = true
    }

    fun undo() {
        if (actionStartPlane != null) return
        val previous = undoHistory.removeLastOrNull() ?: return
        plane = previous.copy(width = plane.width, height = plane.height)
        canUndo = undoHistory.isNotEmpty()
    }

    fun startPan(point: Offset) {
        beginUserAction()
        panLastPoint = point
    }

    fun endPan() {
        val wasPanning = panLastPoint != null
        panLastPoint = null
        if (wasPanning) finishUserAction()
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

    fun startSelection(point: Offset) {
        beginUserAction()
        selectionRect = selectionRect.clear().addPoint(point)
    }

    fun finishSelection() {
        if (selectionRect.isDefined) {
            val xMin = Converter.xScrToCrt(selectionRect.topLeft!!.x, plane)
            val yMax = Converter.yScrToCrt(selectionRect.topLeft!!.y, plane)
            val xMax = Converter.xScrToCrt(selectionRect.bottomRight!!.x, plane)
            val yMin = Converter.yScrToCrt(selectionRect.bottomRight!!.y, plane)
            if (xMin != xMax && yMin != yMax) {
                plane = plane.copy(xMin, xMax, yMin, yMax)
            }
        }
        selectionRect = selectionRect.clear()
        finishUserAction()
    }

    fun clearSelection() {
        if (selectionRect.isDefined) {
            beginUserAction()
            val xMin = Converter.xScrToCrt(selectionRect.topLeft!!.x, plane)
            val yMax = Converter.yScrToCrt(selectionRect.topLeft!!.y, plane)
            val xMax = Converter.xScrToCrt(selectionRect.bottomRight!!.x, plane)
            val yMin = Converter.yScrToCrt(selectionRect.bottomRight!!.y, plane)

            if (xMin != xMax && yMin != yMax) {
                plane = plane.copy(xMin, xMax, yMin, yMax)
            }

        }

        selectionRect = selectionRect.clear()
        finishUserAction()
    }

    private companion object {
        const val MAX_UNDO_STEPS = 100
    }
}
