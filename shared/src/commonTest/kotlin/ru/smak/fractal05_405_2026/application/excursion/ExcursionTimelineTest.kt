package ru.smak.fractal05_405_2026.application.excursion

import ru.smak.fractal05_405_2026.domain.excursion.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.excursion.Keyframe
import ru.smak.fractal05_405_2026.domain.excursion.SmoothStepEasing
import ru.smak.fractal05_405_2026.domain.excursion.toKeyframe
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ExcursionTimelineTest {

    // Начальная область фрактала
    private val start = ViewRect(
        -2.0, 1.0, -1.0, 1.0
    )

    // Область после перемещения
    private val shifted = ViewRect(
        -1.0, 2.0, 1.0, 3.0
    )

    // Область после приближения
    private val zoom = ViewRect(
        -0.875, -0.125, -0.25, 0.25
    )

    // Настройки тестовой анимации
    private val settings = ExcursionSettings(
        keyframes = listOf(
            Keyframe(0, start),
            Keyframe(2000, zoom)
        ),
        durationMs = 2000,
        fps = 30,
        width = 1280,
        height = 720,
        easing = SmoothStepEasing
    )

    // 1. Проверка сохранения ключевого кадра
    @Test
    fun snapshotDoesNotChangeWhenUserMovesCamera() {
        val plane = start.toPlane(900, 600)

        val keys = mutableListOf(plane.toKeyframe(0))

        val timeline = ExcursionTimeline(
            settings.copy(keyframes = keys)
        )

        plane.xMin = -3.0
        keys.clear()

        assertEquals(start, timeline.viewAtFrame(20))
    }

    // 2. Проверка плавного перемещения
    @Test
    fun panStartsSlowlyAndKeepsScale() {
        val camera = SmoothCameraInterpolator()

        val view = camera.interpolate(
            start,
            shifted,
            0.25,
            SmoothStepEasing
        )

        assertEquals(start.centerX + 0.15625, view.centerX)
        assertEquals(start.centerY + 0.3125, view.centerY)

        assertEquals(start.spanX, view.spanX)
        assertEquals(start.spanY, view.spanY)
    }

    // 3. Проверка плавного масштабирования
    @Test
    fun midpointHasGeometricScale() {
        val timeline = ExcursionTimeline(settings)

        val view = timeline.viewAtTime(1000)

        assertEquals(1.5, view.spanX, 1e-12)
        assertEquals(1.0, view.spanY, 1e-12)

        assertEquals(start.centerX, view.centerX, 1e-12)
        assertEquals(start.centerY, view.centerY, 1e-12)
    }

    // 4. Проверка точности при сильном приближении
    @Test
    fun zoomNearZeroRetainsSmallDistances() {
        val wide = ViewRect(
            -0.5, 0.5, -0.5, 0.5
        )

        val tiny = ViewRect(
            -5e-41, 5e-41, -5e-41, 5e-41
        )

        val middle = SmoothCameraInterpolator()
            .interpolate(wide, tiny, 0.5, SmoothStepEasing)

        assertEquals(1e-20, middle.spanX, 1e-32)
    }

    // 5. Проверка обратимости масштабирования
    @Test
    fun deepZoomKeepsTheTargetInSightAndIsReversible() {
        val end = ViewRect(
            -0.743644,
            -0.743641,
            0.131825,
            0.131827
        )

        val camera = SmoothCameraInterpolator()

        var previousWidth = start.spanX

        for (i in 1..100) {
            val t = i / 100.0

            val view = camera.interpolate(
                start, end, t, SmoothStepEasing
            )

            val reverse = camera.interpolate(
                end, start, 1 - t, SmoothStepEasing
            )

            assertTrue(
                view.spanX > 0 &&
                        view.spanX < previousWidth
            )

            assertTrue(end.centerX in view.xMin..view.xMax)
            assertTrue(end.centerY in view.yMin..view.yMax)

            assertEquals(view.centerX, reverse.centerX, 1e-12)
            assertEquals(view.spanY, reverse.spanY, 1e-12)

            previousWidth = view.spanX
        }
    }

    // 6. Проверка количества и положения кадров
    @Test
    fun nonUniformKeysUseLocalProgressAndHitExactFrames() {
        val keys = listOf(
            Keyframe(0, start),
            Keyframe(500, shifted),
            Keyframe(2000, zoom)
        )

        val timeline = ExcursionTimeline(
            settings.copy(keyframes = keys)
        )

        assertEquals(60, timeline.frameCount)

        assertEquals(start, timeline.viewAtFrame(0))
        assertEquals(shifted, timeline.viewAtFrame(15))
        assertEquals(zoom, timeline.viewAtFrame(59))

        assertEquals(shifted, timeline.viewAtTime(500))

        assertEquals(
            0.0, timeline.viewAtTime(250).centerX, 1e-12
        )

        assertEquals(
            1.5, timeline.viewAtTime(1250).spanX, 1e-12
        )
    }

    // 7. Проверка близких ключевых кадров
    @Test
    fun adjacentKeysDoNotOverwriteEachOther() {
        val keys = listOf(
            Keyframe(0, start),
            Keyframe(1999, shifted),
            Keyframe(2000, zoom)
        )

        val timeline = ExcursionTimeline(
            settings.copy(keyframes = keys)
        )

        assertEquals(shifted, timeline.viewAtFrame(58))
        assertEquals(zoom, timeline.viewAtFrame(59))
    }

    // 8. Проверка остановки камеры
    @Test
    fun holdsFirstAndLastViewsDuringPauses() {
        val keys = listOf(
            Keyframe(250, start),
            Keyframe(1500, zoom)
        )

        val timeline = ExcursionTimeline(
            settings.copy(keyframes = keys)
        )

        assertEquals(start, timeline.viewAtTime(100))
        assertEquals(zoom, timeline.viewAtTime(1750))

        assertEquals(start, timeline.viewAtFrame(0))
        assertEquals(zoom, timeline.viewAtFrame(59))
    }

    // 9. Проверка сохранения пропорций изображения
    @Test
    fun rendererGetsFreshPlanesWithoutCropping() {
        val timeline = ExcursionTimeline(settings)

        for (i in 0 until timeline.frameCount) {
            val view = timeline.viewAtFrame(i)

            val plane: Plane = timeline.planeAtFrame(i)

            assertEquals(settings.width, plane.width)
            assertEquals(settings.height, plane.height)

            assertEquals(plane.xDen, plane.yDen, 1e-9)

            assertTrue(
                plane.xMin <= view.xMin &&
                        plane.xMax >= view.xMax
            )

            assertTrue(
                plane.yMin <= view.yMin &&
                        plane.yMax >= view.yMax
            )

            plane.xMin = -100.0

            assertTrue(
                timeline.planeAtFrame(i).xMin > -100.0
            )
        }
    }

    // 10. Проверка некорректных входных данных
    @Test
    fun invalidSettingsAndIndicesAreRejected() {

        fun invalid(options: ExcursionSettings) {
            assertFailsWith<IllegalArgumentException> {
                ExcursionTimeline(options)
            }
        }

        invalid(settings.copy(keyframes = emptyList()))

        invalid(
            settings.copy(
                keyframes = listOf(
                    Keyframe(0, start),
                    Keyframe(0, zoom)
                )
            )
        )

        invalid(
            settings.copy(
                keyframes = settings.keyframes.reversed()
            )
        )

        invalid(
            settings.copy(
                keyframes = listOf(
                    Keyframe(0, start.copy(yMax = -1.0))
                )
            )
        )

        invalid(
            settings.copy(
                keyframes = listOf(
                    Keyframe(0, start.copy(xMin = Double.NaN))
                )
            )
        )

        invalid(settings.copy(durationMs = 1500))
        invalid(settings.copy(durationMs = 0))
        invalid(settings.copy(fps = 0))
        invalid(settings.copy(width = -1))

        val timeline = ExcursionTimeline(settings)

        assertFailsWith<IllegalArgumentException> {
            timeline.viewAtFrame(-1)
        }

        assertFailsWith<IllegalArgumentException> {
            timeline.viewAtFrame(timeline.frameCount)
        }
    }

    // 11. Проверка отсутствия остановки при перемещении
    @Test
    fun panDoesNotStopAtMiddleKey() {

        val end = ViewRect(0.0, 3.0, 3.0, 5.0)

        val keys = listOf(
            Keyframe(0, start),
            Keyframe(1000, shifted),
            Keyframe(2000, end)
        )

        val timeline = ExcursionTimeline(
            settings.copy(
                keyframes = keys,
                durationMs = 2100
            )
        )

        assertEquals(shifted, timeline.viewAtFrame(30))

        val step = 1.0 / settings.fps

        assertEquals(
            step,
            shifted.centerX - timeline.viewAtFrame(29).centerX,
            1e-10
        )

        assertEquals(
            step,
            timeline.viewAtFrame(31).centerX - shifted.centerX,
            1e-10
        )

        assertEquals(
            0.001,
            timeline.viewAtTime(1001).centerX - shifted.centerX,
            1e-10
        )
    }

    // 12. Проверка отсутствия остановки при масштабировании
    @Test
    fun zoomDoesNotStopAtMiddleKey() {

        val end = ViewRect(
            -0.6875, -0.3125, -0.125, 0.125
        )

        val keys = listOf(
            Keyframe(0, start),
            Keyframe(1000, zoom),
            Keyframe(1500, end)
        )

        val timeline = ExcursionTimeline(
            settings.copy(keyframes = keys)
        )

        assertEquals(zoom, timeline.viewAtTime(1000))

        val before = timeline.viewAtFrame(29).spanX / zoom.spanX
        val after = zoom.spanX / timeline.viewAtFrame(31).spanX

        assertTrue(before > 1.04)
        assertEquals(before, after, 1e-10)
    }

    // 13. Проверка согласования скоростей и заданных пауз
    @Test
    fun unequalSpeedsMeetAtKeyAndExplicitPauseIsKept() {

        val end = ViewRect(0.0, 3.0, 3.0, 5.0)

        val keys = listOf(
            Keyframe(0, start),
            Keyframe(500, shifted),
            Keyframe(1500, end),
            Keyframe(1800, end)
        )

        val timeline = ExcursionTimeline(
            settings.copy(keyframes = keys)
        )

        // Вычисляем скорость до и после ключевого кадра
        val incoming =
            (shifted.centerX - timeline.viewAtTime(499).centerX) * 1000

        val outgoing =
            (timeline.viewAtTime(501).centerX - shifted.centerX) * 1000

        // Проверяем согласование скоростей
        assertEquals(4.0 / 3.0, incoming, 0.01)
        assertEquals(4.0 / 3.0, outgoing, 0.01)

        // Проверяем сохранение специально заданной паузы
        assertEquals(end, timeline.viewAtTime(1600))
    }

    // 14. Проверка плавного поворота камеры
    @Test
    fun rightAngleTurnHasOneTangent() {

        val corner = ViewRect(-1.0, 2.0, -1.0, 1.0)
        val end = ViewRect(-1.0, 2.0, 0.0, 2.0)

        val keys = listOf(
            Keyframe(0, start),
            Keyframe(1000, corner),
            Keyframe(2000, end)
        )

        val t = ExcursionTimeline(
            settings.copy(
                keyframes = keys,
                durationMs = 2100
            )
        )

        assertEquals(corner, t.viewAtFrame(30))

        val a = t.viewAtFrame(29)
        val b = t.viewAtFrame(31)

        val dx1 = corner.centerX - a.centerX
        val dy1 = corner.centerY - a.centerY

        val dx2 = b.centerX - corner.centerX
        val dy2 = b.centerY - corner.centerY

        val cosine = (dx1 * dx2 + dy1 * dy2) /
                (kotlin.math.hypot(dx1, dy1) *
                        kotlin.math.hypot(dx2, dy2))

        assertTrue(cosine > 0.95, "cos = $cosine")
        assertTrue(dx1 > 0.005 && dy2 > 0.005)

        assertEquals(a.spanX, b.spanX, 1e-12)
    }

    // 15. Проверка плавной смены направления зума
    @Test
    fun zoomReversalSlowsDownAtExtremum() {

        val keys = listOf(
            Keyframe(0, start),
            Keyframe(1000, zoom),
            Keyframe(2000, start)
        )

        val t = ExcursionTimeline(
            settings.copy(
                keyframes = keys,
                durationMs = 2100
            )
        )

        assertEquals(zoom, t.viewAtFrame(30))

        val ratio = t.viewAtFrame(29).spanX / zoom.spanX

        assertTrue(
            ratio > 1.0 && ratio < 1.01,
            "ratio = $ratio"
        )

        assertEquals(
            ratio,
            t.viewAtFrame(31).spanX / zoom.spanX,
            1e-10
        )

        for (frame in 0..60) {

            val view = t.viewAtFrame(frame)

            assertTrue(
                view.spanX in zoom.spanX..start.spanX
            )

            assertEquals(
                zoom.centerX,
                view.centerX,
                1e-12
            )
        }
    }

    // 16. Проверка перехода от движения к приближению
    @Test
    fun panToZoomAtUnevenTimesKeepsVelocityContinuous() {

        val left = ViewRect(-3.0, 0.0, -1.0, 1.0)

        val keys = listOf(
            Keyframe(0, left),
            Keyframe(800, start),
            Keyframe(2000, zoom)
        )

        val t = ExcursionTimeline(
            settings.copy(keyframes = keys)
        )

        val a = t.viewAtTime(799)
        val b = t.viewAtTime(801)

        val dx1 = (start.centerX - a.centerX) * 1000
        val dx2 = (b.centerX - start.centerX) * 1000

        assertEquals(dx1, dx2, 0.03)
        assertTrue(dx1 > 0.01)

        assertEquals(
            a.spanX - start.spanX,
            start.spanX - b.spanX,
            0.00005
        )
    }

    // 17. Проверка плавности поворота во время приближения
    @Test
    fun horizontalTurnDuringZoomIsGradual() {

        fun key(
            ms: Long,
            x: Double,
            y: Double,
            w: Double
        ): Keyframe {

            val h = w * 9.0 / 16.0

            return Keyframe(
                ms,
                ViewRect(
                    x - w / 2,
                    x + w / 2,
                    y - h / 2,
                    y + h / 2
                )
            )
        }

        val keys = listOf(
            key(0, -0.731093, 0.181582, 0.082227),
            key(767, -0.736439, 0.181631, 0.030463),
            key(1600, -0.741373, 0.183490, 0.010526),
            key(2600, -0.740622, 0.183544, 0.002865),
            key(3300, -0.740565, 0.183464, 0.001144)
        )

        val camera = ExcursionTimeline(
            settings.copy(
                keyframes = keys,
                durationMs = 3400
            )
        )

        assertEquals(
            keys[2].view,
            camera.viewAtFrame(48)
        )

        val steps = (39..58).map { frame ->

            val a = camera.viewAtFrame(frame - 1)
            val b = camera.viewAtFrame(frame)

            assertTrue(b.spanX < a.spanX)

            (a.centerX - b.centerX) *
                    settings.width / b.spanX
        }

        assertTrue(
            steps.first() > 0 && steps.last() < 0
        )

        for ((a, b) in steps.zipWithNext()) {

            assertTrue(
                kotlin.math.abs(b - a) < 3.0,
                "Рывок по X: $a -> $b"
            )
        }
    }
}