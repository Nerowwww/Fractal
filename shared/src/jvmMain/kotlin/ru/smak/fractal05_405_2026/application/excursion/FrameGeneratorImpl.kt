package ru.smak.fractal05_405_2026.application.excursion

import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.excursion.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.plane.Plane
import java.awt.image.BufferedImage
import java.awt.image.DataBufferInt

class FrameGeneratorImpl(
    private val interpolator: CameraInterpolator = SmoothCameraInterpolator(),
) : FrameGenerator {
    /** Renders frames on demand and reports progress on the consuming thread. */
    override fun generate(
        settings: ExcursionSettings,
        renderer: (Plane) -> BufferedImage,
        onProgress: (currentFrame: Int, totalFrames: Int) -> Unit,
    ): Sequence<BufferedImage> {
        val timeline = ExcursionTimeline(settings, interpolator)
        return (0 until timeline.frameCount).asSequence().map { index ->
            val frame = renderer(timeline.planeAtFrame(index))
            require(frame.width == settings.width && frame.height == settings.height) {
                "Размер кадра ${index + 1} не соответствует настройкам экскурсии"
            }
            onProgress(index + 1, timeline.frameCount)
            frame
        }
    }

    fun generate(
        settings: ExcursionSettings,
        renderer: FractalRenderer,
        onProgress: (currentFrame: Int, totalFrames: Int) -> Unit,
    ): Sequence<BufferedImage> = generate(settings, renderer, { null }, onProgress)

    fun generate(
        settings: ExcursionSettings,
        renderer: FractalRenderer,
        nMaxProvider: (Plane) -> Int?,
        onProgress: (currentFrame: Int, totalFrames: Int) -> Unit,
    ): Sequence<BufferedImage> = generate(settings, frameRenderer(renderer, nMaxProvider), onProgress)

    /** Adapts the shared renderer for ExcursionVideoSaver and evaluates the limit once per frame. */
    fun frameRenderer(
        renderer: FractalRenderer,
        nMaxProvider: (Plane) -> Int? = { null },
    ): (Plane) -> BufferedImage = frameRenderer(renderer, nMaxProvider) { false }

    fun frameRenderer(
        renderer: FractalRenderer,
        nMaxProvider: (Plane) -> Int?,
        isCancelled: () -> Boolean,
    ): (Plane) -> BufferedImage = { plane ->
        val pixels = renderer.render(plane, nMaxProvider(plane), isCancelled)
        BufferedImage(plane.width, plane.height, BufferedImage.TYPE_INT_RGB).apply {
            val destination = (raster.dataBuffer as DataBufferInt).data
            System.arraycopy(pixels, 0, destination, 0, pixels.size)
        }
    }
}
