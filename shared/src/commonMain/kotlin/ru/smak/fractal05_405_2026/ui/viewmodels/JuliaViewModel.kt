package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.domain.math.Complex
import ru.smak.fractal05_405_2026.domain.plane.Plane

class JuliaViewModel(
    val c: Complex,
    baseNMax: Int = 200,
) : ViewModel() {

    var nMax: Int by mutableStateOf(baseNMax)
    private val basePlane = Plane(-1.0, 2.0, -1.0, 1.0)

    var plane: Plane by mutableStateOf(basePlane.copy())

    fun onCanvasSizeChange(size: IntSize) {
        if (size.width <= 0 || size.height <= 0) return
        plane = plane.copy(width = size.width, height = size.height)
        plane = basePlane.recomputePlane(plane.width, plane.height)
    }

}
