package ru.smak.fractal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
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

    var selected by remember {
        mutableIntStateOf(-1)
    }

    Window(
        onCloseRequest = onClose,
        title = "Экскурсия по фракталу",
        state = rememberWindowState(
            width = 620.dp,
            height = 700.dp
        )
    ) {

        MaterialTheme {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    "Ключевые кадры",
                    style = MaterialTheme.typography.titleLarge
                )

                // Список ключевых кадров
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
                    onSelect = {
                        selected = it
                    },
                    selected = selected
                )

                // Добавление и изменение кадров
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Button(
                        onClick = {

                            viewModel.add(currentView)

                            selected = viewModel.keyframes.lastIndex
                        }
                    ) {
                        Text("Добавить текущий вид")
                    }

                    Button(
                        enabled = selected in viewModel.keyframes.indices,
                        onClick = {

                            viewModel.update(
                                selected,
                                currentView
                            )
                        }
                    ) {
                        Text("Обновить выбранный")
                    }
                }

                HorizontalDivider()

                Text(
                    "Настройки видео",
                    style = MaterialTheme.typography.titleLarge
                )

                // Продолжительность
                SettingField(
                    label = "Длительность (сек.)",
                    value = viewModel.settings.durationSeconds
                ) {
                    viewModel.updateSettings(duration = it)
                }

                // FPS
                SettingField(
                    label = "FPS",
                    value = viewModel.settings.fps
                ) {
                    viewModel.updateSettings(fps = it)
                }

                // Ширина
                SettingField(
                    label = "Ширина видео",
                    value = viewModel.settings.width
                ) {
                    viewModel.updateSettings(width = it)
                }

                // Высота
                SettingField(
                    label = "Высота видео",
                    value = viewModel.settings.height
                ) {
                    viewModel.updateSettings(height = it)
                }

                // Запуск и остановка
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Button(
                        enabled = !viewModel.isRunning,
                        onClick = {

                            val dialog = FileDialog(
                                null as Frame?,
                                "Сохранить видео",
                                FileDialog.SAVE
                            )

                            dialog.file = "fractal-excursion.mp4"
                            dialog.isVisible = true

                            val directory = dialog.directory
                            val fileName = dialog.file

                            if (directory != null && fileName != null) {

                                val name = if (
                                    fileName.endsWith(
                                        ".mp4",
                                        ignoreCase = true
                                    )
                                ) {
                                    fileName
                                } else {
                                    "$fileName.mp4"
                                }

                                val path = File(
                                    directory,
                                    name
                                ).absolutePath

                                viewModel.start(path)
                            }
                        }
                    ) {
                        Text("Создать видео")
                    }

                    OutlinedButton(
                        enabled = viewModel.isRunning,
                        onClick = viewModel::cancel
                    ) {
                        Text("Остановить")
                    }
                }

                // Прогресс генерации
                LinearProgressIndicator(
                    progress = { viewModel.progress },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "${(viewModel.progress * 100).toInt()}% — ${viewModel.status}"
                )

                // Отображение ошибок
                viewModel.error?.let {

                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Text(
                    "Формат выходного файла: MP4",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// Поле ввода числовых параметров
@Composable
private fun SettingField(
    label: String,
    value: Int,
    onValue: (Int) -> Unit
) {

    var text by remember(value) {
        mutableStateOf(value.toString())
    }

    OutlinedTextField(
        value = text,

        onValueChange = { input ->

            if (
                input.isEmpty() ||
                input.all { it.isDigit() }
            ) {

                text = input

                input.toIntOrNull()?.let {
                    onValue(it)
                }
            }
        },

        label = {
            Text(label)
        },

        singleLine = true,

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),

        modifier = Modifier.fillMaxWidth()
    )
}