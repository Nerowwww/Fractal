package ru.smak.fractal05_405_2026.application

import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.domain.RenderConfig

data class FractalDocument(
    val plane: Plane,
    val config: RenderConfig,
    val baseNMax: Int = config.nMax,
    val dynamicIterations: Boolean = false,
)