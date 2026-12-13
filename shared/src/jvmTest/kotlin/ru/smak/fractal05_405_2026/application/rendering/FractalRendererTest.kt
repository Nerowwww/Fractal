package ru.smak.fractal05_405_2026.application.rendering

import ru.smak.fractal05_405_2026.domain.math.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.math.Complex
import ru.smak.fractal05_405_2026.domain.plane.Converter
import ru.smak.fractal05_405_2026.domain.plane.Plane
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue

class FractalRendererTest {
    @Test
    fun rendersEveryPixelInOrderAcrossChunkBoundaries() {
        val plane = Plane(-2.2, 0.9, -1.3, 0.6, 51, 53)
        fun sample(x: Double, y: Double): Float = (x * 1000 + y * 100).toFloat()
        val renderer = FractalRenderer(object : AlgebraicFractal {
            override fun isInSet(c: Complex): Float = sample(c.re, c.im)
        }) { it.toRawBits() }

        val expected = IntArray(plane.width * plane.height) { index ->
            val x = Converter.xScrToCrt((index % plane.width).toFloat(), plane)
            val y = Converter.yScrToCrt((index / plane.width).toFloat(), plane)
            sample(x, y).toRawBits()
        }

        assertContentEquals(expected, renderer.render(plane))
    }

    @Test
    fun stopsAtRowBoundaryWhenCancelled() {
        val plane = Plane(-2.0, 1.0, -1.0, 1.0, 12, 64)
        val pixelsRendered = AtomicInteger()
        val renderer = FractalRenderer(object : AlgebraicFractal {
            override fun isInSet(c: Complex): Float {
                pixelsRendered.incrementAndGet()
                return 0f
            }
        })

        assertFailsWith<CancellationException> {
            renderer.render(plane, null) { pixelsRendered.get() >= plane.width }
        }
        assertTrue(pixelsRendered.get() in plane.width until plane.width * plane.height)
    }

    @Test
    fun propagatesOriginalFailureFromAWorker() {
        val failure = IllegalStateException("Pixel calculation failed")
        val renderer = FractalRenderer(object : AlgebraicFractal {
            override fun isInSet(c: Complex): Float = throw failure
        })

        assertSame(failure, assertFailsWith<IllegalStateException> {
            renderer.render(Plane(-2.0, 1.0, -1.0, 1.0, 12, 64))
        })
    }
}
