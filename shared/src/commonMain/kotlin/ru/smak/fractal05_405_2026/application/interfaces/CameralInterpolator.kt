package ru.smak.fractal05_405_2026.application.interfaces

import ru.smak.fractal05_405_2026.domain.model.KeyFrame
import ru.smak.fractal05_405_2026.domain.model.ViewRect

interface CameralInterpolator {
    fun at(
        keyframe: List<KeyFrame>,
        progress: Double
    ): ViewRect
}
