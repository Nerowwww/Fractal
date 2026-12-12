package ru.smak.fractal05_405_2026.ui.rendering

import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.model.RenderConfig

interface FractalPainter {
    fun paint(plane: Plane)
    fun paint(plane: Plane, config : RenderConfig) = paint(plane)
}