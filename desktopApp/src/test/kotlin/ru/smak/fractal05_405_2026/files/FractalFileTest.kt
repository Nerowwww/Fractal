package ru.smak.fractal05_405_2026.files

import java.io.File
import java.nio.file.Files
import kotlin.test.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import ru.smak.fractal05_405_2026.application.storage.FractalDocument
import ru.smak.fractal05_405_2026.application.storage.FractalFile
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.color.ColorSchemeType
import ru.smak.fractal05_405_2026.domain.math.FractalType
import ru.smak.fractal05_405_2026.domain.math.Mandelbrot
import ru.smak.fractal05_405_2026.domain.model.RenderConfig
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.ui.dialogs.FractalFileDialogs
import ru.smak.fractal05_405_2026.ui.viewmodels.FractalFileViewModel
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel

class FractalFileTest {
    private fun withFile(action: (File) -> Unit) {
        val file = Files.createTempFile("fractal-test-", ".frac").toFile()
        try { action(file) } finally { file.delete() }
    }

    private fun pixels(document: FractalDocument): IntArray = with(document.config) {
        FractalRenderer(Mandelbrot(nMax, fractalType.formula, rSquared), colorScheme.colorFunction)
            .render(document.plane.copy(width = 32, height = 24), nMax)
    }

    @Test
    fun restoresExactCoordinatesAndRenderingParameters() = withFile { file ->
        val saved = FractalDocument(
            Plane(-0.743643887037151, -0.743643887037149, 0.131825904205329, 0.131825904205331),
            RenderConfig(1200, 9.0, FractalType.CUBE, ColorSchemeType.OCEAN),
            baseNMax = 350, dynamicIterations = true,
        )
        FractalFile.save(file.absolutePath, saved)
        assertEquals(saved, FractalFile.load(file.absolutePath))
    }

    @Test
    fun everyFormulaAndColorSchemeRestoresSamePixelsThroughViewModel() = withFile { file ->
        for (formula in FractalType.entries) for (color in ColorSchemeType.entries) {
            val source = MainViewModel()
            source.restoreFractal(Plane(-1.5, 0.5, -0.75, 0.75), RenderConfig(350, 9.0, formula, color), 200, true)
            val dialogs = TestDialogs().apply { saveFile = file }
            FractalFileViewModel(source, dialogs, FractalFile).saveFractal()
            assertTrue(dialogs.errors.isEmpty())

            val target = MainViewModel()
            target.onCanvasSizeChange(IntSize(32, 24))
            target.showSelection = true
            target.addSelectionPoint(Offset(1f, 1f))
            dialogs.openFile = file
            FractalFileViewModel(target, dialogs, FractalFile).openFractal()
            assertTrue(dialogs.errors.isEmpty())
            assertEquals(source.currentRenderConfig, target.currentRenderConfig)
            assertEquals(source.isDynamicIterationsEnabled, target.isDynamicIterationsEnabled)
            assertEquals(source.baseNMax, target.baseNMax)
            assertFalse(target.showSelection)
            assertFalse(target.selectionRect.isDefined)
            val original = FractalDocument(source.plane, source.currentRenderConfig)
            val restored = FractalDocument(target.plane, target.currentRenderConfig)
            assertContentEquals(pixels(original), pixels(restored), "$formula / $color")

            val width = target.plane.xMax - target.plane.xMin
            target.startPan(Offset(0f, 0f))
            target.pan(Offset(2f, 2f))
            target.endPan()
            assertNotEquals(restored.plane.xMin, target.plane.xMin)
            target.addSelectionPoint(Offset(8f, 6f))
            target.addSelectionPoint(Offset(24f, 18f))
            target.clearSelection()
            assertTrue(target.plane.xMax - target.plane.xMin < width)
            assertEquals(formula, target.currentFormulaType)
            assertEquals(color, target.currentColorType)
        }
    }

    @Test
    fun formulaAndPaletteReallyChangeTheRenderedImage() {
        val original = FractalDocument(Plane(-1.5, 0.5, -0.75, 0.75), RenderConfig(200))
        val cube = original.copy(config = original.config.copy(fractalType = FractalType.CUBE))
        val ocean = original.copy(config = original.config.copy(colorScheme = ColorSchemeType.OCEAN))
        assertFalse(pixels(original).contentEquals(pixels(cube)))
        assertFalse(pixels(original).contentEquals(pixels(ocean)))
    }

    @Test
    fun rejectsInvalidBoundsAndNonFiniteNumbers() = withFile { file ->
        for (plane in listOf(Plane(1.0, -2.0, -1.0, 1.0), Plane(Double.NaN, 1.0, -1.0, 1.0))) {
            assertFailsWith<IllegalArgumentException> {
                FractalFile.save(file.absolutePath, FractalDocument(plane, RenderConfig(200)))
            }
        }
        FractalFile.save(file.absolutePath, FractalDocument(Plane(-2.0, 1.0, -1.0, 1.0), RenderConfig(200)))
        file.writeText(file.readText().replace("xMin=-2.0", "xMin=NaN"))
        assertFailsWith<IllegalArgumentException> { FractalFile.load(file.absolutePath) }
    }

