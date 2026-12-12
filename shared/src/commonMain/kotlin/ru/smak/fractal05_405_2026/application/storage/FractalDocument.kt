package ru.smak.fractal05_405_2026.application.storage

import ru.smak.fractal05_405_2026.domain.model.RenderConfig
import ru.smak.fractal05_405_2026.domain.plane.Plane

data class FractalDocument(
    val plane: Plane,
    val config: RenderConfig,
    val baseNMax: Int = config.nMax,
    val dynamicIterations: Boolean = false,
)