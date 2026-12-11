package ru.smak.fractal05_405_2026

import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.application.SaveFractalItem
import ru.smak.fractal05_405_2026.domain.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.FractalType
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Julia
import ru.smak.fractal05_405_2026.domain.Mandelbrot
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.JuliaContent
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.SwingFractalFileDialogs
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.JuliaViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel

fun main() = application {
    val nMax = 200
    val rSquared = 4.0
    val viewModel = remember { MainViewModel(nMax) }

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
                    getIterations = { viewModel.currentNMax },
                    getColorScheme = { null },
                    getFractalFunction = { null },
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

    viewModel.juliaPoint?.let { c ->
        val juliaViewModel = remember(c) { JuliaViewModel(c, nMax) }
        val juliaRenderer = remember(c) { FractalRenderer(Julia(c, nMax, rSquared)) }
        val juliaPainter = remember(c) { ComposableFractalPainter(juliaRenderer) }

        Window(
            onCloseRequest = { viewModel.closeJulia() },
            title = "Множество Жюлиа",
        ) {
            JuliaContent(juliaViewModel, juliaPainter)
        }
    }
}
