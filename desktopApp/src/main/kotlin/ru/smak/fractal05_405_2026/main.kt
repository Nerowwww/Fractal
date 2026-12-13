package ru.smak.fractal05_405_2026

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.application.JCodecVideoEncoder
import ru.smak.fractal05_405_2026.application.excursion.FrameGeneratorImpl
import ru.smak.fractal05_405_2026.ui.SaveFractalItem
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.math.FractalType
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.math.Mandelbrot
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.SaveFractalItem
import ru.smak.fractal05_405_2026.ui.JuliaWindow
import ru.smak.fractal05_405_2026.ui.dialogs.SwingFractalFileDialogs
import ru.smak.fractal05_405_2026.ui.dialogs.SwingVideoExportDialogs
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.screens.ExcursionWindow
import ru.smak.fractal05_405_2026.ui.viewmodels.ExcursionViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import java.awt.image.BufferedImage
import ru.smak.fractal05_405_2026.domain.plane.ViewRect as ExcursionViewRect

fun main() = application {
    val nMax = 200
    val rSquared = 4.0
    var showExcursionWindow by remember {
        mutableStateOf(false)
    }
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

        // ViewModel новой экскурсии
        val excursionViewModel = remember(window) {
            ExcursionViewModel(
                frameGenerator = FrameGeneratorImpl(),
                encoder = JCodecVideoEncoder(),
                dialogs = SwingVideoExportDialogs(window),
            )
        }

        // Адаптер: превращает результат FractalRenderer
        // в BufferedImage, который нужен видеогенератору.
        val renderExcursionFrame: (ru.smak.fractal05_405_2026.domain.plane.Plane) -> BufferedImage =
            { framePlane ->

                val pixels = renderer.render(framePlane)

                BufferedImage(
                    framePlane.width,
                    framePlane.height,
                    BufferedImage.TYPE_INT_RGB,
                ).apply {
                    setRGB(
                        0,
                        0,
                        width,
                        height,
                        pixels,
                        0,
                        width,
                    )
                }
            }


        // Основное окно фрактала
        FractalMenuBar(viewModel, fileViewModel, renderer)
        App(viewModel, painter)

        // Отдельное окно экскурсии
        if (showExcursionWindow) {
            ExcursionWindow(
                viewModel = excursionViewModel,

                // Преобразуем ViewRect из Plane
                // в тип, который использует новая экскурсия.
                currentView =  ExcursionViewRect(
                    xMin = viewModel.plane.xMin,
                    xMax = viewModel.plane.xMax,
                    yMin = viewModel.plane.yMin,
                    yMax = viewModel.plane.yMax,
                ),

                renderFrame = renderExcursionFrame,

                onClose = {
                    showExcursionWindow = false
                },
            )
        }
    }

    val juliaPoint = viewModel.juliaPoint
    if (juliaPoint != null) {
        JuliaWindow(
            c = juliaPoint,
            config = viewModel.currentRenderConfig,
            onClose = viewModel::closeJulia,
        )
    }
}
