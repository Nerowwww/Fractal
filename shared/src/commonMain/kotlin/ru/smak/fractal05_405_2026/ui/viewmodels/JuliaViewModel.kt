package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.domain.Complex
import ru.smak.fractal05_405_2026.domain.Plane

class JuliaViewModel(
    val c: Complex,
    baseNMax: Int = 200,
) : ViewModel() {

    var nMax: Int by mutableStateOf(baseNMax)

    var plane: Plane by mutableStateOf(
        Plane(-1.5, 1.5, -1.5, 1.5)
    )

    fun onCanvasSizeChange(size: IntSize) {
        if (size.width <= 0 || size.height <= 0) return
        plane = plane.copy(width = size.width, height = size.height)
    }
}
