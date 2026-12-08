package ru.smak.fractal05_405_2026.files

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Mandelbrot
import ru.smak.fractal05_405_2026.domain.Plane
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel

class FractalFileTest {
    private fun withFile(action: (java.io.File) -> Unit) {
        val file = Files.createTempFile("fractal-test-", ".frac").toFile()
        try { action(file) } finally { file.delete() }
    }

    @Test
    fun restoresExactCoordinatesAndRenderingParameters() = withFile { file ->
        val saved = FractalDocument(
            Plane(-0.743643887037151, -0.743643887037149, 0.131825904205329, 0.131825904205331),
            1200, 9.0,
        )
        FractalFile.save(file, saved)
        assertEquals(saved, FractalFile.load(file))
    }

    @Test
    fun rejectsInvalidBoundsAndNonFiniteNumbers() = withFile { file ->
        for (plane in listOf(Plane(1.0, -2.0, -1.0, 1.0), Plane(Double.NaN, 1.0, -1.0, 1.0))) {
            assertFailsWith<IllegalArgumentException> {
                FractalFile.save(file, FractalDocument(plane, 200, 4.0))
            }
        }
        FractalFile.save(file, FractalDocument(Plane(-2.0, 1.0, -1.0, 1.0), 200, 4.0))
        file.writeText(file.readText().replace("xMin=-2.0", "xMin=NaN"))
        assertFailsWith<IllegalArgumentException> { FractalFile.load(file) }
    }

    @Test
    fun rejectsUnsupportedAndIncompleteFiles() = withFile { file ->
        file.writeText("format=mandelbrot-frac\nversion=2\n")
        assertFailsWith<IllegalArgumentException> { FractalFile.load(file) }
        file.writeText("format=mandelbrot-frac\nversion=1\n")
        assertFailsWith<IllegalArgumentException> { FractalFile.load(file) }
    }

    @Test
    fun restoredFractalHasSamePixelsAndCanBeZoomed() = withFile { file ->
        val saved = FractalDocument(Plane(-1.5, 0.5, -0.75, 0.75), 350, 9.0)
        FractalFile.save(file, saved)
        val loaded = FractalFile.load(file)
        val model = MainViewModel()
        model.onCanvasSizeChange(IntSize(32, 24))
        model.showSelection = true
        model.addSelectionPoint(Offset(1f, 1f))
        model.restoreFractal(loaded.plane, loaded.nMax, loaded.rSquared)

        assertEquals(saved.plane.copy(width = 32, height = 24), model.plane)
        assertFalse(model.showSelection)
        assertFalse(model.selectionRect.isDefined)
        val expected = FractalRenderer(Mandelbrot(saved.nMax, saved.rSquared))
            .render(saved.plane.copy(width = 32, height = 24))
        val actual = FractalRenderer(Mandelbrot(model.nMax, model.rSquared)).render(model.plane)
        assertContentEquals(expected, actual)

        model.addSelectionPoint(Offset(8f, 6f))
        model.addSelectionPoint(Offset(24f, 18f))
        model.clearSelection()
        assertTrue(model.plane.xMax - model.plane.xMin < saved.plane.xMax - saved.plane.xMin)
        assertTrue(model.plane.yMax - model.plane.yMin < saved.plane.yMax - saved.plane.yMin)
    }
}
