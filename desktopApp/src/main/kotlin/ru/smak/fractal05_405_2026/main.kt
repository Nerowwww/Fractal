package ru.smak.fractal05_405_2026
import ru.smak.fractal05_405_2026.ui.FractalMenuBar
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.application.storage.FractalFile
import ru.smak.fractal05_405_2026.domain.math.Mandelbrot
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.dialogs.SwingFractalFileDialogs
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import ru.smak.fractal05_405_2026.ui.JuliaWindow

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
            FractalFileViewModel(viewModel, SwingFractalFileDialogs(window), FractalFile)
        }
        FractalMenuBar(viewModel, fileViewModel, renderer)
        App(viewModel, painter)
    }

    val juliaPoint = viewModel.juliaPoint
    if (juliaPoint != null) {
        JuliaWindow(
            c = juliaPoint,
            mainConfig = viewModel.currentRenderConfig,
            baseNMax = viewModel.baseNMax,
            dynamicIterations = viewModel.isDynamicIterationsEnabled,
            onClose = viewModel::closeJulia,
        )
    }
}
