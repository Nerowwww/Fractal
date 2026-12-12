package ru.smak.fractal05_405_2026

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.ui.SaveFractalItem
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.math.FractalType
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.math.Mandelbrot
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.dialogs.SwingFractalFileDialogs
import ru.smak.fractal05_405_2026.ui.excursion.ExcursionWindow
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel

fun main() = application {
    val nMax = 200
    val viewModel = remember { MainViewModel(nMax) }

    var showExcursion by remember { mutableStateOf(false) }

    Window(
        onCloseRequest = ::exitApplication,
        title = "Fractal05-405-2026 | N_max = ${viewModel.currentNMax}",
    ) {
        val config = viewModel.currentRenderConfig
        val renderer = remember(config) {
            FractalRenderer(
                Mandelbrot(config.nMax, config.fractalType.formula, config.rSquared),
                config.colorScheme.colorFunction,
            )
        }
        val painter = remember(renderer) { ComposableFractalPainter(renderer) }
        val fileViewModel = remember(viewModel, window) {
            FractalFileViewModel(viewModel, SwingFractalFileDialogs(window))
        }

        MenuBar {
            Menu("Файл") {
                Item("Открыть…", onClick = fileViewModel::openFractal)
                Item("Сохранить…", onClick = fileViewModel::saveFractal)
                Separator()
                SaveFractalItem(
                    parent = window,
                    getPlane = { viewModel.plane },
                    renderer = renderer,
                    getNMax = { viewModel.currentNMax },
                )
            }

            Menu("Фрактал") {
                CheckboxItem(
                    text = "Динамическое число итераций",
                    checked = viewModel.isDynamicIterationsEnabled,
                    onCheckedChange = { viewModel.setDynamicIterations(it) },
                )
                Menu("Формула") {
                    FractalType.entries.forEach { type ->
                        CheckboxItem(type.displayName, checked = viewModel.currentFormulaType == type,
                            onCheckedChange = { viewModel.currentFormulaType = type })
                    }
                }
                Menu("Цветовая схема") {
                    ColorSchemeType.entries.forEach { type ->
                        CheckboxItem(type.displayName, checked = viewModel.currentColorType == type,
                            onCheckedChange = { viewModel.currentColorType = type })
                    }
                }
            }

            Menu("Экскурсия") {
                Item("Настроить экскурсию…", onClick = { showExcursion = true })
            }

            Menu("Правка") {
                Item(
                    text = "Отменить действие",
                    onClick = { viewModel.undo() },
                    shortcut = KeyShortcut(Key.Z, ctrl = true),
                    enabled = viewModel.canUndo,
                )
            }

        }

        App(viewModel, painter)
    }
    ExcursionWindow(
        visible = showExcursion,
        onClose = { showExcursion = false },
        currentPlane = { viewModel.plane },
    )
}
