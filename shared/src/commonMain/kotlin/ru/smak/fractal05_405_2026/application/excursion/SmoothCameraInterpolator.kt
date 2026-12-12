package ru.smak.fractal05_405_2026.application.excursion

import ru.smak.fractal05_405_2026.domain.excursion.Easing
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import kotlin.math.exp
import kotlin.math.expm1
import kotlin.math.ln

/**
 * Расчёт промежуточного положения камеры
 * между двумя ключевыми кадрами.
 */
class SmoothCameraInterpolator : CameraInterpolator {

    override fun interpolate(
        start: ViewRect,
        end: ViewRect,
        progress: Double,
        easing: Easing
    ): ViewRect {

        // Проверка входных данных
        require(start.isValid() && end.isValid()) {
            "Проверьте границы области фрактала"
        }

        require(progress.isFinite()) {
            "Доля перехода должна быть конечным числом"
        }

        // Начальный и конечный кадры
        if (progress <= 0.0 || start == end) return start
        if (progress >= 1.0) return end

        // Применяем функцию нелинейного движения
        val t = easing.ease(progress)

        require(t in 0.0..1.0) {
            "Функция плавности должна возвращать значение от 0 до 1"
        }

        // Вычисляем новые границы по оси X
        val (xMin, xMax) = axis(
            start.xMin,
            start.xMax,
            end.xMin,
            end.xMax,
            t
        )

        // Вычисляем новые границы по оси Y
        val (yMin, yMax) = axis(
            start.yMin,
            start.yMax,
            end.yMin,
            end.yMax,
            t
        )

        return ViewRect(xMin, xMax, yMin, yMax)
    }

    /**
     * Плавное перемещение и масштабирование
     * вдоль одной координатной оси.
     */
    private fun axis(
        startMin: Double,
        startMax: Double,
        endMin: Double,
        endMax: Double,
        t: Double
    ): Pair<Double, Double> {

        val from = startMax - startMin
        val to = endMax - endMin

        // Считаем от меньшего интервала
        // для сохранения точности при сильном приближении
        if (from > to) {
            return axis(
                endMin,
                endMax,
                startMin,
                startMax,
                1.0 - t
            )
        }

        // Отношение размеров областей
        val ratio = to / from

        // Расчёт доли перемещения
        val fraction = when {
            // Масштаб не меняется
            ratio == 1.0 -> t

            // Защита от переполнения
            !ratio.isFinite() -> {
                (exp((1 - t) * ln(from) + t * ln(to)) - from) /
                        (to - from)
            }

            // Геометрическое изменение масштаба
            else -> expm1(ln(ratio) * t) / (ratio - 1.0)

        }.coerceIn(0.0, 1.0)

        // Вычисление промежуточной координаты
        fun move(a: Double, b: Double): Double {
            return a * (1.0 - fraction) + b * fraction
        }

        return move(startMin, endMin) to move(startMax, endMax)
    }
}

// Проверка корректности границ области
internal fun ViewRect.isValid(): Boolean =
    spanX.isFinite() &&
            spanY.isFinite() &&
            spanX > 0.0 &&
            spanY > 0.0