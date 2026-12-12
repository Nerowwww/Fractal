package ru.smak.fractal05_405_2026.ui.excursion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.rememberWindowState
import ru.smak.fractal05_405_2026.domain.excursion.Easing
import ru.smak.fractal05_405_2026.domain.excursion.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.excursion.Keyframe
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import kotlin.math.roundToLong

@Composable
fun ExcursionWindow(
    visible: Boolean,
    onClose: () -> Unit,
    currentPlane: () -> Plane,
    onExport: ((ExcursionSettings) -> Unit)? = null,
) {
    var durationText by remember { mutableStateOf("10000") }
    var fpsText by remember { mutableStateOf("30") }
    var widthText by remember { mutableStateOf("1280") }
    var heightText by remember { mutableStateOf("720") }
    var timeText by remember { mutableStateOf("0") }
    val keyframes = remember { mutableStateListOf<Keyframe>() }
    val windowState = rememberWindowState(width = 690.dp, height = 500.dp)

    if (!visible) return

    val duration = durationText.toLongOrNull()?.takeIf { it > 0 }
    val fps = fpsText.toIntOrNull()?.takeIf { it > 0 }
    val width = widthText.toIntOrNull()?.takeIf { it > 0 }
    val height = heightText.toIntOrNull()?.takeIf { it > 0 }
    val time = timeText.toLongOrNull()
    val keyframeError = when {
        duration == null -> "Укажите длительность экскурсии."
        time == null || time !in 0L..duration -> "Время кадра должно быть в пределах экскурсии."
        keyframes.any { it.timeMs == time } -> "На это время уже добавлен кадр."
        else -> null
    }
    val settingsError = when {
        duration == null || fps == null || width == null || height == null ->
            "Длительность, FPS и размеры должны быть положительными целыми числами."
        width.toLong() * height > Int.MAX_VALUE -> "Слишком большое разрешение."
        keyframes.size < 2 -> "Добавьте хотя бы два ключевых кадра."
        keyframes.any { it.timeMs > duration } -> "Один из кадров выходит за пределы длительности."
        else -> {
            val count = (duration * fps.toDouble() / 1000).roundToLong()
            when {
                count > Int.MAX_VALUE -> "Слишком много кадров."
                count < keyframes.size -> "Увеличьте длительность или FPS."
                else -> null
            }
        }
    }

    Window(onCloseRequest = onClose, title = "Экскурсия по фракталу", state = windowState) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Параметры видео", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberField("Длительность, мс", durationText, { durationText = it }, Modifier.weight(1.5f))
                        NumberField("FPS", fpsText, { fpsText = it }, Modifier.weight(1f))
                        NumberField("Ширина", widthText, { widthText = it }, Modifier.weight(1f))
                        NumberField("Высота", heightText, { heightText = it }, Modifier.weight(1f))
                    }
                    Text("Ключевые кадры", style = MaterialTheme.typography.titleMedium)
                    Text("Выберите область в главном окне, затем добавьте её как ключевой кадр.")
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumberField("Время кадра, мс", timeText, { timeText = it }, Modifier.weight(1f))
                        Button(
                            enabled = keyframeError == null,
                            onClick = {
                                val plane = currentPlane()
                                val view = ViewRect(plane.xMin, plane.xMax, plane.yMin, plane.yMax)
                                keyframes.add(Keyframe(requireNotNull(time), view))
                                keyframes.sortBy { it.timeMs }
                            },
                        ) {
                            Text("Добавить текущий вид")
                        }
                    }
                    keyframeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    LazyColumn(Modifier.weight(1f)) {
                        itemsIndexed(keyframes, key = { _, frame -> frame.timeMs }) { index, frame ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("Кадр ${index + 1} · ${frame.timeMs} мс", Modifier.weight(1f))
                                TextButton(onClick = { keyframes.remove(frame) }) { Text("Удалить") }
                            }
                        }
                    }
                    if (settingsError != null) {
                        Text(settingsError, color = MaterialTheme.colorScheme.error)
                    } else if (onExport != null) {
                        Button(onClick = {
                            onExport(
                                ExcursionSettings(
                                    keyframes.toList(),
                                    requireNotNull(duration),
                                    requireNotNull(fps),
                                    requireNotNull(width),
                                    requireNotNull(height),
                                    object : Easing {
                                        override fun ease(t: Double): Double = t * t * (3 - 2 * t)
                                    },
                                ),
                            )
                        }) {
                            Text("Сохранить видео…")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onChange(input.filter { it in '0'..'9' }) },
        label = { Text(label) },
        modifier = modifier,
        singleLine = true,
    )
}
