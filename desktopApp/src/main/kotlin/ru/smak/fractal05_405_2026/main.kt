package ru.smak.fractal05_405_2026
import ru.smak.fractal05_405_2026.ui.FractalMenuBar
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.application.FractalImageSaver
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.math.Mandelbrot
import ru.smak.fractal05_405_2026.storage.JvmImageExporter
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.dialogs.SwingFractalFileDialogs
import ru.smak.fractal05_405_2026.ui.dialogs.SwingImageExportDialogs
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import ru.smak.fractal05_405_2026.ui.JuliaWindow
import androidx.compose.ui.input.key.Key

fun main() = application {
    val nMax = 200
    val rSquared = 4.0
    val viewModel = remember { MainViewModel(nMax) }

    Window(
        onCloseRequest = ::exitApplication,
        title = "Fractal05-405-2026 | N_max = ${viewModel.currentNMax}",
        onPreviewKeyEvent = { keyEvent ->
            if (keyEvent.type == KeyEventType.KeyDown &&
                keyEvent.isCtrlPressed &&
                keyEvent.key == Key.Z
            ) {
                viewModel.undo()
                true
            } else {
                false
            }
        }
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

        val scope = rememberCoroutineScope()
        val imageDialogs = remember(window) { SwingImageExportDialogs(window) }
        val exporter = remember { JvmImageExporter() }

        App(
            viewModel = viewModel,
            fileViewModel = fileViewModel,
            painter = painter,
            onSaveImage = {
                FractalImageSaver.saveFractal(
                    plane = viewModel.plane,
                    renderer = renderer,
                    scope = scope,
                    dialogs = imageDialogs,
                    exporter = exporter,
                    nMax = viewModel.currentNMax,
                )
            },
        )
    }
    viewModel.juliaPoint?.let { c ->
        JuliaWindow(viewModel, c, nMax, viewModel.currentFormulaType, viewModel.currentColorType)
    }
}

