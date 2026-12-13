package ru.smak.fractal05_405_2026.application.excursion

import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.excursion.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.excursion.Keyframe
import ru.smak.fractal05_405_2026.domain.excursion.SmoothStepEasing
import ru.smak.fractal05_405_2026.domain.math.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.math.Complex
import ru.smak.fractal05_405_2026.domain.math.Mandelbrot
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import java.awt.image.BufferedImage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FrameGeneratorImplTest {
    private val generator = FrameGeneratorImpl()
    private val settings = ExcursionSettings(
        keyframes = listOf(
            Keyframe(0, ViewRect(-2.0, 1.0, -1.0, 1.0)),
            Keyframe(1000, ViewRect(-1.0, 0.0, -0.5, 0.5)),
        ),
        durationMs = 1000,
        fps = 4,
        width = 24,
        height = 16,
        easing = SmoothStepEasing,
    )

    @Test
    fun rendersOnDemandInTimelineOrderAndReportsProgress() {
        val positions = mutableListOf<Double>()
        val progress = mutableListOf<Pair<Int, Int>>()
        val frames = generator.generate(settings, { plane ->
            positions += plane.xMin
            BufferedImage(plane.width, plane.height, BufferedImage.TYPE_INT_RGB)
        }) { current, total -> progress += current to total }

        assertTrue(positions.isEmpty())
        val iterator = frames.iterator()
        iterator.next()
        assertEquals(1, positions.size)
        while (iterator.hasNext()) iterator.next()

        val timeline = ExcursionTimeline(settings)
        assertEquals((0 until timeline.frameCount).map { timeline.planeAtFrame(it).xMin }, positions)
        assertEquals((1..4).map { it to 4 }, progress)
    }

    @Test
    fun rejectsWrongImageSizeBeforeReportingProgress() {
        val frames = generator.generate(settings, {
            BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB)
        }) { _, _ -> error("Progress reported for an invalid frame") }

        assertFailsWith<IllegalArgumentException> { frames.first() }
    }

    @Test
    fun preservesPixelsFromFractalRenderer() {
        val renderer = FractalRenderer(Mandelbrot(30, { z, c -> z * z + c }))
        val plane = ExcursionTimeline(settings).planeAtFrame(0)
        val frame = generator.generate(settings, renderer) { _, _ -> }.first()
        val expected = renderer.render(plane).map { it or 0xff000000.toInt() }

        assertEquals(BufferedImage.TYPE_INT_RGB, frame.type)
        assertEquals(expected, frame.getRGB(0, 0, frame.width, frame.height, null, 0, frame.width).toList())
        assertTrue(expected.toSet().size > 1)
    }

    @Test
    fun calculatesDynamicLimitOncePerFrameAndUsesItForEveryPixel() {
        val renderer = FractalRenderer(object : AlgebraicFractal {
            override fun isInSet(c: Complex): Float = 0f
            override fun isInSet(c: Complex, nMax: Int): Float = nMax.toFloat()
        }) { it.toInt() }
        val positions = mutableListOf<Double>()
        val frames = generator.generate(
            settings,
            renderer,
            nMaxProvider = { plane ->
                positions += plane.xMin
                if (positions.size == 2) null else positions.size
            },
        ) { _, _ -> }.toList()

        val timeline = ExcursionTimeline(settings)
        assertEquals((0 until timeline.frameCount).map { timeline.planeAtFrame(it).xMin }, positions)
        assertEquals(listOf(1, 0, 3, 4), frames.map { frame ->
            val pixels = frame.getRGB(0, 0, frame.width, frame.height, null, 0, frame.width)
            pixels.map { it and 0xffffff }.distinct().single()
        })
    }
}
