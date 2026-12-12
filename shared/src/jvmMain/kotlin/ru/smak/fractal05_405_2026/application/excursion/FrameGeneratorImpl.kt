package ru.smak.fractal05_405_2026.application.excursion

import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.excursion.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.plane.Plane
import java.awt.image.BufferedImage

class FrameGeneratorImpl(
    private val interpolator: CameraInterpolator = SmoothCameraInterpolator(),
) : FrameGenerator {
    /** Renders on the consuming thread, with progress reported after each successful render. */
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
    ): Sequence<BufferedImage> = generate(settings, { plane ->
        // FractalRenderer already distributes the image rows among worker threads.
        val pixels = renderer.render(plane)
        BufferedImage(plane.width, plane.height, BufferedImage.TYPE_INT_RGB).apply {
            setRGB(0, 0, width, height, pixels, 0, width)
        }
    }, onProgress)
}
