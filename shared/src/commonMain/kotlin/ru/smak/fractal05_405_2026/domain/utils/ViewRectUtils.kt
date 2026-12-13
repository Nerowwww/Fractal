package ru.smak.fractal05_405_2026.domain.utils

import ru.smak.fractal05_405_2026.domain.model.ViewRect
import kotlin.math.exp
import kotlin.math.ln

object ViewRectUtils{
    fun interpolate(
        a: ViewRect,
        b: ViewRect,
        t: Double
    ): ViewRect {
        val p = t.coerceIn(0.0 , 1.0)

        fun lerp(x: Double, y: Double): Double {
            return x + (y-x)*p
        }
        val aw = a.xMax - a.xMin
        val ah = a.yMax - a.yMin

        val bw = b.xMax - b.xMin
        val bh = b.yMax - b.yMin

        // Интерполяция масштаба через логарифм
        val width = exp(lerp(ln(aw), ln(bw)))
        val height = exp(lerp(ln(ah), ln(bh)))

        // Интерполяция центра области
        val cx = lerp(
            (a.xMin + a.xMax) / 2,
            (b.xMin + b.xMax) / 2
        )

        val cy = lerp(
            (a.yMin + a.yMax) / 2,
            (b.yMin + b.yMax) / 2
        )

        return ViewRect(
            cx - width / 2,
            cx + width / 2,
            cy - height / 2,
            cy + height / 2
        )
    }
}