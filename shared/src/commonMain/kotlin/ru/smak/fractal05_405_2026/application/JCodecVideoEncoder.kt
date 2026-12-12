package ru.smak.fractal05_405_2026.application

import org.jcodec.api.awt.AWTSequenceEncoder
import ru.smak.fractal05_405_2026.application.interfaces.VideoEncoder
import ru.smak.fractal05_405_2026.domain.utils.ImageUtils
import java.io.File
import java.util.concurrent.CancellationException

class JCodecVideoEncoder: VideoEncoder {

    override fun encode(
        outputPath: String,
        width: Int,
        height: Int,
        fps: Int,
        frameCount: Int,
        frameAt: (Int) -> IntArray,
        isCancelled: () -> Boolean,
        progress: (Double) -> Unit
    ){
        val encoder = AWTSequenceEncoder.createSequenceEncoder(
            File(outputPath),
            fps
        )

        try{

            for (i in 0 until frameCount) {
                if (isCancelled()) {
                    throw CancellationException("Генерация видео отменена.")
                }

                val pixels = frameAt(i)

                val image = ImageUtils.toBufferedImage(
                    pixels,
                    width,
                    height
                )

                encoder.encodeImage(image)

                progress(
                    (i+1).toDouble() / frameCount
                )
            }
        } finally {
            encoder.finish()
        }
    }
}