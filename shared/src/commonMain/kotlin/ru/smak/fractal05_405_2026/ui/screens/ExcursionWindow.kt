
package ru.smak.fractal05_405_2026.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.rememberWindowState
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import ru.smak.fractal05_405_2026.ui.viewmodels.ExcursionViewModel
import java.awt.image.BufferedImage

@Composable
fun ExcursionWindow(
    viewModel: ExcursionViewModel,
    currentView: ViewRect,
    renderFrame: (Plane) -> BufferedImage,
    onClose: () -> Unit,
) {
    var selected by remember { mutableIntStateOf(-1) }

    Window(
        onCloseRequest = onClose,
        title = "Экскурсия по фракталу",
        state = rememberWindowState(width = 650.dp, height = 700.dp),
    ) {
        MaterialTheme {
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(
                    "Ключевые кадры",
                    style = MaterialTheme.typography.titleLarge
                )

                Column(
                    Modifier.weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (viewModel.keyframes.isEmpty()) {
                        Text("Добавьте текущий вид фрактала.")
                    }

                    viewModel.keyframes.forEachIndexed { index, view ->
                        ElevatedCard(
                            onClick = { selected = index },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("Кадр ${index + 1}")
                                    Text("X: ${view.xMin} … ${view.xMax}")
                                    Text("Y: ${view.yMin} … ${view.yMax}")
                                }

                                Row {
                                    IconButton(
                                        enabled = index > 0,
                                        onClick = {
                                            viewModel.move(index, -1)
                                            if (selected == index) selected--
                                            else if (selected == index - 1) selected++
                                        },
                                    ) { Text("↑") }

                                    IconButton(
                                        enabled = index < viewModel.keyframes.lastIndex,
                                        onClick = {
                                            viewModel.move(index, 1)
                                            if (selected == index) selected++
                                            else if (selected == index + 1) selected--
                                        },
                                    ) { Text("↓") }

                                    IconButton(
                                        onClick = {
                                            viewModel.remove(index)
                                            if (selected == index) selected = -1
                                            else if (selected > index) selected--
                                        },
                                    ) { Text("×") }
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !viewModel.isRunning,
                        onClick = {
                            viewModel.add(currentView)
                            selected = viewModel.keyframes.lastIndex
                        },
                    ) {
                        Text("Добавить текущий вид")
                    }

                    OutlinedButton(
                        enabled = selected in viewModel.keyframes.indices &&
                                !viewModel.isRunning,
                        onClick = {
                            viewModel.update(selected, currentView)
                        },
                    ) {
                        Text("Обновить выбранный")
                    }
                }

                HorizontalDivider()

                Text(
                    "Настройки видео",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField(
                        "Длительность, сек",
                        viewModel.durationSeconds,
                        Modifier.weight(1f),
                    ) {
                        viewModel.updateSettings(duration = it)
                    }

                    NumberField(
                        "FPS",
                        viewModel.fps,
                        Modifier.weight(1f),
                    ) {
                        viewModel.updateSettings(newFps = it)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField(
                        "Ширина",
                        viewModel.width,
                        Modifier.weight(1f),
                    ) {
                        viewModel.updateSettings(newWidth = it)
                    }

                    NumberField(
                        "Высота",
                        viewModel.height,
                        Modifier.weight(1f),
                    ) {
                        viewModel.updateSettings(newHeight = it)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !viewModel.isRunning,
                        onClick = { viewModel.start(renderFrame) },
                    ) {
                        Text("Создать видео")
                    }

                    OutlinedButton(
                        enabled = viewModel.isRunning,
                        onClick = viewModel::cancel,
                    ) {
                        Text("Остановить")
                    }
                }

                LinearProgressIndicator(
                    progress = { viewModel.progress },
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    "${(viewModel.progress * 100).toInt()}% — ${viewModel.status}"
                )

                viewModel.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }

                Text(
                    "Формат: MP4. Ширина и высота должны быть чётными.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun NumberField(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    onValue: (Int) -> Unit,
) {
    var text by remember(value) { mutableStateOf(value.toString()) }

    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            if (input.isEmpty() || input.all(Char::isDigit)) {
                text = input
                input.toIntOrNull()?.let(onValue)
            }
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        modifier = modifier,
    )
}
