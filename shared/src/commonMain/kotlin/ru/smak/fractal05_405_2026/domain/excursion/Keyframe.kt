package ru.smak.fractal05_405_2026.domain.excursion

import ru.smak.fractal05_405_2026.domain.plane.ViewRect

data class Keyframe(
    val timeMs: Long, // Момент времени от начала видео
    val view: ViewRect // Что видно в этот момент
)