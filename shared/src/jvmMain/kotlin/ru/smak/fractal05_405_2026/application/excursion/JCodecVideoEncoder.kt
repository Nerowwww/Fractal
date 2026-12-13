package ru.smak.fractal05_405_2026.application.excursion

import org.jcodec.api.awt.AWTSequenceEncoder
import org.jcodec.common.io.NIOUtils
import org.jcodec.common.io.SeekableByteChannel
import org.jcodec.common.model.Rational
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.coroutines.cancellation.CancellationException

class JCodecVideoEncoder : VideoEncoder {
    override fun encode(
        frames: Sequence<BufferedImage>,
        fps: Int,
        outputPath: String,
        isCancelled: () -> Boolean
    ){
        require(fps > 0) { "Частота кадров (FPS) должна быть положительной, получено: $fps" }
        require(outputPath.isNotBlank()) { "Не указан путь для сохранения видеофайла" }
        
        val outputFile = File(outputPath).absoluteFile
        val parentDir = outputFile.parentFile
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw IOException("Не удалось создать папку для сохранения: ${parentDir.absolutePath}")
        }

        val tempFile = File(parentDir, ".${outputFile.name}.${System.nanoTime()}.part")
        var channel: SeekableByteChannel? = null
        var completed = false

        try {
            channel = NIOUtils.writableFileChannel(tempFile.absolutePath)
            // Создаём энкодер с нужным FPS
            val encoder = AWTSequenceEncoder(channel, Rational.R(fps, 1))

            var expectedWidth = -1
            var expectedHeight = -1
            var encodedFrames = 0

                // Последовательно кодируем каждый кадр
                for (frame in frames) {
                    if (isCancelled()) {
                        throw CancellationException("Кодирование видео отменено пользователем")
                    }
                    validateFrame(frame, expectedWidth, expectedHeight, encodedFrames + 1)
                    if (expectedWidth == -1) {
                        expectedWidth = frame.width
                        expectedHeight = frame.height
                    }

                    val rgbFrame = ensureRgbImage(frame)
                    encoder.encodeImage(rgbFrame)
                    encodedFrames++
                }

                if (isCancelled()) {
                    throw CancellationException("Кодирование видео отменено пользователем")
                }

                require(encodedFrames > 0) { "Последовательность кадров пуста — видео не создано" }
                encoder.finish()
                completed = true
            } finally {
// Сначала обязательно закрываем канал, и только потом работаем с файлами на диске
                NIOUtils.closeQuietly(channel)

                if (completed) {
                    try {
                        Files.move(
                            tempFile.toPath(),
                            outputFile.toPath(),
                            StandardCopyOption.REPLACE_EXISTING,
                        )
                    } catch (e: IOException) {
                        tempFile.delete()
                        throw IOException(
                            "Не удалось сохранить итоговый файл ${outputFile.name}: ${e.message}",
                            e,
                        )
                    }
                } else if (tempFile.exists()) {
                    tempFile.delete()
                }
            }

        }
    private fun validateFrame(
        frame: BufferedImage,
        expectedWidth: Int,
        expectedHeight: Int,
        frameNumber: Int,
    ) {
        require(frame.width > 0 && frame.height > 0) {
            "Некорректный размер кадра №$frameNumber: ${frame.width}×${frame.height}"
        }
        require(frame.width % 2 == 0 && frame.height % 2 == 0) {
            "Для кодирования MP4 (H.264) ширина и высота должны быть чётными, получено: ${frame.width}×${frame.height}"
        }
        if (expectedWidth != -1) {
            require(frame.width == expectedWidth && frame.height == expectedHeight) {
                "Размер кадра №$frameNumber (${frame.width}×${frame.height}) не совпадает с первым кадром ($expectedWidth×$expectedHeight)"
            }
        }
    }

    private fun ensureRgbImage(source: BufferedImage): BufferedImage {
        if (source.type == BufferedImage.TYPE_INT_RGB || source.type == BufferedImage.TYPE_3BYTE_BGR) {
            return source
        }
        val converted = BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_RGB)
        val graphics = converted.createGraphics()
        try {
            graphics.drawImage(source, 0, 0, null)
        } finally {
            graphics.dispose()
        }
        return converted
    }
}