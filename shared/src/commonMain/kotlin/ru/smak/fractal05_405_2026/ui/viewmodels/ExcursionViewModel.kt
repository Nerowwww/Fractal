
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
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.roundToLong


data class ExcursionKeyframeItem(
    val id: Long,
    val view: ViewRect,
)


class ExcursionViewModel(
    frameGenerator: FrameGenerator,
    encoder: VideoEncoder,
    private val dialogs: VideoExportDialogs,
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val saver = ExcursionVideoSaver(frameGenerator, encoder, dialogs)

    private val _keyframes = mutableStateListOf<ExcursionKeyframeItem>()

    private var nextId = 1L
    private var job: Job? = null

    val keyframes: List<ExcursionKeyframeItem> get() = _keyframes

    var selectedIndex by mutableIntStateOf(-1)
        private set

    var durationText by mutableStateOf("10")
        private set
    var fpsText by mutableStateOf("30")
        private set
    var widthText by mutableStateOf("1280")
        private set
    var heightText by mutableStateOf("720")
        private set

    var progress by mutableFloatStateOf(0f)
        private set
    var status by mutableStateOf("Ожидание")
        private set
    var isRunning by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    val hasSelection: Boolean
        get() = selectedIndex in _keyframes.indices

    val validationError: String?
        get() {
            val duration = durationText.toIntOrNull()
            val fps = fpsText.toIntOrNull()
            val width = widthText.toIntOrNull()
            val height = heightText.toIntOrNull()

            return when {
                duration == null || duration !in 1..3600 ->
                    "Длительность должна быть целым числом от 1 до 3600 секунд."
                fps == null || fps !in 1..60 ->
                    "FPS должен быть целым числом от 1 до 60."
                width == null || width !in 160..3840 ->
                    "Ширина должна быть целым числом от 160 до 3840."
                height == null || height !in 120..2160 ->
                    "Высота должна быть целым числом от 120 до 2160."
                width % 2 != 0 || height % 2 != 0 ->
                    "Ширина и высота должны быть чётными (требование H.264/MP4)."
                _keyframes.size < 2 ->
                    "Добавьте минимум два ключевых кадра."
                duration.toLong() * fps < _keyframes.size ->
                    "Слишком мало кадров для выбранной длительности и FPS."
                else -> null
            }
        }

    val canStart: Boolean
        get() = !isRunning && validationError == null

    fun select(index: Int) {
        if (isRunning) return
        if (index in _keyframes.indices) {
            selectedIndex = index
        }
    }

    fun add(view: ViewRect) {
        if (isRunning) return
        _keyframes.add(ExcursionKeyframeItem(id = nextId++, view = view))
        selectedIndex = _keyframes.lastIndex
        error = null
    }

    fun updateSelected(view: ViewRect) {
        if (isRunning || !hasSelection) return
        val current = _keyframes[selectedIndex]
        _keyframes[selectedIndex] = current.copy(view = view)
        error = null
    }

    fun remove(index: Int) {
        if (isRunning || index !in _keyframes.indices) return
        _keyframes.removeAt(index)
        selectedIndex = when {
            selectedIndex == index -> -1
            selectedIndex > index -> selectedIndex - 1
            else -> selectedIndex
        }
    }

    fun move(index: Int, delta: Int) {
        if (isRunning) return
        val target = index + delta
        if (index !in _keyframes.indices || target !in _keyframes.indices) return

        val item = _keyframes.removeAt(index)
        _keyframes.add(target, item)
        selectedIndex = when (selectedIndex) {
            index -> target
            target -> index
            else -> selectedIndex
        }
    }

    fun onDurationChange(input: String) {
        if (isRunning) return
        durationText = filterDigits(input, maxLength = 4)
        error = null
    }

    fun onFpsChange(input: String) {
        if (isRunning) return
        fpsText = filterDigits(input, maxLength = 2)
        error = null
    }

    fun onWidthChange(input: String) {
        if (isRunning) return
        widthText = filterDigits(input, maxLength = 4)
        error = null
    }

    fun onHeightChange(input: String) {
        if (isRunning) return
        heightText = filterDigits(input, maxLength = 4)
        error = null
    }

    fun start(renderFrame: (Plane) -> BufferedImage) {
        if (isRunning) return
        val settings = buildSettings()
        if (settings == null) {
            error = validationError ?: "Некорректные настройки экскурсии."
            return
        }

        error = null
        progress = 0f
        status = "Выбор файла..."
        isRunning = true

        val startedJob = saver.startSave(
            scope = scope,
            settings = settings,
            renderer = renderFrame,
            onProgress = { current, total ->
                scope.launch(Dispatchers.Main) {
                    if (isRunning) {
                        progress = current.toFloat() / total.coerceAtLeast(1)
                        status = "Создание кадра $current из $total"
                    }
                }
            },
            onResult = { result ->
                job = null
                isRunning = false
                when (result) {
                    is VideoSaveResult.Success -> {
                        progress = 1f
                        status = "Видео успешно создано."
                        error = null
                    }
                    VideoSaveResult.Cancelled -> {
                        status = "Сохранение отменено."
                    }
                    is VideoSaveResult.Error -> {
                        error = result.message
                        status = "Ошибка генерации."
                    }
                }
            },
        )

        if (startedJob == null) {
            isRunning = false
        } else {
            job = startedJob
            status = "Подготовка видео..."
        }
    }

    fun cancel() {
        val activeJob = job ?: return
        job = null
        isRunning = false
        status = "Генерация остановлена."
        activeJob.cancel()
    }

    fun dispose() {
        cancel()
        scope.cancel()
    }

    override fun onCleared() {
        dispose()
        super.onCleared()
    }

    fun clear() {
        if (isRunning) return

        _keyframes.clear()
        selectedIndex = -1
        error = null
        progress = 0f
        status = "Ожидание"
    }

    private fun buildSettings(): ExcursionSettings? {
        if (validationError != null) return null
        val durationSeconds = durationText.toIntOrNull() ?: return null
        val fps = fpsText.toIntOrNull() ?: return null
        val width = widthText.toIntOrNull() ?: return null
        val height = heightText.toIntOrNull() ?: return null

        val durationMs = durationSeconds * 1000L
        val times = computeProportionalTimes(_keyframes.map { it.view }, durationMs)
        //val lastIndex = _keyframes.lastIndex
        val keys = _keyframes.mapIndexed { index, item ->
            Keyframe(
                timeMs = times[index],
                view = item.view,
            )
        }
        return ExcursionSettings(
            keyframes = keys,
            durationMs = durationMs,
            fps = fps,
            width = width,
            height = height,
            easing = SmoothStepEasing,
        )
    }
    private fun computeProportionalTimes(views: List<ViewRect>, durationMs: Long): LongArray {
        val count = views.size
        val result = LongArray(count)
        if (count <= 1) return result

        val distances = DoubleArray(count - 1) { i ->
            val base = cameraDistance(views[i], views[i + 1]).coerceAtLeast(MIN_SEGMENT_WEIGHT)
            if (count >= 3 && (i == 0 || i == count - 2)) base * 1.2 else base
        }
        val totalDistance = distances.sum()

        result[0] = 0L
        result[count - 1] = durationMs

        var accumulated = 0.0
        for (i in 1 until count - 1) {
            accumulated += distances[i - 1]
            val rawTime = (durationMs * (accumulated / totalDistance)).roundToLong()
            // Гарантируем строгое возрастание timeMs (требование ExcursionTimeline)
            val minAllowed = result[i - 1] + 1L
            val maxAllowed = durationMs - (count - 1 - i)
            result[i] = rawTime.coerceIn(minAllowed, maxAllowed)
        }
        return result
    }

    private fun cameraDistance(a: ViewRect, b: ViewRect): Double {
        fun axis(from: Double, to: Double, shift: Double): Double {
            val zoom = ln(to) - ln(from)
            val span = if (zoom == 0.0) from else (to - from) / zoom
            return hypot(shift / span, zoom)
        }

        val x = axis(a.spanX, b.spanX, b.centerX - a.centerX)
        val y = axis(a.spanY, b.spanY, b.centerY - a.centerY)
        return hypot(x, y)
    }

    private companion object {
        const val MIN_SEGMENT_WEIGHT = 0.1
    }

    private fun filterDigits(input: String, maxLength: Int): String =
        input.filter(Char::isDigit).take(maxLength)
}

