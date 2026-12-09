package ru.smak.fractal05_405_2026.application

import ru.smak.fractal05_405_2026.domain.Keyframe
import ru.smak.fractal05_405_2026.domain.animation.Easing

data class ExcursionSettings(
    val keyframes: List<Keyframe>, // Отсортированы по времени!
    val durationMs: Long,          // Общая длительность видео
    val fps: Int,                  // Кадров в секунду
    val width: Int,                // Ширина видео
    val height: Int,               // Высота видео
    val easing: Easing             // Функция плавности
)