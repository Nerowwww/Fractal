package ru.smak.fractal05_405_2026.application.excursion

import ru.smak.fractal05_405_2026.domain.excursion.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.excursion.SmoothStepEasing
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.roundToLong

/**
 * Расчёт положения камеры для каждого кадра анимации.
 */
class ExcursionTimeline(
    settings: ExcursionSettings,
    private val interpolator: CameraInterpolator =
        SmoothCameraInterpolator()
) {

    // Список ключевых кадров
    private val keys = settings.keyframes.toList()

    // Функция плавности движения
    private val easing = settings.easing

    // Размеры видео
    private val width = settings.width
    private val height = settings.height

    // Время каждого ключевого кадра
    private val times = LongArray(keys.size) {
        keys[it].timeMs
    }

    // Номера ключевых кадров в видео
    private val frameNumbers = LongArray(keys.size)

    // Общее количество кадров
    val frameCount: Int

    init {

        // Проверка параметров анимации
        require(settings.durationMs > 0 && settings.fps > 0) {
            "Длительность и FPS должны быть положительными"
        }

        require(width > 0 && height > 0) {
            "Размеры видео должны быть положительными"
        }

        require(keys.isNotEmpty()) {
            "Добавьте хотя бы один ключевой кадр"
        }

        // Проверка ключевых кадров
        for (i in keys.indices) {

            require(times[i] in 0L..settings.durationMs) {
                "Ключевой кадр выходит за пределы видео"
            }

            require(i == 0 || times[i] > times[i - 1]) {
                "Время ключевых кадров должно строго возрастать"
            }

            require(keys[i].view.isValid()) {
                "Некорректная область ключевого кадра №${i + 1}"
            }
        }

        // Перевод времени в номер кадра
        fun frameNumber(ms: Long): Long {
            return (ms * settings.fps.toDouble() / 1000.0)
                .roundToLong()
        }

        // Расчёт общего количества кадров
        val count = frameNumber(settings.durationMs)
            .coerceAtLeast(1L)

        require(count <= Int.MAX_VALUE) {
            "Слишком много кадров"
        }

        require(count >= keys.size) {
            "Необходимо увеличить длительность видео или FPS"
        }

        frameCount = count.toInt()

        // Определение номера каждого ключевого кадра
        for (i in keys.indices) {

            val first = if (i == 0) {
                0L
            } else {
                frameNumbers[i - 1] + 1
            }

            val last = count - (keys.size - i)

            frameNumbers[i] = frameNumber(times[i])
                .coerceIn(first, last)
        }
    }

    /**
     * Получение положения камеры
     * по времени в миллисекундах.
     */
    fun viewAtTime(timeMs: Long): ViewRect {
        return sample(timeMs, times)
    }

    /**
     * Получение положения камеры
     * по номеру кадра.
     */
    fun viewAtFrame(index: Int): ViewRect {

        require(index in 0 until frameCount) {
            "Индекс кадра за пределами видео"
        }

        return sample(index.toLong(), frameNumbers)
    }

    /**
     * Получение готовой плоскости для отрисовки.
     * Сохраняет пропорции изображения.
     */
    fun planeAtFrame(index: Int): Plane {
        return viewAtFrame(index)
            .toPlane(width, height)
            .recomputePlane(width, height)
    }

    /**
     * Поиск соседних ключевых кадров
     * и вычисление промежуточного положения камеры.
     */
    private fun sample(
        position: Long,
        positions: LongArray
    ): ViewRect {

        // Бинарный поиск ключевого кадра
        val result = positions.binarySearch(position)

        // Если попали точно в ключевой кадр
        if (result >= 0) {
            return keys[result].view
        }

        // Индекс следующего ключевого кадра
        val right = -result - 1

        // До первого ключевого кадра
        if (right == 0) {
            return keys.first().view
        }

        // После последнего ключевого кадра
        if (right == keys.size) {
            return keys.last().view
        }

        // Индекс предыдущего ключевого кадра
        val left = right - 1

        // Определяем долю пройденного пути
        val progress =
            (position - positions[left]).toDouble() /
                    (positions[right] - positions[left])

        // Выбор функции плавности с учётом соседних кадров
        val curve = if (easing === SmoothStepEasing) {
            SmoothStepEasing.forSegment(
                speed(left - 1, positions),
                speed(left, positions),
                speed(right, positions)
            )
        } else {
            easing
        }

        // Вычисляем промежуточные координаты и масштаб
        return interpolator.interpolate(
            keys[left].view,
            keys[right].view,
            progress,
            curve
        )
    }

    // Расчёт скорости движения камеры
    private fun speed(i: Int, positions: LongArray): Double {

        if (i !in 0 until keys.lastIndex) return 0.0

        val a = keys[i].view
        val b = keys[i + 1].view

        fun axis(
            from: Double,
            to: Double,
            shift: Double
        ): Double {

            // Изменение масштаба
            val zoom = ln(to) - ln(from)

            // Логарифмическое среднее размеров области
            val span = if (zoom == 0.0) {
                from
            } else {
                (to - from) / zoom
            }

            return hypot(shift / span, zoom)
        }

        val x = axis(
            a.spanX,
            b.spanX,
            b.centerX - a.centerX
        )

        val y = axis(
            a.spanY,
            b.spanY,
            b.centerY - a.centerY
        )

        return hypot(x, y) / (positions[i + 1] - positions[i])
    }
}