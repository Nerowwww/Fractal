package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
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

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App(
    viewModel: MainViewModel,
    painter: ComposableFractalPainter,
) {
    MaterialTheme {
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
                    val pos = event.changes.first().position
                    if (!event.buttons.isSecondaryPressed) {
                        viewModel.endPan()
                    }
                    if (viewModel.showSelection && !event.buttons.isPrimaryPressed) {
                        viewModel.showSelection = false
                        viewModel.finishSelection()
                        if (viewModel.selectionRect.isDefined) {
                            viewModel.clearSelection()
                        } else {
                            viewModel.clearSelection()
                            viewModel.openJulia(pos)
                        }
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
    }
}