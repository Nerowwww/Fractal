package ru.smak.fractal05_405_2026

import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.domain.ColorSchemes
import ru.smak.fractal05_405_2026.domain.FractalFormulas
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Mandelbrot
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel

fun main() = application {
    val nMax = 200
    val viewModel = remember { MainViewModel(nMax) }

    Window(
        onCloseRequest = ::exitApplication,
        title = "Fractal05-405-2026 | N_max = ${viewModel.currentNMax}",
    ) {
        val rSquared = 4.0
        //val fractal: AlgebraicFractal = remember { Mandelbrot(nMax, rSquared) }
        val renderer = FractalRenderer(Mandelbrot(viewModel.currentNMax, viewModel.currentFormulaType.formula, rSquared), viewModel.currentColorType.colorFunction)
        val painter = remember(viewModel.currentNMax) {
            ComposableFractalPainter(renderer)
        }

        MenuBar {
            Menu("Файл") {
                SaveFractalItem(
                    parent = null,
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
}