package ru.smak.fractal05_405_2026.application.excursion

import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import ru.smak.fractal05_405_2026.domain.excursion.Easing

interface CameraInterpolator {
    fun interpolate(
        start: ViewRect,
        end: ViewRect,
        progress: Double, // От 0.0 до 1.0
        easing: Easing
    ): ViewRect
}