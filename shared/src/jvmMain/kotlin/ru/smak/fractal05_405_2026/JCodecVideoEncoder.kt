package ru.smak.fractal05_405_2026

import org.jcodec.api.awt.AWTSequenceEncoder
import ru.smak.fractal05_405_2026.application.excursion.VideoEncoder
import java.awt.image.BufferedImage
import java.io.File
import org.jcodec.common.io.NIOUtils
import org.jcodec.common.model.Rational

class JCodecVideoEncoder : VideoEncoder {
    override fun encode(
        frames: Sequence<BufferedImage>,
        fps: Int,
        outputFile: File
    ){
        val out = NIOUtils.writableFileChannel(outputFile.absolutePath)
        try {
            // Создаём энкодер с нужным FPS
            val encoder = AWTSequenceEncoder(out, Rational.R(fps, 1))
            try {
                // Последовательно кодируем каждый кадр
                for (frame in frames) {
                    encoder.encodeImage(frame)
                }
                encoder.finish()
            } finally {
                // В случае ошибки всё равно пытаемся освободить ресурсы энкодера
                // (finish() вызывается только при успехе, но AWTSequenceEncoder
                // не имеет отдельного close(), поэтому просто выходим)
            }
        } finally {
            NIOUtils.closeQuietly(out)
        }
    }
}