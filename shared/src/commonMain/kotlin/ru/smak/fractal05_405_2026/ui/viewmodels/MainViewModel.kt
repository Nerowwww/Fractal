package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
) : FractalViewModel(
    initialPlane = Plane(-2.0, 1.0, -1.0, 1.0),
    baseNMax = baseNMax,
){

    var currentFormulaType : FractalType
        get() = formulaType
        set(value) { formulaType = value }
    var currentColorType : ColorSchemeType
        get() = colorType
        set(value) { colorType = value }

    var juliaPoint: Complex? by mutableStateOf(null)
        private set

    fun setDynamicIterations(enabled: Boolean) = applyDynamicIterations(enabled)
    fun toggleDynamicIterations() = applyDynamicIterations(!isDynamicIterationsEnabled)
    // Сохраняем точное число итераций из файла до следующего перемещения/приближения.
    var showExcursionWindow by mutableStateOf(false)



    fun restoreFractal(savedPlane: Plane, config: RenderConfig, baseNMax: Int, dynamicIterations: Boolean) {
        applyRestoredFractal(savedPlane, config, baseNMax, dynamicIterations)
    }
    fun openFractalAnimation() {
        // TODO: открыть окно экскурсии по фракталу
        showExcursionWindow = true
    }

    fun closeFractalAnimation() {
        showExcursionWindow = false
    }



    fun openJulia(point: Offset) {
        val x = Converter.xScrToCrt(point.x, plane)
        val y = Converter.yScrToCrt(point.y, plane)
        juliaPoint = Complex(x, y)
    }

    fun closeJulia() {
        juliaPoint = null
    }

    override fun onPointClick(point: Offset) {
        openJulia(point)
    }
}
