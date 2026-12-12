package ru.smak.fractal05_405_2026.application.excursion

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.smak.fractal05_405_2026.domain.excursion.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.ui.dialogs.VideoExportDialogs
import java.awt.image.BufferedImage
import java.io.IOException

sealed interface VideoSaveResult {
    data class Success(val filePath: String) : VideoSaveResult
    data object Cancelled : VideoSaveResult
    data class Error(val message: String, val cause: Throwable? = null) : VideoSaveResult
}

class ExcursionVideoSaver(
    private val frameGenerator: FrameGenerator,
    private val videoEncoder: VideoEncoder,
    private val dialogs: VideoExportDialogs,
) {
    /**
     * Открывает диалог сохранения и асинхронно генерирует + кодирует видео.
     * Возвращает Job (для кнопки «Отмена» или отмены при закрытии окна), либо null,
     * если пользователь отменил выбор файла или настройки не прошли проверку.
     */
    fun startSave(
        scope: CoroutineScope,
        settings: ExcursionSettings,
        renderer: (Plane) -> BufferedImage,
        onProgress: (currentFrame: Int, totalFrames: Int) -> Unit = { _, _ -> },
        onResult: (VideoSaveResult) -> Unit = {},
    ): Job? {
        val validationError = validateSettings(settings)
        if (validationError != null) {
            dialogs.showError(validationError)
            onResult(VideoSaveResult.Error(validationError))
            return null
        }

        val target = dialogs.chooseSaveTarget() ?: run {
            onResult(VideoSaveResult.Cancelled)
            return null
        }

        return scope.launch {
            val result = encodeToFile(
                settings = settings,
                outputPath = target.filePath,
                renderer = renderer,
                onProgress = onProgress,
            )
            when (result) {
                is VideoSaveResult.Success -> dialogs.showSuccess(result.filePath)
                is VideoSaveResult.Error -> dialogs.showError(result.message)
                VideoSaveResult.Cancelled -> Unit
            }
            onResult(result)
        }
    }

    suspend fun encodeToFile(
        settings: ExcursionSettings,
        outputPath: String,
        renderer: (Plane) -> BufferedImage,
        onProgress: (currentFrame: Int, totalFrames: Int) -> Unit = { _, _ -> },
    ): VideoSaveResult = try {
        withContext(Dispatchers.Default) {
            val job = coroutineContext[Job]
            val checkNotCancelled = {
                if (job?.isActive == false) {
                    throw CancellationException("Сохранение видео отменено")
                }
            }

            val frames = frameGenerator.generate(
                settings = settings,
                renderer = { plane ->
                    checkNotCancelled()
                    renderer(plane)
                },
                onProgress = { current, total ->
                    checkNotCancelled()
                    onProgress(current, total)
                },
            )

            videoEncoder.encode(
                frames = frames,
                fps = settings.fps,
                outputPath = outputPath,
                isCancelled = { job?.isActive == false },
            )
        }
        VideoSaveResult.Success(outputPath)
    } catch (e: CancellationException) {
        if (!currentCoroutineContext().isActive) {
            throw e
        }
        VideoSaveResult.Cancelled
    } catch (e: IllegalArgumentException) {
        VideoSaveResult.Error("Некорректные параметры видео:\n${e.message}", e)
    } catch (e: SecurityException) {
        VideoSaveResult.Error("Нет прав на запись в выбранную папку:\n${e.message}", e)
    } catch (e: IOException) {
        VideoSaveResult.Error("Ошибка записи файла (проверьте права и свободное место):\n${e.message}", e)
    } catch (e: OutOfMemoryError) {
        VideoSaveResult.Error("Недостаточно оперативной памяти. Попробуйте уменьшить разрешение видео.", e)
    } catch (e: Exception) {
        VideoSaveResult.Error("Не удалось сохранить видео:\n${e.message ?: e::class.simpleName}", e)
    }

    private fun validateSettings(settings: ExcursionSettings): String? = when {
        settings.keyframes.isEmpty() -> "Добавьте хотя бы один ключевой кадр."
        settings.durationMs <= 0L -> "Длительность видео должна быть больше 0."
        settings.fps <= 0 -> "Частота кадров (FPS) должна быть больше 0."
        settings.width <= 0 || settings.height <= 0 -> "Ширина и высота видео должны быть положительными."
        settings.width % 2 != 0 || settings.height % 2 != 0 ->
            "Ширина и высота видео должны быть чётными (например, 1280×720), сейчас: ${settings.width}×${settings.height}."
        else -> null
    }
}