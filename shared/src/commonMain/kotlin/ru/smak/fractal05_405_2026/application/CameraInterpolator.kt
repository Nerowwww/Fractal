package ru.smak.fractal05_405_2026.application

import ru.smak.fractal05_405_2026.domain.ViewRect
import ru.smak.fractal05_405_2026.domain.animation.Easing

interface CameraInterpolator {
    fun interpolate(
        start: ViewRect,
        end: ViewRect,
        progress: Double, // От 0.0 до 1.0
        easing: Easing
    ): ViewRect
}