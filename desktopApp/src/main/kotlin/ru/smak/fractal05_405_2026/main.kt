package ru.smak.fractal05_405_2026

import androidx.compose.runtime.remember
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import java.io.File
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.filechooser.FileNameExtensionFilter
import ru.smak.fractal05_405_2026.domain.FractalRenderer
import ru.smak.fractal05_405_2026.domain.Mandelbrot
import ru.smak.fractal05_405_2026.files.FractalDocument
import ru.smak.fractal05_405_2026.files.FractalFile
import ru.smak.fractal05_405_2026.ui.App
import ru.smak.fractal05_405_2026.ui.rendering.ComposableFractalPainter
import ru.smak.fractal05_405_2026.ui.viewmodels.MainViewModel

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Fractal05-405-2026",
    ) {
        val viewModel = remember { MainViewModel() }
        val painter = remember(viewModel.nMax, viewModel.rSquared) {
            ComposableFractalPainter(FractalRenderer(Mandelbrot(viewModel.nMax, viewModel.rSquared)))
        }
        val chooser = remember {
            JFileChooser().apply {
                fileFilter = FileNameExtensionFilter("Фрактал (*.frac)", "frac")
                isAcceptAllFileFilterUsed = false
                isMultiSelectionEnabled = false
            }
        }
        fun reportError(action: String, error: Exception) {
            JOptionPane.showMessageDialog(window, "$action\n${error.message}",
                "Ошибка", JOptionPane.ERROR_MESSAGE)
        }
        MenuBar {
            Menu("Файл") {
                Item("Открыть…", onClick = {
                    if (chooser.showOpenDialog(window) == JFileChooser.APPROVE_OPTION) {
                        try {
                            val file = chooser.selectedFile
                            require(file.extension.equals("frac", ignoreCase = true)) {
                                "Выберите файл с расширением .frac."
                            }
                            // Меняем текущий вид только после успешного чтения файла.
                            val saved = FractalFile.load(file)
                            viewModel.restoreFractal(saved.plane, saved.nMax, saved.rSquared)
                        } catch (error: Exception) {
                            reportError("Не удалось открыть фрактал.", error)
                        }
                    }
                })
                Item("Сохранить…", onClick = {
                    if (chooser.showSaveDialog(window) == JFileChooser.APPROVE_OPTION) {
                        val selected = chooser.selectedFile
                        val file = if (selected.extension.equals("frac", ignoreCase = true)) selected
                            else File(selected.parentFile, selected.name + ".frac")
                        val overwrite = !file.exists() || JOptionPane.showConfirmDialog(
                            window, "Заменить файл ${file.name}?", "Сохранение",
                            JOptionPane.YES_NO_OPTION,
                        ) == JOptionPane.YES_OPTION
                        if (overwrite) {
                            try {
                                FractalFile.save(file, FractalDocument(
                                    viewModel.plane.copy(), viewModel.nMax, viewModel.rSquared,
                                ))
                            } catch (error: Exception) {
                                reportError("Не удалось сохранить фрактал.", error)
                            }
                        }
                    }
                })
            }
        }
        App(viewModel, painter)
    }
}
