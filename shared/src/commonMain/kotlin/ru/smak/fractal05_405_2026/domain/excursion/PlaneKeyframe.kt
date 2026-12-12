package ru.smak.fractal05_405_2026.domain.excursion

import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.plane.ViewRect

/**
 * Создание ключевого кадра из текущей области фрактала.
 * timeMs — время кадра в миллисекундах.
 */
fun Plane.toKeyframe(timeMs: Long): Keyframe {
    val view = ViewRect(
        xMin = xMin,
        xMax = xMax,
        yMin = yMin,
        yMax = yMax
    )

    return Keyframe(timeMs, view)
}