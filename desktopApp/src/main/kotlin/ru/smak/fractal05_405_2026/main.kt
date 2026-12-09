package ru.smak.fractal05_405_2026

import androidx.compose.runtime.remember
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import ru.smak.fractal05_405_2026.domain.AlgebraicFractal
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Julia
import ru.smak.fractal05_405_2026.domain.Mandelbrot
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.JuliaContent
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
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
        val rSquared = 4.0
        //val fractal: AlgebraicFractal = remember { Mandelbrot(nMax, rSquared) }
        val painter = remember(viewModel.currentNMax) {
            ComposableFractalPainter(FractalRenderer(Mandelbrot(viewModel.currentNMax, rSquared)))
        }

        MenuBar {
            Menu("Фрактал") {
                CheckboxItem(
                    text = "Динамическое число итераций",
                    checked = viewModel.isDynamicIterationsEnabled,
                    onCheckedChange = { viewModel.setDynamicIterations(it) },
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
