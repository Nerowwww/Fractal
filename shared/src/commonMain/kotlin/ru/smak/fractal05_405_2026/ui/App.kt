package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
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
) {
    MaterialTheme {
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxWidth()
//                    .height(48.dp)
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
                    onSaveImage = onSaveImage,
                    onFractalAnimation = viewModel::openFractalAnimation,
                    modifier = Modifier.align(Alignment.TopStart),
                )
            }
            HorizontalDivider()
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
                }
            }
        }
    }
}