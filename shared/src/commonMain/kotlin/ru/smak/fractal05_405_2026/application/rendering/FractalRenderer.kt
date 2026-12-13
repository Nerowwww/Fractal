package ru.smak.fractal05_405_2026.application.rendering

import ru.smak.fractal05_405_2026.domain.color.ColorSchemes
import ru.smak.fractal05_405_2026.domain.math.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.math.Complex
import ru.smak.fractal05_405_2026.domain.plane.Plane
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.cancellation.CancellationException

class FractalRenderer(
    private val fractal: AlgebraicFractal,
    private val colorScheme: (Float) -> Int = ColorSchemes.Original,
) {
    fun render(plane: Plane, nMax: Int? = null): IntArray = render(plane, nMax) { false }

    /** [isCancelled] may be queried concurrently by the render workers. */
    fun render(plane: Plane, nMax: Int?, isCancelled: () -> Boolean): IntArray {
        val width = plane.width
        val height = plane.height
        require(width > 0 && height > 0 && width.toLong() * height <= Int.MAX_VALUE) {
            "Некорректный размер изображения: ${width}×${height}"
        }
        checkCancellation(isCancelled)

        val pixels = IntArray(width * height)
        val xMin = plane.xMin
        val yMax = plane.yMax
        val xDen = plane.xDen
        val yDen = plane.yDen
        val xCoordinates = DoubleArray(width) { x -> x.toFloat() / xDen + xMin }
        val nextRow = AtomicInteger()
        val stopped = AtomicBoolean()

        val worker = Callable {
            try {
                val point = Complex()
                while (!stopped.get()) {
                    val start = nextRow.getAndUpdate { row -> row + minOf(ROWS_PER_CHUNK, height - row) }
                    if (start == height) break
                    val end = start + minOf(ROWS_PER_CHUNK, height - start)
                    for (y in start until end) {
                        if (stopped.get()) break
                        checkCancellation(isCancelled)
                        point.im = yMax - y.toFloat() / yDen
                        val offset = y * width
                        for (x in 0 until width) {
                            point.re = xCoordinates[x]
                            val value = if (nMax == null) fractal.isInSet(point) else fractal.isInSet(point, nMax)
                            pixels[offset + x] = colorScheme(value)
                        }
                    }
                }
            } catch (failure: Throwable) {
                stopped.set(true)
                throw failure
            }
        }

        val workerCount = minOf(threadCount, (height - 1) / ROWS_PER_CHUNK + 1)
        if (workerCount == 1) {
            worker.call()
        } else {
            try {
                executor.invokeAll(List(workerCount) { worker }).forEach { it.get() }
            } catch (failure: ExecutionException) {
                throw failure.cause ?: failure
            } catch (failure: InterruptedException) {
                stopped.set(true)
                Thread.currentThread().interrupt()
                throw CancellationException("Рендеринг кадра прерван", failure)
            }
        }
        checkCancellation(isCancelled)
        return pixels
    }

    private fun checkCancellation(isCancelled: () -> Boolean) {
        if (Thread.currentThread().isInterrupted || isCancelled()) {
            throw CancellationException("Рендеринг кадра отменён")
        }
    }

    private companion object {
        const val ROWS_PER_CHUNK = 16
        val threadCount = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val threadId = AtomicInteger()
        val executor = Executors.newFixedThreadPool(threadCount) { task ->
            Thread(task, "fractal-render-${threadId.incrementAndGet()}").apply { isDaemon = true }
        }
    }
}
