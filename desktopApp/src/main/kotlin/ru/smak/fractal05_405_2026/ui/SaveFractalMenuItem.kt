package ru.smak.fractal05_405_2026.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.MenuScope
import ru.smak.fractal05_405_2026.application.FractalImageSaver
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.storage.JvmImageExporter
import ru.smak.fractal05_405_2026.ui.dialogs.SwingImageExportDialogs
import java.awt.Component

@Composable
fun MenuScope.SaveFractalItem(
    parent: Component?,
    getPlane: () -> Plane,
    renderer: FractalRenderer,
    getNMax: () -> Int? = { null },
) {
    val scope = rememberCoroutineScope()
    val dialogs = remember(parent) { SwingImageExportDialogs(parent) }
    val exporter = remember { JvmImageExporter() }

    Item(
        text = "Сохранить как...",
        shortcut = KeyShortcut(Key.S, ctrl = true),
        onClick = {
            FractalImageSaver.saveFractal(
                plane = getPlane(),
                renderer = renderer,
                scope = scope,
                dialogs = dialogs,
                exporter = exporter,
                nMax = getNMax(),
            )
        },
    )
}