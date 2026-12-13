package ru.smak.fractal05_405_2026.application.interfaces

import ru.smak.fractal05_405_2026.application.model.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.model.ViewRect


interface FrameGenerator {
    fun generate(
        view: ViewRect,
        settings: ExcursionSettings,
    ): IntArray
}