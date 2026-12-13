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

        invalid(settings.copy(
            keyframes = listOf(
                Keyframe(0, start),
                Keyframe(0, zoom)
            )
        ))

        invalid(settings.copy(
            keyframes = settings.keyframes.reversed()
        ))

        invalid(settings.copy(
            keyframes = listOf(
                Keyframe(0, start.copy(yMax = -1.0))
            )
        ))

        invalid(settings.copy(
            keyframes = listOf(
                Keyframe(0, start.copy(xMin = Double.NaN))
            )
        ))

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
}