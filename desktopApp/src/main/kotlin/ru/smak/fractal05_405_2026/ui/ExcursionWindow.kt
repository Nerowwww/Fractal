package ru.smak.fractal05_405_2026.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.rememberWindowState
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.domain.plane.ViewRect
import ru.smak.fractal05_405_2026.ui.screens.ExcursionContent
import ru.smak.fractal05_405_2026.ui.viewmodels.ExcursionViewModel
import java.awt.image.BufferedImage
import java.lang.reflect.Modifier


@Composable
fun ExcursionWindow(
    viewModel: ExcursionViewModel,
    currentView: () -> ViewRect,
    createFrameRenderer: () -> (Plane) -> BufferedImage,
    onClose: () -> Unit,
) {
    DisposableEffect(viewModel) {
        onDispose { viewModel.cancel() }
    }

    Window(
        onCloseRequest = {
            viewModel.cancel()
            onClose()
        },
        title = "Экскурсия по фракталу",
        state = rememberWindowState(width = 650.dp, height = 700.dp),
    ) {
        ExcursionContent(
            viewModel = viewModel,
            onAddCurrentView = { viewModel.add(currentView()) },
            onUpdateSelectedView = { viewModel.updateSelected(currentView()) },
            onStartExport = { viewModel.start(createFrameRenderer()) },
        )
    }
}
