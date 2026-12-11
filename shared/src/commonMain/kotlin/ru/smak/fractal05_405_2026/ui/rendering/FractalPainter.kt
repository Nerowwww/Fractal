package ru.smak.fractal05_405_2026.ui.rendering

import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.domain.RenderConfig

interface FractalPainter {
    fun paint(plane: Plane)
    fun paint(plane: Plane, config : RenderConfig) = paint(plane)
}