package ru.smak.fractal05_405_2026

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.application.excursion.FrameGeneratorImpl
import ru.smak.fractal05_405_2026.application.excursion.JCodecVideoEncoder
import ru.smak.fractal05_405_2026.domain.math.DynamicIterationsCalculator
import ru.smak.fractal05_405_2026.application.FractalImageSaver
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.application.storage.FractalFile
import ru.smak.fractal05_405_2026.domain.math.Mandelbrot
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import ru.smak.fractal05_405_2026.storage.JvmImageExporter
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.ExcursionWindow
import ru.smak.fractal05_405_2026.ui.FractalMenuBar
import ru.smak.fractal05_405_2026.ui.JuliaWindow
import ru.smak.fractal05_405_2026.ui.dialogs.SwingFractalFileDialogs
import ru.smak.fractal05_405_2026.ui.dialogs.SwingVideoExportDialogs
import ru.smak.fractal05_405_2026.ui.dialogs.SwingImageExportDialogs
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.ExcursionViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import java.awt.image.BufferedImage
import java.awt.image.DataBufferInt
import ru.smak.fractal05_405_2026.ui.JuliaWindow
import androidx.compose.ui.input.key.Key

fun main() = application {
    val nMax = 200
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
        val frameGenerator = remember { FrameGeneratorImpl() }

        // ViewModel новой экскурсии
        val excursionViewModel = remember(window) {
            ExcursionViewModel(
                frameGenerator = frameGenerator,
                encoder = JCodecVideoEncoder(),
                dialogs = SwingVideoExportDialogs(window),
            )
        }

        DisposableEffect(excursionViewModel) {
            onDispose { excursionViewModel.dispose() }
        }

        val createExcursionRenderer: () -> (Plane) -> BufferedImage = {
            val exportConfig = viewModel.currentRenderConfig
            val baseLimit = viewModel.baseNMax
            val useDynamicLimit = viewModel.isDynamicIterationsEnabled
            val exportRenderer = FractalRenderer(
                Mandelbrot(exportConfig.nMax, exportConfig.fractalType.formula, exportConfig.rSquared),
                exportConfig.colorScheme.colorFunction,
            )
            val iterationsCalculator = DynamicIterationsCalculator(
                baseNMax = baseLimit,
                maxNMax = maxOf(4000, baseLimit),
            )
            val renderFrame: (Plane) -> BufferedImage = { framePlane ->
                val frameNMax = if (useDynamicLimit) {
                    iterationsCalculator.calculate(framePlane)
                } else {
                    baseLimit
                }
                val pixels = exportRenderer.render(framePlane, frameNMax)
                BufferedImage(framePlane.width, framePlane.height, BufferedImage.TYPE_INT_RGB).apply {
                    val destination = (raster.dataBuffer as DataBufferInt).data
                    System.arraycopy(pixels, 0, destination, 0, pixels.size)
                }
            }
            renderFrame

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


    val juliaPoint = viewModel.juliaPoint
    if (juliaPoint != null) {
        JuliaWindow(
            juliaPoint,
            mainConfig = viewModel.currentRenderConfig,
            baseNMax = viewModel.baseNMax,
            dynamicIterations = viewModel.isDynamicIterationsEnabled,
            onClose = viewModel::closeJulia,
        )
    }
}
