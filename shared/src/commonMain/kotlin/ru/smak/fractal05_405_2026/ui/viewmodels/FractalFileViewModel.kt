package ru.smak.fractal05_405_2026.ui.viewmodels

import androidx.lifecycle.ViewModel
import ru.smak.fractal05_405_2026.application.storage.FractalDocument
import ru.smak.fractal05_405_2026.application.storage.FractalFileStorage
import ru.smak.fractal05_405_2026.ui.dialogs.FractalFileDialogs
import java.io.File

class FractalFileViewModel(
    private val main: MainViewModel,
    private val dialogs: FractalFileDialogs,
    private val storage: FractalFileStorage,
) : ViewModel() {
    fun openFractal() {
        try {
            val file = dialogs.chooseOpenFile() ?: return
            require(file.extension.equals("frac", ignoreCase = true)) { "Выберите файл .frac." }
            // Сначала проверяем весь файл, затем меняем состояние приложения.
            val saved = storage.load(file.absolutePath)
            main.restoreFractal(saved.plane, saved.config, saved.baseNMax, saved.dynamicIterations)
        } catch (error: Exception) {
            dialogs.showError("Не удалось открыть фрактал.\n${error.message}")
        }
    }

    fun saveFractal() {
        try {
            val selected = dialogs.chooseSaveFile() ?: return
            val file = if (selected.extension.equals("frac", ignoreCase = true)) selected
                else File(selected.parentFile, selected.name + ".frac")
            if (file.exists() && !dialogs.confirmOverwrite(file)) return
            storage.save(file.absolutePath, FractalDocument(
                main.plane.copy(), main.currentRenderConfig, main.baseNMax, main.isDynamicIterationsEnabled,
            )
            )
        } catch (error: Exception) {
            dialogs.showError("Не удалось сохранить фрактал.\n${error.message}")
        }
    }
}