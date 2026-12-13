package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.domain.plane.Converter
import ru.smak.fractal05_405_2026.domain.math.DynamicIterationsCalculator
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.math.FractalType
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.model.RenderConfig
import ru.smak.fractal05_405_2026.ui.rendering.Rect
import ru.smak.fractal05_405_2026.domain.math.Complex

class MainViewModel(
    baseNMax: Int = 200,
) : ViewModel() {
    private var basePlane: Plane = Plane(
        -2.0,
        1.0,
        -1.0,
        1.0)
    private val undoHistory = mutableListOf<Plane>()
    private var actionStartPlane: Plane? = null

    var canUndo by mutableStateOf(false)
        private set

    var plane: Plane by mutableStateOf(basePlane.copy())

    val currentRenderConfig: RenderConfig
        get() = RenderConfig(currentNMax, rSquared, currentFormulaType, currentColorType)


    var rSquared by mutableStateOf(4.0)
        private set

    // Сохраняем точное число итераций из файла до следующего перемещения/приближения.
    private var restoredNMax by mutableStateOf<Int?>(null)
    var showExcursionWindow by mutableStateOf(false)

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

    fun toggleDynamicIterations() {
        isDynamicIterationsEnabled = !isDynamicIterationsEnabled
    }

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

    private fun updatePlane() {
        plane = basePlane.recomputePlane(plane.width, plane.height)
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
        if (dxScr != 0f || dyScr != 0f) restoredNMax = null
        val dxCrt = -(dxScr / plane.xDen)
        val dyCrt =  (dyScr / plane.yDen)

        basePlane = basePlane.copy(
            xMin = basePlane.xMin + dxCrt,
            xMax = basePlane.xMax + dxCrt,
            yMin = basePlane.yMin + dyCrt,
            yMax = basePlane.yMax + dyCrt,
        )
        updatePlane()
    }

    fun setDynamicIterations(enabled: Boolean) {
        restoredNMax = null
        isDynamicIterationsEnabled = enabled
    }

    fun openFractalAnimation() {
        // TODO: открыть окно экскурсии по фракталу
        showExcursionWindow = true
    }

    fun closeFractalAnimation() {
        showExcursionWindow = false
    }



    fun onCanvasSizeChange(size: IntSize) {
        if (size.width <= 0 || size.height <= 0) return
        plane = plane.copy(width = size.width, height = size.height)
        updatePlane()
    }

    fun addSelectionPoint(point: Offset) {
        selectionRect = selectionRect.addPoint(point)
    }

    fun startSelection(point: Offset) {
        beginUserAction()
        selectionRect = selectionRect.clear().addPoint(point)
    }

    fun finishSelection(releasePoint: Offset? = null) {
        val rect = selectionRect
        selectionRect = selectionRect.clear()

        val size = rect.size
        val isClick = !rect.isDefined ||
                (size != null && size.width < CLICK_DRAG_THRESHOLD_PX && size.height < CLICK_DRAG_THRESHOLD_PX)

        if (isClick) {
            finishUserAction()
            if (releasePoint != null) openJulia(releasePoint)
            return
        }

        restoredNMax = null
        val xMin = Converter.xScrToCrt(rect.topLeft!!.x, plane)
        val yMax = Converter.yScrToCrt(rect.topLeft!!.y, plane)
        val xMax = Converter.xScrToCrt(rect.bottomRight!!.x, plane)
        val yMin = Converter.yScrToCrt(rect.bottomRight!!.y, plane)
        if (xMin != xMax && yMin != yMax) {
            basePlane = basePlane.copy(
                xMin = xMin,
                xMax = xMax,
                yMin = yMin,
                yMax = yMax,
            )
            updatePlane()
        }
        finishUserAction()
    }

    fun clearSelection() {
        if (selectionRect.isDefined) {
            beginUserAction()
            val xMin = Converter.xScrToCrt(selectionRect.topLeft!!.x, plane)
            val yMax = Converter.yScrToCrt(selectionRect.topLeft!!.y, plane)
            val xMax = Converter.xScrToCrt(selectionRect.bottomRight!!.x, plane)
            val yMin = Converter.yScrToCrt(selectionRect.bottomRight!!.y, plane)

            basePlane = basePlane.copy(
                xMin = xMin,
                xMax = xMax,
                yMin = yMin,
                yMax = yMax)
            updatePlane()
//            if (xMin != xMax && yMin != yMax) {
//                plane = plane.copy(xMin, xMax, yMin, yMax)
//            }

        }

        selectionRect = selectionRect.clear()
        finishUserAction()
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

    private companion object {
        const val MAX_UNDO_STEPS = 100
        const val CLICK_DRAG_THRESHOLD_PX = 5f
    }
}
