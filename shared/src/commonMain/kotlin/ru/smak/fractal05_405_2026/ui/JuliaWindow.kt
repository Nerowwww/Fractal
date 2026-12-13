package ru.smak.fractal05_405_2026.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import ru.smak.fractal05_405_2026.domain.math.Complex
import ru.smak.fractal05_405_2026.domain.math.FractalType
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.math.Julia
import ru.smak.fractal05_405_2026.domain.model.RenderConfig
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.JuliaViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel

@Composable
fun JuliaWindow(
    c: Complex,
    config: RenderConfig,
    onClose: () -> Unit,
) {
    val juliaViewModel = remember(c) { JuliaViewModel(c, config.nMax) }
    val juliaRenderer = remember(c, config.fractalType.formula, config.rSquared) {
        FractalRenderer(
            Julia(c, config.nMax, config.fractalType.formula),
            config.colorScheme.colorFunction,
        )
    }
    val juliaPainter = remember(juliaRenderer) { ComposableFractalPainter(juliaRenderer) }

    Window(
        onCloseRequest = onClose,
        title = "Множество Жюлиа",
    ) {
        JuliaContent(juliaViewModel, juliaPainter)
    }
}
