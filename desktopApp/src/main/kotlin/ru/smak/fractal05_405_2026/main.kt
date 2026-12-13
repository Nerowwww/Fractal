package ru.smak.fractal05_405_2026

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.application.FractalImageSaver
import ru.smak.fractal05_405_2026.application.excursion.FrameGeneratorImpl
import ru.smak.fractal05_405_2026.application.excursion.JCodecVideoEncoder
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.application.storage.FractalFile
import ru.smak.fractal05_405_2026.domain.math.DynamicIterationsCalculator
import ru.smak.fractal05_405_2026.domain.math.Mandelbrot
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import ru.smak.fractal05_405_2026.storage.JvmImageExporter
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.ExcursionWindow
import ru.smak.fractal05_405_2026.ui.FractalMenu
import ru.smak.fractal05_405_2026.ui.JuliaWindow
import ru.smak.fractal05_405_2026.ui.dialogs.SwingFractalFileDialogs
import ru.smak.fractal05_405_2026.ui.dialogs.SwingImageExportDialogs
import ru.smak.fractal05_405_2026.ui.dialogs.SwingVideoExportDialogs
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.ExcursionViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import java.awt.image.BufferedImage
import java.awt.image.DataBufferInt

fun main() = application {
    val nMax = 200
    val viewModel = remember { MainViewModel(nMax) }
    val saveImageAction = remember { arrayOf<() -> Unit>({}) }

    Window(
        onCloseRequest = ::exitApplication,
        title = "Fractal05-405-2026 | N_max = ${viewModel.currentNMax}",
        onPreviewKeyEvent = { keyEvent ->
            if (keyEvent.type == KeyEventType.KeyDown && keyEvent.isCtrlPressed) {
                when (keyEvent.key) {
                    Key.Z -> {
                        viewModel.undo()
                        true
                    }
                    Key.S -> {
                        saveImageAction[0]()
                        true
                    }
                    else -> false
                }
            } else {
                false
            }
        },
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

        val scope = rememberCoroutineScope()
        val imageDialogs = remember(window) { SwingImageExportDialogs(window) }
        val exporter = remember { JvmImageExporter() }

        val saveImage = {
            FractalImageSaver.saveFractal(
                plane = viewModel.plane,
                renderer = renderer,
                scope = scope,
                dialogs = imageDialogs,
                exporter = exporter,
                nMax = viewModel.currentNMax,
            )
        }

        SideEffect {
            saveImageAction[0] = saveImage
        }

        val frameGenerator = remember { FrameGeneratorImpl() }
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

        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(Color.White)
            ) {
                FractalMenu(
                    dynamicIterations = viewModel.isDynamicIterationsEnabled,
                    onDynamicIterationsChange = viewModel::setDynamicIterations,
                    formulaType = viewModel.currentFormulaType,
                    onFormulaChange = { viewModel.currentFormulaType = it },
                    colorType = viewModel.currentColorType,
                    onColorChange = { viewModel.currentColorType = it },
                    canUndo = viewModel.canUndo,
                    onUndo = viewModel::undo,
                    onOpen = fileViewModel::openFractal,
                    onSave = fileViewModel::saveFractal,
                    onSaveImage = saveImage,
                    onFractalAnimation = viewModel::openFractalAnimation,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }
            HorizontalDivider()
            Box(Modifier.weight(1f).fillMaxWidth()) {
                App(viewModel, painter)
            }
        }

        if (viewModel.showExcursionWindow) {
            ExcursionWindow(
                viewModel = excursionViewModel,
                currentView = {
                    val current = viewModel.plane
                    ViewRect(current.xMin, current.xMax, current.yMin, current.yMax)
                },
                createFrameRenderer = createExcursionRenderer,
                onClose = viewModel::closeFractalAnimation,
            )
        }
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