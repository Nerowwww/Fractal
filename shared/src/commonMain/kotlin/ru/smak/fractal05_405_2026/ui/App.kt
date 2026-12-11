package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.smak.fractal05_405_2026.domain.AlgebraicFractal
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.rendering.FractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel
import java.awt.Checkbox

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App(
    viewModel: MainViewModel,
    painter: ComposableFractalPainter,
) {
    MaterialTheme {

//        var dinamicOn by remember { mutableStateOf(false) }
        Column(Modifier.fillMaxSize()) {
            FractMenu(
                dynamicIterations = viewModel.isDynamicIterationsEnabled,
                onDynamicIterationsChange = viewModel::setDynamicIterations,
                onSaveImage = viewModel::saveImage,
                onSaveJson = viewModel::saveJson,
                onUndo = viewModel::undo,
                onFractalAnimation = viewModel::openFractalAnimation,
            )



            Box(Modifier.fillMaxSize()) {


//                Canvas(
//                    Modifier
//                        .fillMaxSize()
//                        .padding(8.dp)
//                        .background(Color.White)
//                        .onSizeChanged { viewModel.onCanvasSizeChange(it) }
//                ) {
//                    with(painter) {
//                        drawScope = this@Canvas
//                        paint(viewModel.plane)
//                    }
//                }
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
                        .onPointerEvent(PointerEventType.Press) {
                            viewModel.showSelection = true
                            viewModel.addSelectionPoint(it.changes.first().position)
                        }
                        .onPointerEvent(PointerEventType.Release) {
                            viewModel.showSelection = false
                            viewModel.clearSelection()
                        }
                        .onPointerEvent(PointerEventType.Move) {
                            if (viewModel.showSelection) {
                                viewModel.addSelectionPoint(it.changes.first().position)
                            }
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

