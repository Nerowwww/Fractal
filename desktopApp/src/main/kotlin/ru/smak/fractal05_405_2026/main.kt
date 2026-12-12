package ru.smak.fractal05_405_2026
//import ru.smak.fractal05_405_2026.ui.FractalMenuBar
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.ui.window.Window
//import androidx.compose.ui.window.application
//import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
//import ru.smak.fractal05_405_2026.domain.math.Mandelbrot
//import ru.smak.fractal05_405_2026.ui.App
//import ru.smak.fractal05_405_2026.ui.dialogs.SwingFractalFileDialogs
//import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
//import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
//import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
//
//fun main() = application {
//    val nMax = 200
//    val viewModel = remember { MainViewModel(nMax) }
//
//    Window(
//        onCloseRequest = ::exitApplication,
//        title = "Fractal05-405-2026 | N_max = ${viewModel.currentNMax}",
//    ) {
//        val config = viewModel.currentRenderConfig
//        val renderer = remember(config) {
//            FractalRenderer(
//                Mandelbrot(config.nMax, config.fractalType.formula, config.rSquared),
//                config.colorScheme.colorFunction,
//            )
//        }
//        val painter = remember(renderer) { ComposableFractalPainter(renderer) }
//        val fileViewModel = remember(viewModel, window) {
//            FractalFileViewModel(viewModel, SwingFractalFileDialogs(window))
//        }
//        val scope = rememberCoroutineScope()
//        val imageDialogs = remember(window) { SwingImageExportDialogs(window) }
//        val exporter = remember { JvmImageExporter() }
//
//        App(
//            viewModel = viewModel,
//            fileViewModel = fileViewModel,
//            painter = painter,
//            onSaveImage = {
//                FractalImageSaver.saveFractal(
//                    plane = viewModel.plane,
//                    renderer = renderer,
//                    scope = scope,
//                    dialogs = imageDialogs,
//                    exporter = exporter,
//                    nMax = viewModel.currentNMax,
//                )
//            },
//        )
//    }
//}


import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
            FractalFileViewModel(viewModel, SwingFractalFileDialogs(window))
        }

        // для сохранения изображения (то же, что делал SaveFractalItem)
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
}
//        MenuBar {
//            Menu("Файл") {
//                Item("Открыть…", onClick = fileViewModel::openFractal)
//                Item("Сохранить…", onClick = fileViewModel::saveFractal)
//                Separator()
//                SaveFractalItem(
//                    parent = window,
//                    getPlane = { viewModel.plane },
//                    renderer = renderer,
//                    getNMax = { viewModel.currentNMax },
//                )
//            }
//
//            Menu("Фрактал") {
//                CheckboxItem(
//                    text = "Динамическое число итераций",
//                    checked = viewModel.isDynamicIterationsEnabled,
//                    onCheckedChange = { viewModel.setDynamicIterations(it) },
//                )
//                Menu("Формула") {
//                    FractalType.entries.forEach { type ->
//                        CheckboxItem(type.displayName, checked = viewModel.currentFormulaType == type,
//                            onCheckedChange = { viewModel.currentFormulaType = type })
//                    }
//                }
//                Menu("Цветовая схема") {
//                    ColorSchemeType.entries.forEach { type ->
//                        CheckboxItem(type.displayName, checked = viewModel.currentColorType == type,
//                            onCheckedChange = { viewModel.currentColorType = type })
//                    }
//                }
//            }
//
//            Menu("Правка") {
//                Item(
//                    text = "Отменить действие",
//                    onClick = { viewModel.undo() },
//                    shortcut = KeyShortcut(Key.Z, ctrl = true),
//                    enabled = viewModel.canUndo,
//                )
//            }
//
//        }
//        FractalMenuBar(viewModel, fileViewModel, renderer)
//        App(viewModel, painter)
//    }
//}


//fun main() = application {
//    val nMax = 200
//    val viewModel = remember { MainViewModel(nMax) }
//    val scope = rememberCoroutineScope()
//    val imageDialogs = remember { SwingImageExportDialogs(null) }
//    val exporter = remember { JvmImageExporter() }
//
//    Window(
//        onCloseRequest = ::exitApplication,
//        title = "Fractal05-405-2026 | N_max = ${viewModel.currentNMax}",
//    ) {
//        val config = viewModel.currentRenderConfig
//        val renderer = remember(config) {
//            FractalRenderer(
//                Mandelbrot(config.nMax, config.fractalType.formula, config.rSquared),
//                config.colorScheme.colorFunction,
//            )
//        }
//        val painter = remember(renderer) { ComposableFractalPainter(renderer) }
//        val fileViewModel = remember(viewModel, window) {
//            FractalFileViewModel(viewModel, SwingFractalFileDialogs(window))
//        }
//
//        MenuBar {
//            Menu("Файл") {
//                Item("Открыть…", onClick = fileViewModel::openFractal)
//                Item("Сохранить… (.frac)", onClick = fileViewModel::saveFractal)
//                Separator()
//                SaveFractalItem(
//                    parent = window,
//                    getPlane = { viewModel.plane },
//                    renderer = renderer,
//                    getNMax = { viewModel.currentNMax })
//            }
//            Menu("Фрактал") {
//                CheckboxItem(
//                    "Динамическое число итераций",
//                    checked = viewModel.isDynamicIterationsEnabled,
//                    onCheckedChange = viewModel::setDynamicIterations
//                )
//                Menu("Формула") {
//                    FractalType.entries.forEach { type ->
//                        CheckboxItem(
//                            type.displayName, checked = viewModel.currentFormulaType == type,
//                            onCheckedChange = { viewModel.currentFormulaType = type })
//                    }
//                }
//                Menu("Цветовая схема") {
//                    ColorSchemeType.entries.forEach { type ->
//                        CheckboxItem(
//                            type.displayName, checked = viewModel.currentColorType == type,
//                            onCheckedChange = { viewModel.currentColorType = type })
//                    }
//                }
//            }
//            Menu("Правка") {
//                Item(
//                    "Отменить действие", onClick = viewModel::undo,
//                    shortcut = KeyShortcut(Key.Z, ctrl = true),
//                    enabled = viewModel.canUndo
//                )
//            }
//        }
//
//        App(
//            viewModel = viewModel,
//            painter = painter,
//            onSaveImage = {
//                FractalImageSaver.saveFractal(
//                    plane = viewModel.plane,
//                    renderer = renderer,
//                    scope = scope,
//                    dialogs = imageDialogs,
//                    exporter = exporter,
//                    nMax = viewModel.currentNMax,
//                )
//            },
//            onSaveFrac = fileViewModel::saveFractal,
//            onFractalAnimation = viewModel::openFractalAnimation,
//        )
//    }
//}