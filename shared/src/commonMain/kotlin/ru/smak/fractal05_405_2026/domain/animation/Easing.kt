package ru.smak.fractal05_405_2026.domain.animation

fun interface Easing {
    fun transform(progress: Double): Double
}