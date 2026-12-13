package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.smak.fractal05_405_2026.application.DefaultCameralInterpolator
import ru.smak.fractal05_405_2026.application.interfaces.FrameGenerator
import ru.smak.fractal05_405_2026.application.interfaces.VideoEncoder
import ru.smak.fractal05_405_2026.application.model.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.model.KeyFrame
import ru.smak.fractal05_405_2026.domain.model.ViewRect

class ExcursionViewModel(
    private val frameGenerator: FrameGenerator,
    private val encoder: VideoEncoder,
    private val dialogs: VideoExportDialogs
) : ViewModel() {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main
    )

    val keyframes = mutableStateListOf<KeyFrame>()

    var settings by mutableStateOf(ExcursionSettings())
        private set

    var progress by mutableStateOf(0f)
        private set

    var status by mutableStateOf("Ожидание")
        private set

    var isRunning by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    private var job: Job? = null

    private var nextId = 1L

    private val interpolator = DefaultCameralInterpolator()

    // Добавление ключевого кадра
    fun add(view: ViewRect) {

        keyframes.add(
            KeyFrame(
                id = nextId++,
                title = "Кадр ${keyframes.size + 1}",
                view = view
            )
        )
    }

    // Удаление ключевого кадра
    fun remove(index: Int) {

        if (index in keyframes.indices) {
            keyframes.removeAt(index)
        }
    }

    // Изменение порядка ключевых кадров
    fun move(index: Int, delta: Int) {

        val target = index + delta

        if (index in keyframes.indices &&
            target in keyframes.indices
        ) {

            val item = keyframes.removeAt(index)

            keyframes.add(target, item)
        }
    }

    // Изменение выбранного ключевого кадра
    fun update(index: Int, view: ViewRect) {

        if (index in keyframes.indices) {

            keyframes[index] = keyframes[index].copy(
                view = view
            )
        }
    }

    // Изменение настроек видео
    fun updateSettings(
        duration: Int = settings.durationSeconds,
        fps: Int = settings.fps,
        width: Int = settings.width,
        height: Int = settings.height
    ) {

        runCatching {

            ExcursionSettings(
                durationSeconds = duration,
                fps = fps,
                width = width,
                height = height
            )

        }.onSuccess {

            settings = it
            error = null

        }.onFailure {

            error = it.message
        }
    }

    // Запуск генерации видео
    fun start(path: String) {

        if (isRunning) return

        if (keyframes.size < 2) {

            error = "Добавьте, пожалуйста, минимум два кадра :)"
            return
        }

        val frames = keyframes.toList()
        val config = settings

        isRunning = true
        progress = 0f
        error = null
        status = "Генерация видео..."

        job = scope.launch {

            try {

                val taskContext = currentCoroutineContext()

                withContext(Dispatchers.IO) {

                    encoder.encode(
                        outputPath = path,
                        width = config.width,
                        height = config.height,
                        fps = config.fps,
                        frameCount = config.totalFrames,

                        frameAt = { index ->

                            val p = if (config.totalFrames <= 1) {
                                1.0
                            } else {
                                index.toDouble() /
                                        (config.totalFrames - 1)
                            }

                            // Определяем положение камеры
                            val view = interpolator.at(
                                frames,
                                p
                            )

                            // Генерируем изображение
                            frameGenerator.generate(
                                view,
                                config
                            )
                        },

                        isCancelled = {
                            !taskContext.isActive
                        },

                        progress = { value ->

                            scope.launch {
                                progress = value.toFloat()
                            }
                        }
                    )
                }

                progress = 1f
                status = "Ура, победа! Видео успешно создано!"

            } catch (e: CancellationException) {

                status = "Генерация остановлена."

            } catch (e: Exception) {

                error = e.message ?: "Ошибка создания видео :("
                status = "Ошибка :((("

            } finally {

                isRunning = false
            }
        }
    }

    // Остановка генерации
    fun cancel() {

        job?.cancel()
    }

    override fun onCleared() {

        job?.cancel()
        scope.cancel()

        super.onCleared()
    }
}