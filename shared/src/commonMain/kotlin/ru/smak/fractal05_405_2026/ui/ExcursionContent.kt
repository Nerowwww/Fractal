package ru.smak.fractal05_405_2026.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ru.smak.fractal05_405_2026.ui.viewmodels.ExcursionViewModel

@Composable
fun ExcursionContent(
    viewModel: ExcursionViewModel,
    onAddCurrentView: () -> Unit,
    onUpdateSelectedView: () -> Unit,
    onStartExport: () -> Unit,
) {
    MaterialTheme {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Text(
                "Ключевые кадры",
                style = MaterialTheme.typography.titleLarge,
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

                viewModel.keyframes.forEachIndexed { index, item ->
                    val isSelected = index == viewModel.selectedIndex
                    val view = item.view

                    ElevatedCard(
                        onClick = { viewModel.select(index) },
                        enabled = !viewModel.isRunning,
                        colors = if (isSelected) {
                            CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            )
                        } else {
                            CardDefaults.elevatedCardColors()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(if (isSelected) "▶ Кадр ${index + 1}" else "Кадр ${index + 1}")
                                Text("X: ${view.xMin} … ${view.xMax}")
                                Text("Y: ${view.yMin} … ${view.yMax}")
                            }

                            Row {
                                IconButton(
                                    enabled = !viewModel.isRunning && index > 0,
                                    onClick = { viewModel.move(index, -1) },
                                ) { Text("↑") }

                                IconButton(
                                    enabled = !viewModel.isRunning && index < viewModel.keyframes.lastIndex,
                                    onClick = { viewModel.move(index, 1) },
                                ) { Text("↓") }

                                IconButton(
                                    enabled = !viewModel.isRunning,
                                    onClick = { viewModel.remove(index) },
                                ) { Text("×") }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = !viewModel.isRunning,
                    onClick = onAddCurrentView,
                ) {
                    Text("Добавить текущий вид")
                }

                OutlinedButton(
                    enabled = viewModel.hasSelection && !viewModel.isRunning,
                    onClick = onUpdateSelectedView,
                ) {
                    Text("Обновить выбранный")
                }

                OutlinedButton(
                    enabled = viewModel.keyframes.isNotEmpty() && !viewModel.isRunning,
                    onClick = { viewModel.clear() }
                ) {
                    Text("Очистить")
                }
            }

            HorizontalDivider()

            Text(
                "Настройки видео",
                style = MaterialTheme.typography.titleLarge,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    "Длительность, сек",
                    viewModel.durationText,
                    !viewModel.isRunning,
                    Modifier.weight(1f),
                    viewModel::onDurationChange,
                )

                NumberField(
                    "FPS",
                    viewModel.fpsText,
                    !viewModel.isRunning,
                    Modifier.weight(1f),
                    viewModel::onFpsChange,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    "Ширина",
                    viewModel.widthText,
                    !viewModel.isRunning,
                    Modifier.weight(1f),
                    viewModel::onWidthChange,
                )

                NumberField(
                    "Высота",
                    viewModel.heightText,
                    !viewModel.isRunning,
                    Modifier.weight(1f),
                    viewModel::onHeightChange,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = viewModel.canStart,
                    onClick = onStartExport,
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
                "${(viewModel.progress * 100).toInt()}% — ${viewModel.status}",
            )

            val errorMessage = viewModel.error ?: viewModel.validationError
            if (errorMessage != null) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }

            Text(
                "Формат: MP4. Ширина и высота должны быть чётными.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
        ),
        modifier = modifier,
    )
}
