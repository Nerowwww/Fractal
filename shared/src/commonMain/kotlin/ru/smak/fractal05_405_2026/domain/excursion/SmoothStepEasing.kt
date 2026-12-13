package ru.smak.fractal05_405_2026.domain.excursion

/**
 * Плавный старт и финиш одиночного перехода.
 */
object SmoothStepEasing : Easing {

    override fun ease(t: Double): Double {
        val u = t.coerceIn(0.0, 1.0)
        return u * u * (3.0 - 2.0 * u)
    }

    // Скорости предыдущего, текущего и следующего отрезков
    fun forSegment(
        previous: Double,
        current: Double,
        next: Double
    ): Easing {

        if (current == 0.0 ||
            (previous == 0.0 && next == 0.0)
        ) return this

        // Согласование скоростей на границах отрезков
        val start = (previous - current) / (previous + current)
        val end = (next - current) / (next + current)

        return object : Easing {

            override fun ease(t: Double): Double {
                val u = t.coerceIn(0.0, 1.0)

                val correction = if (u < 0.5) start else end

                val d = 1.0 - 2.0 * u

                // Корректировка скорости движения камеры
                return u + correction * minOf(u, 1.0 - u) * d * d * d
            }
        }
    }
}