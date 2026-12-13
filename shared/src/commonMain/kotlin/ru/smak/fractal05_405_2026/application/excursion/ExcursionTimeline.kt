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

        val start = keys[left].view
        val end = keys[right].view

        if (easing !== SmoothStepEasing ||
            interpolator !is SmoothCameraInterpolator ||
            keys.size == 2 || start == end
        ) {
            return interpolator.interpolate(
                start, end, progress, easing
            )
        }

        val prev = motion(left - 1, positions)
        val cur = motion(left, positions)
        val next = motion(right, positions)
        val t = progress

        // Плавный старт и завершение движения
        if ((prev.speed == 0.0 && t <= 0.5) ||
            (next.speed == 0.0 && t >= 0.5)
        ) {
            val curve = SmoothStepEasing.forSegment(
                prev.speed, cur.speed, next.speed
            )

            return interpolator.interpolate(
                start, end, t, curve
            )
        }

        // Базис Эрмита для плавного перехода
        // между соседними участками траектории
        fun weight(u: Double, neighbor: Motion): Double {

            if (neighbor.speed == 0.0) return 0.0

            val v = u * cur.dt / minOf(cur.dt, neighbor.dt)

            if (prev.speed == 0.0 || next.speed == 0.0) {
                val d = (1.0 - 2.0 * v).coerceAtLeast(0.0)

                return u * d * d * d * (1.0 + 4.0 * v)
            }

            val d = (1.0 - v).coerceAtLeast(0.0)

            return u * d * d
        }

        val w0 = weight(t, prev)
        val w1 = -weight(1.0 - t, next)

        // Согласование скорости масштабирования
        fun slope(a: Double, b: Double): Double = when {
            a == 0.0 -> 1.0
            a * b <= 0.0 -> 0.0
            else -> 2.0 * b / (a + b)
        }

        fun view(s0: Double, s1: Double): ViewRect {

            val u = t + (s0 - 1.0) * w0 +
                    (s1 - 1.0) * w1

            return interpolator.interpolate(
                start, end, u, linear
            )
        }

        val x0 = slope(cur.zx, prev.zx)
        val x1 = slope(cur.zx, next.zx)

        val y0 = slope(cur.zy, prev.zy)
        val y1 = slope(cur.zy, next.zy)

        val x = view(x0, x1)

        val y = if (x0 == y0 && x1 == y1) {
            x
        } else {
            view(y0, y1)
        }

        // Общая касательная для движения камеры
        // по обе стороны ключевого кадра
        fun shift(
            a: Double,
            b: Double,
            c: Double,
            s0: Double,
            s1: Double
        ): Double {

            val v0 = (a * cur.speed + b * prev.speed) /
                    (prev.speed + cur.speed)

            val v1 = (b * next.speed + c * cur.speed) /
                    (cur.speed + next.speed)

            return cur.dt * (
                    (v0 - b * s0) * w0 +
                            (v1 - b * s1) * w1
                    )
        }

        // Плавное изменение координат камеры
        val dx = x.spanX * shift(
            prev.x, cur.x, next.x, x0, x1
        )

        val dy = y.spanY * shift(
            prev.y, cur.y, next.y, y0, y1
        )

        return ViewRect(
            x.xMin + dx,
            x.xMax + dx,
            y.yMin + dy,
            y.yMax + dy
        )
    }

    private val linear =
        object : ru.smak.fractal05_405_2026.domain.excursion.Easing {
            override fun ease(t: Double) = t
        }

    // Параметры движения камеры
    private data class Motion(
        val dt: Double,
        val x: Double,
        val y: Double,
        val zx: Double,
        val zy: Double
    ) {
        val speed = hypot(hypot(x, y), hypot(zx, zy))
    }

    // Расчёт скорости перемещения и масштабирования
    private fun motion(
        i: Int,
        positions: LongArray
    ): Motion {

        if (i !in 0 until keys.lastIndex) {
            return Motion(0.0, 0.0, 0.0, 0.0, 0.0)
        }

        val a = keys[i].view
        val b = keys[i + 1].view

        val dt = (positions[i + 1] - positions[i]).toDouble()

        val zx = ln(b.spanX) - ln(a.spanX)
        val zy = ln(b.spanY) - ln(a.spanY)

        fun span(
            from: Double,
            to: Double,
            zoom: Double
        ) = if (zoom == 0.0) {
            from
        } else {
            (to - from) / zoom
        }

        return Motion(
            dt,
            (b.centerX - a.centerX) /
                    span(a.spanX, b.spanX, zx) / dt,

            (b.centerY - a.centerY) /
                    span(a.spanY, b.spanY, zy) / dt,

            zx / dt,
            zy / dt
        )
    }
}