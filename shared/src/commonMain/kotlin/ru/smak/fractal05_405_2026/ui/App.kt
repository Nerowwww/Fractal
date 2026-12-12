package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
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
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel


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


                Canvas(
                    Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .background(Color.White)
                        .onSizeChanged { viewModel.onCanvasSizeChange(it) }
                ) {
                    with(painter) {
                        drawScope = this@Canvas
                        paint(viewModel.plane)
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
    }
}