    @Test
    fun rejectsUnsupportedAndIncompleteFiles() = withFile { file ->
        file.writeText("format=mandelbrot-frac\nversion=3\n")
        assertFailsWith<IllegalArgumentException> { FractalFile.load(file.absolutePath) }
        file.writeText("format=mandelbrot-frac\nversion=2\n")
        assertFailsWith<IllegalArgumentException> { FractalFile.load(file.absolutePath) }
    }

    @Test
    fun opensLegacyFilesWithOriginalFormulaAndColors() = withFile { file ->
        file.writeText("""
            format=mandelbrot-frac
            version=1
            xMin=-2.0
            xMax=1.0
            yMin=-1.0
            yMax=1.0
            nMax=450
            rSquared=9.0
        """.trimIndent())
        val saved = FractalFile.load(file.absolutePath)
        assertEquals(RenderConfig(450, 9.0, FractalType.SQUARE, ColorSchemeType.ORIGINAL), saved.config)
        assertEquals(450, saved.baseNMax)
        assertFalse(saved.dynamicIterations)
    }

    @Test
    fun unknownOrMissingFormulaAndColorsDoNotChangeCurrentView() = withFile { file ->
        val model = MainViewModel()
        model.currentFormulaType = FractalType.FOURTH
        model.currentColorType = ColorSchemeType.FIRE
        val before = model.currentRenderConfig
        val plane = model.plane.copy()
        FractalFile.save(file.absolutePath, FractalDocument(plane, before))
        val valid = file.readText()
        for (key in listOf("fractalType", "colorScheme")) {
            for (badText in listOf(
                valid.replace(Regex("(?m)^$key=.*$"), "$key=UNKNOWN"),
                valid.replace(Regex("(?m)^$key=.*$"), ""),
            )) {
                file.writeText(badText)
                val dialogs = TestDialogs().apply { openFile = file }
                FractalFileViewModel(model, dialogs, FractalFile).openFractal()
                assertEquals(1, dialogs.errors.size)
                assertEquals(before, model.currentRenderConfig)
                assertEquals(plane, model.plane)
            }
        }
    }

    @Test
    fun cancelAndOverwriteRefusalPreserveStateAndFile() = withFile { file ->
        val model = MainViewModel()
        val before = model.currentRenderConfig
        val dialogs = TestDialogs()
        val actions = FractalFileViewModel(model, dialogs, FractalFile)
        actions.openFractal()
        actions.saveFractal()
        assertEquals(before, model.currentRenderConfig)
        file.writeText("original")
        dialogs.saveFile = file
        dialogs.overwrite = false
        actions.saveFractal()
        assertEquals("original", file.readText())
        assertTrue(dialogs.errors.isEmpty())
    }

    @Test
    fun saveAddsFracExtensionBeforeCheckingOverwrite() {
        val folder = Files.createTempDirectory("fractal-name-").toFile()
        try {
            val file = File(folder, "example.frac")
            file.writeText("original")
            val dialogs = TestDialogs().apply {
                saveFile = File(folder, "example")
                overwrite = false
            }
            val actions = FractalFileViewModel(MainViewModel(), dialogs, FractalFile)
            actions.saveFractal()
            assertEquals(file, dialogs.confirmedFile)
            assertEquals("original", file.readText())
            dialogs.overwrite = true
            actions.saveFractal()
            assertEquals(FractalType.SQUARE, FractalFile.load(file.absolutePath).config.fractalType)
        } finally { folder.deleteRecursively() }
    }

    @Test
    fun switchingIterationModeAndZoomAfterLoadingResumesDynamicCalculation() {
        val model = MainViewModel()
        model.onCanvasSizeChange(IntSize(32, 24))
        model.restoreFractal(Plane(-0.75, -0.7, 0.1, 0.15), RenderConfig(1000), 350, true)
        assertEquals(1000, model.currentNMax)
        model.setDynamicIterations(false)
        assertEquals(350, model.currentNMax)
        model.setDynamicIterations(true)
        assertTrue(model.currentNMax > 350)
    }

    private class TestDialogs : FractalFileDialogs {
        var openFile: File? = null
        var saveFile: File? = null
        var overwrite = true
        var confirmedFile: File? = null
        val errors = mutableListOf<String>()
        override fun chooseOpenFile() = openFile
        override fun chooseSaveFile() = saveFile
        override fun confirmOverwrite(file: File): Boolean { confirmedFile = file; return overwrite }
        override fun showError(message: String) { errors += message }
    }
}
