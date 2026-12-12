package ru.smak.fractal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.rememberWindowState
import ru.smak.fractal05_405_2026.domain.model.ViewRect
import ru.smak.fractal05_405_2026.ui.components.KeyframeList
import ru.smak.fractal05_405_2026.ui.viewmodels.ExcursionViewModel
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
fun ExcursionWindow(
    viewModel: ExcursionViewModel,
    currentView: ViewRect,
    onClose: () -> Unit
) {
    var selected by remember { mutableIntStateOf(-1) }

    Window(
        onCloseRequest = onClose,
        title = "Экскурсия по фракталу",
        state = rememberWindowState(width = 620.dp, height = 640.dp)
    ) {
        MaterialTheme {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Ключевые кадры", style = MaterialTheme.typography.titleLarge)

                // ── верх: список, тянется и скроллится ──
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeyframeList(
                        items = viewModel.keyframes,
                        onRemove = {
                            viewModel.remove(it)
                            if (selected == it) selected = -1
                            else if (selected > it) selected--
                        },
                        onMoveUp = {
                            viewModel.move(it, -1)
                            if (selected == it) selected--
                            else if (selected == it - 1) selected++
                        },
                        onMoveDown = {
                            viewModel.move(it, 1)
                            if (selected == it) selected++
                            else if (selected == it + 1) selected--
                        },
                        onSelect = { selected = it },
                        selected = selected
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            viewModel.add(currentView)
                            selected = viewModel.keyframes.lastIndex
                        }) { Text("Добавить текущий вид") }

                        Button(
                            enabled = selected in viewModel.keyframes.indices,
                            onClick = { viewModel.update(selected, currentView) }
                        ) { Text("Обновить выбранный") }
                    }
                }

                HorizontalDivider()

                // ── низ: настройки, 2×2, не скроллится ──
                Text("Настройки видео", style = MaterialTheme.typography.titleLarge)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingField("Длит. (сек)", viewModel.settings.durationSeconds,
                        Modifier.weight(1f)) { viewModel.updateSettings(duration = it) }
                    SettingField("FPS", viewModel.settings.fps,
                        Modifier.weight(1f)) { viewModel.updateSettings(fps = it) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingField("Ширина", viewModel.settings.width,
                        Modifier.weight(1f)) { viewModel.updateSettings(width = it) }
                    SettingField("Высота", viewModel.settings.height,
                        Modifier.weight(1f)) { viewModel.updateSettings(height = it) }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !viewModel.isRunning,
                        onClick = {
                            val dialog = FileDialog(null as Frame?, "Сохранить видео", FileDialog.SAVE)
                            dialog.file = "fractal-excursion.mp4"
                            dialog.isVisible = true
                            val directory = dialog.directory
                            val fileName = dialog.file
                            if (directory != null && fileName != null) {
                                val name = if (fileName.endsWith(".mp4", true)) fileName else "$fileName.mp4"
                                viewModel.start(File(directory, name).absolutePath)
                            }
                        }
                    ) { Text("Создать видео") }

                    OutlinedButton(
                        enabled = viewModel.isRunning,
                        onClick = viewModel::cancel
                    ) { Text("Остановить") }
                }

                LinearProgressIndicator(
                    progress = { viewModel.progress },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("${(viewModel.progress * 100).toInt()}% — ${viewModel.status}")
                viewModel.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text("Формат: MP4", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun SettingField(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    onValue: (Int) -> Unit
) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            if (input.isEmpty() || input.all { it.isDigit() }) {
                text = input
                input.toIntOrNull()?.let(onValue)
            }
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}