package ru.smak.fractal05_405_2026.domain.excursion

/**
 * Функция плавного движения камеры.
 * В начале и конце перехода скорость равна нулю.
 */
object SmoothStepEasing : Easing {

    override fun ease(t: Double): Double {
        val u = t.coerceIn(0.0, 1.0)

        return u * u * (3.0 - 2.0 * u)
    }
}