package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.math.DynamicIterationsCalculator
import ru.smak.fractal05_405_2026.domain.math.FractalType
import ru.smak.fractal05_405_2026.domain.model.RenderConfig
import ru.smak.fractal05_405_2026.domain.plane.Converter
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.ui.rendering.Rect

abstract class FractalViewModel(
    initialPlane: Plane,
    baseNMax: Int = 200,
    initialConfig: RenderConfig = RenderConfig(nMax = baseNMax),
    initialDynamicIterations: Boolean = true,
) : ViewModel() {
    private val initialXLength: Double = initialPlane.xMax - initialPlane.xMin
    private val initialYLength: Double = initialPlane.yMax - initialPlane.yMin

    private var basePlane: Plane = initialPlane.copy()
    private val undoHistory = mutableListOf<Plane>()
    private var actionStartPlane: Plane? = null
    private var panLastPoint: Offset? = null
    private var restoredNMax by mutableStateOf<Int?>(null)
    private var iterationsCalculator by mutableStateOf(createIterationsCalculator(baseNMax))

    var canUndo by mutableStateOf(false)
        private set

    var plane: Plane by mutableStateOf(basePlane.copy())
        private set

    var showSelection by mutableStateOf(false)

    var selectionRect by mutableStateOf(Rect())
        private set

    var rSquared by mutableStateOf(initialConfig.rSquared)
        protected set

    var isDynamicIterationsEnabled by mutableStateOf(initialDynamicIterations)
        protected set

    protected var formulaType by mutableStateOf(initialConfig.fractalType)
    protected var colorType by mutableStateOf(initialConfig.colorScheme)

    val baseNMax: Int
        get() = iterationsCalculator.baseNMax

    val currentNMax: Int
        get() = restoredNMax ?: if (isDynamicIterationsEnabled) {
            iterationsCalculator.calculate(plane)
        } else {
            iterationsCalculator.baseNMax
        }

    val currentRenderConfig: RenderConfig
        get() = RenderConfig(currentNMax, rSquared, formulaType, colorType)

    fun onCanvasSizeChange(size: IntSize) {
        if (size.width <= 0 || size.height <= 0) return
        plane = plane.copy(width = size.width, height = size.height)
        updatePlane()
    }

    fun startPan(point: Offset) {
        beginUserAction()
        panLastPoint = point
    }

    fun pan(point: Offset) {
        val last = panLastPoint ?: return
        val dxScr = point.x - last.x
        val dyScr = point.y - last.y
        panLastPoint = point

        if (dxScr == 0f && dyScr == 0f) return
        if (plane.width <= 0 || plane.height <= 0) return

        restoredNMax = null
        val dxCrt = -(dxScr / plane.xDen)
        val dyCrt = dyScr / plane.yDen

        basePlane = basePlane.copy(
            xMin = basePlane.xMin + dxCrt,
            xMax = basePlane.xMax + dxCrt,
            yMin = basePlane.yMin + dyCrt,
            yMax = basePlane.yMax + dyCrt,
        )
        updatePlane()
    }

    fun endPan() {
        val wasPanning = panLastPoint != null
        panLastPoint = null
        if (wasPanning) finishUserAction()
    }

    fun startSelection(point: Offset) {
        beginUserAction()
        selectionRect = selectionRect.clear().addPoint(point)
    }

    fun addSelectionPoint(point: Offset) {
        selectionRect = selectionRect.addPoint(point)
    }

    fun finishSelection(releasePoint: Offset? = null) {
        val rect = selectionRect
        selectionRect = selectionRect.clear()

        val size = rect.size
        val isClick = !rect.isDefined ||
                (size != null && size.width < CLICK_DRAG_THRESHOLD_PX && size.height < CLICK_DRAG_THRESHOLD_PX)

        if (isClick) {
            finishUserAction()
            if (releasePoint != null) {
                onPointClick(releasePoint)
            }
            return
        }

        if (plane.width > 0 && plane.height > 0) {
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
        }
        finishUserAction()
    }

    fun clearSelection() {
        if (selectionRect.isDefined && plane.width > 0 && plane.height > 0) {
            beginUserAction()
            val xMin = Converter.xScrToCrt(selectionRect.topLeft!!.x, plane)
            val yMax = Converter.yScrToCrt(selectionRect.topLeft!!.y, plane)
            val xMax = Converter.xScrToCrt(selectionRect.bottomRight!!.x, plane)
            val yMin = Converter.yScrToCrt(selectionRect.bottomRight!!.y, plane)
            if (xMin != xMax && yMin != yMax) {
                basePlane = basePlane.copy(
                    xMin = xMin,
                    xMax = xMax,
                    yMin = yMin,
                    yMax = yMax,
                )
                updatePlane()
            }
        }
        selectionRect = selectionRect.clear()
        finishUserAction()
    }

    fun undo() {
        if (actionStartPlane != null) return
        val previous = undoHistory.removeLastOrNull() ?: return
        restoredNMax = null
        basePlane = previous.copy()
        updatePlane()
        canUndo = undoHistory.isNotEmpty()
    }

    protected open fun onPointClick(point: Offset) {}

    protected fun applyDynamicIterations(enabled: Boolean) {
        restoredNMax = null
        isDynamicIterationsEnabled = enabled
    }

    protected fun applyRenderSettings(
        formulaType: FractalType,
        colorType: ColorSchemeType,
        rSquared: Double,
        baseNMax: Int,
        dynamicIterations: Boolean,
    ) {
        this.formulaType = formulaType
        this.colorType = colorType
        this.rSquared = rSquared
        if (iterationsCalculator.baseNMax != baseNMax) {
            iterationsCalculator = createIterationsCalculator(baseNMax)
        }
        if (isDynamicIterationsEnabled != dynamicIterations) {
            applyDynamicIterations(dynamicIterations)
        }
    }

    protected fun applyRestoredFractal(
        savedPlane: Plane,
        config: RenderConfig,
        baseNMax: Int,
        dynamicIterations: Boolean,
    ) {
        iterationsCalculator = createIterationsCalculator(baseNMax)
        basePlane = savedPlane.copy()
        plane = savedPlane.copy(width = plane.width, height = plane.height)
        rSquared = config.rSquared
        formulaType = config.fractalType
        colorType = config.colorScheme
        isDynamicIterationsEnabled = dynamicIterations
        restoredNMax = config.nMax
        showSelection = false
        selectionRect = Rect()
        endPan()
    }

    private fun createIterationsCalculator(baseNMax: Int) = DynamicIterationsCalculator(
        baseNMax = baseNMax,
        maxNMax = maxOf(4000, baseNMax),
        initialXLength = initialXLength,
        initialYLength = initialYLength,
    )

    private fun updatePlane() {
        plane = basePlane.recomputePlane(plane.width, plane.height)
    }

    private fun beginUserAction() {
        if (actionStartPlane == null) actionStartPlane = basePlane.copy()
    }

    private fun finishUserAction() {
        val before = actionStartPlane ?: return
        actionStartPlane = null
        if (before.xMin == basePlane.xMin && before.xMax == basePlane.xMax &&
            before.yMin == basePlane.yMin && before.yMax == basePlane.yMax
        ) return

        if (undoHistory.size == MAX_UNDO_STEPS) undoHistory.removeAt(0)
        undoHistory.add(before)
        canUndo = true
    }

    private companion object {
        const val MAX_UNDO_STEPS = 100
        const val CLICK_DRAG_THRESHOLD_PX = 5f
    }
}