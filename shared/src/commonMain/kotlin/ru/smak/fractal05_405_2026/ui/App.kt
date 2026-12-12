package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import ru.smak.fractal05_405_2026.domain.model.RenderConfig
import ru.smak.fractal05_405_2026.application.FractalImageSaver
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App(
    viewModel: MainViewModel,
    fileViewModel: FractalFileViewModel,
    painter: ComposableFractalPainter,
    onSaveImage: () -> Unit,
//    onSaveImage: () -> Unit,
//    onSaveFrac: () -> Unit,
//    onFractalAnimation: () -> Unit,
//    renderer: FractalRenderer,
//    fileViewModel: FractalFileViewModel,
) {
//    val scope = rememberCoroutineScope()
//    val dialogs = remember { SwingImageExportDialogs(null) } // или parent
//    val exporter = remember { JvmImageExporter() }
    MaterialTheme {
//        Column(Modifier.fillMaxSize()){

//        FractMenu(
//            dynamicIterations = viewModel.isDynamicIterationsEnabled,
//            onDynamicIterationsChange = viewModel::setDynamicIterations,
//            onSaveImage = FractalImageSaver.saveFractal(
//                plane = getPlane(),
//                renderer = renderer,
//                scope = scope,
//                dialogs = dialogs,
//                exporter = exporter,
//                nMax = getNMax(),
//            )
//                    //viewModel::saveImage,
//            onSaveJson = viewModel::saveJson,
//            onUndo = viewModel::undo,
//            onFractalAnimation = viewModel::openFractalAnimation,
//        )
//            FractMenu(
//                dynamicIterations = viewModel.isDynamicIterationsEnabled,
//                onDynamicIterationsChange = viewModel::setDynamicIterations,
//                onSaveImage = { format ->
//                    FractalImageSaver.saveFractal(
//                        plane = viewModel.plane,
//                        renderer = renderer,
//                        scope = scope,
//                        dialogs = dialogs,
//                        exporter = exporter,
//                        nMax = viewModel.currentNMax,
//                    )
//                },
//                onSaveJson = fileViewModel::saveFractal,   // ← .frac
//                onUndo = viewModel::undo,
//                onFractalAnimation = viewModel::openFractalAnimation,
//            )
//        FractMenu(
//            dynamicIterations = viewModel.isDynamicIterationsEnabled,
//            onDynamicIterationsChange = viewModel::setDynamicIterations,
//            onSaveImage = onSaveImage,
//            onSaveFrac = onSaveFrac,
//            onUndo = viewModel::undo,
//            canUndo = viewModel.canUndo,
//            onFractalAnimation = onFractalAnimation,
//        )
        Box(Modifier.fillMaxSize()) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .background(Color.White)
                    .onSizeChanged { viewModel.onCanvasSizeChange(it) }
            ) {
                with(painter) {
                    drawScope = this@Canvas
                    paint(viewModel.plane, viewModel.currentRenderConfig)
                }
            }
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .onPointerEvent(PointerEventType.Press) { event ->
                        val pos = event.changes.first().position
                        if (event.buttons.isSecondaryPressed) {
                            viewModel.startPan(pos)
                        } else if (event.buttons.isPrimaryPressed) {
                            viewModel.showSelection = true
                            viewModel.startSelection(pos)
                        }
                    }
                    .onPointerEvent(PointerEventType.Move) { event ->
                        val pos = event.changes.first().position
                        when {
                            event.buttons.isSecondaryPressed -> viewModel.pan(pos)
                            viewModel.showSelection -> viewModel.addSelectionPoint(pos)
                        }
                    }
                    .onPointerEvent(PointerEventType.Release) { event ->
                        if (!event.buttons.isSecondaryPressed) {
                            viewModel.endPan()
                        }
                        if (viewModel.showSelection && !event.buttons.isPrimaryPressed) {
                            viewModel.showSelection = false
                            viewModel.finishSelection()
                        }
                    }
                    .onPointerEvent(PointerEventType.Exit) {
                        viewModel.endPan()
                    }
                    .clipToBounds()
            ) {
                if (viewModel.showSelection && viewModel.selectionRect.isDefined) {
                    this.drawRect(
                        Color.Blue,
                        viewModel.selectionRect.topLeft!!,
                        viewModel.selectionRect.size!!,
                        0.4f,
                    )
                }


//            Text(
//                text = "Формула: ${viewModel.currentFormulaType.displayName} | Цвет: ${viewModel.currentColorType.displayName}",
//                modifier = Modifier
//                    .align(Alignment.TopStart) // В левый верхний угол
//                    .padding(16.dp)
//                    .background(Color.White.copy(alpha = 0.8f)) // Полупрозрачный фон для читаемости
//                    .padding(horizontal = 8.dp, vertical = 4.dp),
//                color = Color.Black,
//                fontSize = 16.sp
//            )
            }
            //
            //}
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
                onSaveImage = onSaveImage,
                onFractalAnimation = viewModel::openFractalAnimation,
                modifier = Modifier.align(Alignment.TopStart),
            )
        }
    }

}