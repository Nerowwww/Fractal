package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.math.Complex
import ru.smak.fractal05_405_2026.domain.math.FractalType
import ru.smak.fractal05_405_2026.domain.model.RenderConfig
import ru.smak.fractal05_405_2026.domain.plane.Plane

class JuliaViewModel(
    val c: Complex,
    baseNMax: Int = 200,
    initialConfig: RenderConfig = RenderConfig(nMax = baseNMax),
    dynamicIterations: Boolean = true,
) : FractalViewModel(
    initialPlane = Plane(-1.0, 2.0, -1.0, 1.0),
    baseNMax = baseNMax,
    initialConfig = initialConfig,
    initialDynamicIterations = dynamicIterations,
) {

    fun syncFromMain(
        formulaType: FractalType,
        colorType: ColorSchemeType,
        rSquared: Double,
        baseNMax: Int,
        dynamicIterations: Boolean,
    ) {
        applyRenderSettings(
            formulaType = formulaType,
            colorType = colorType,
            rSquared = rSquared,
            baseNMax = baseNMax,
            dynamicIterations = dynamicIterations,
        )
    }

}
