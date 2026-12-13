package ru.smak.fractal05_405_2026.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.smak.fractal05_405_2026.domain.math.Complex
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.math.Julia
import ru.smak.fractal05_405_2026.domain.model.RenderConfig
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.JuliaViewModel

@Composable
fun JuliaWindow(
    c: Complex,
    mainConfig: RenderConfig,
    baseNMax: Int,
    dynamicIterations: Boolean,
    onClose: () -> Unit,
) {
    val juliaViewModel = remember(c) {
        JuliaViewModel(
            c,
            baseNMax = baseNMax,
            initialConfig = mainConfig,
            dynamicIterations = dynamicIterations
        )
    }
    LaunchedEffect(
        mainConfig.fractalType,
        mainConfig.colorScheme,
        mainConfig.rSquared,
        baseNMax,
        dynamicIterations,
    ) {
        juliaViewModel.syncFromMain(
            formulaType = mainConfig.fractalType,
            colorType = mainConfig.colorScheme,
            rSquared = mainConfig.rSquared,
            baseNMax = baseNMax,
            dynamicIterations = dynamicIterations,
        )
    }
    val juliaConfig = juliaViewModel.currentRenderConfig
    val juliaRenderer = remember(c, juliaConfig) {
        FractalRenderer(
            Julia(c, juliaConfig.nMax, juliaConfig.fractalType.formula, juliaConfig.rSquared),
            juliaConfig.colorScheme.colorFunction,
        )
    }
    val juliaPainter = remember(juliaRenderer) { ComposableFractalPainter(juliaRenderer) }
    val sign = if (c.im >= 0) "+" else "-"
    val title = "Множество Жюлиа(с = ${"%.2f".format(c.re)} ${sign} ${"%.2f".format(c.im)}i) | N_max = ${juliaConfig.nMax}}"
    Window(
        onCloseRequest = onClose,
        title = title,
    ) {
        MenuBar {
            Menu("Правка") {
                Item(
                    text = "Отменить действие",
                    onClick = juliaViewModel::undo,
                    shortcut = KeyShortcut(Key.Z, ctrl = true),
                    enabled = juliaViewModel.canUndo,
                )
            }
        }
        App(juliaViewModel, juliaPainter)
    }
}
