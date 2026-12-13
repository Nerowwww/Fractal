package ru.smak.fractal05_405_2026.domain.animation

import kotlin.math.pow

object EaseInOutCubic : Easing {

    override fun transform(progress: Double): Double {

        val t = progress.coerceIn(0.0, 1.0)

        return if (t < 0.5) {
            4.0 * t.pow(3)
        } else {
            1.0 - (-2.0 * t + 2.0).pow(3) / 2.0
        }
    }
}