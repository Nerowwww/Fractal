
package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.*
import ru.smak.fractal05_405_2026.application.excursion.*
import ru.smak.fractal05_405_2026.domain.excursion.*
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import ru.smak.fractal05_405_2026.ui.dialogs.VideoExportDialogs
import java.awt.image.BufferedImage

class ExcursionViewModel(
    frameGenerator: FrameGenerator,
    encoder: VideoEncoder,
    private val dialogs: VideoExportDialogs,
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val saver = ExcursionVideoSaver(frameGenerator, encoder, dialogs)

    val keyframes = mutableStateListOf<ViewRect>()

    var durationSeconds by mutableIntStateOf(10)
        private set
    var fps by mutableIntStateOf(30)
        private set
    var width by mutableIntStateOf(1280)
        private set
    var height by mutableIntStateOf(720)
        private set

    var progress by mutableFloatStateOf(0f)
        private set
    var status by mutableStateOf("Ожидание")
        private set
    var isRunning by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var job: Job? = null

    fun add(view: ViewRect) {
        keyframes.add(view)
    }

    fun remove(index: Int) {
        if (index in keyframes.indices) {
            keyframes.removeAt(index)
        }
    }

    fun update(index: Int, view: ViewRect) {
        if (index in keyframes.indices) {
            keyframes[index] = view
        }
    }

    fun move(index: Int, delta: Int) {
        val target = index + delta

        if (index !in keyframes.indices ||
            target !in keyframes.indices
        ) return

        val item = keyframes.removeAt(index)
        keyframes.add(target, item)
    }

    fun updateSettings(
        duration: Int = durationSeconds,
        newFps: Int = fps,
        newWidth: Int = width,
        newHeight: Int = height,
    ) {
        if (duration in 1..3600) durationSeconds = duration
        if (newFps in 1..60) fps = newFps
        if (newWidth in 160..3840 && newWidth % 2 == 0) width = newWidth
        if (newHeight in 120..2160 && newHeight % 2 == 0) height = newHeight
    }

    fun start(renderFrame: (Plane) -> BufferedImage) {
        if (isRunning) return

        if (keyframes.size < 2) {
            error = "Добавьте минимум два ключевых кадра."
            return
        }

        val durationMs = durationSeconds * 1000L

        val keys = keyframes.mapIndexed { index, view ->
            Keyframe(
                timeMs = durationMs * index / (keyframes.size - 1),
                view = view,
            )
        }

        val settings = try {
            ExcursionSettings(
                keyframes = keys,
                durationMs = durationMs,
                fps = fps,
                width = width,
                height = height,
                easing = SmoothStepEasing,
            )
        } catch (e: IllegalArgumentException) {
            error = e.message ?: "Некорректные настройки."
            return
        }

        isRunning = true
        progress = 0f
        error = null
        status = "Подготовка видео..."

        job = scope.launch {
            try {
                val target = dialogs.chooseSaveTarget() ?: run {
                    status = "Сохранение отменено."
                    return@launch
                }

                val result = saver.encodeToFile(
                    settings = settings,
                    outputPath = target.format.ensureExtension(target.filePath),
                    renderer = renderFrame,
                    onProgress = { current, total ->
                        progress = current.toFloat() / total.coerceAtLeast(1)
                        status = "Создание кадра $current из $total"
                    },
                )

                when (result) {
                    is VideoSaveResult.Success -> {
                        progress = 1f
                        status = "Видео успешно создано."
                        dialogs.showSuccess(result.filePath)
                    }

                    VideoSaveResult.Cancelled -> {
                        status = "Генерация остановлена."
                    }

                    is VideoSaveResult.Error -> {
                        error = result.message
                        status = "Ошибка генерации."
                        dialogs.showError(result.message)
                    }
                }
            } catch (e: CancellationException) {
                status = "Генерация остановлена."
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Не удалось создать видео."
                status = "Ошибка генерации."
            } finally {
                isRunning = false
            }
        }
    }

    fun cancel() {
        job?.cancel()
    }

    override fun onCleared() {
        job?.cancel()
        scope.cancel()
        super.onCleared()
    }
}
