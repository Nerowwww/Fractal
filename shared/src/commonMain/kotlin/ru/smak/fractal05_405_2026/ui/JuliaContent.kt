package ru.smak.fractal05_405_2026.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import ru.smak.fractal05_405_2026.domain.model.RenderConfig
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.JuliaViewModel

@Composable
fun JuliaContent(
    viewModel: JuliaViewModel,
    painter: ComposableFractalPainter,
) {
    MaterialTheme {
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
                    paint(viewModel.plane, config = RenderConfig(nMax = viewModel.nMax))
                }
            }
            Text(
                text = "c = ${viewModel.c}",
                color = Color.Black,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
