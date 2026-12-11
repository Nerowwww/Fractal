package ru.smak.fractal05_405_2026.ui.dialogs

import java.awt.Component
import java.io.File
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.filechooser.FileNameExtensionFilter

// View показывает диалоги, а ViewModel решает, что делать с выбранным файлом.
interface FractalFileDialogs {
    fun chooseOpenFile(): File?
    fun chooseSaveFile(): File?
    fun confirmOverwrite(file: File): Boolean
    fun showError(message: String)
}

class SwingFractalFileDialogs(private val parent: Component?) : FractalFileDialogs {
    private val chooser = JFileChooser().apply {
        fileFilter = FileNameExtensionFilter("Фрактал (*.frac)", "frac")
        isAcceptAllFileFilterUsed = false
        isMultiSelectionEnabled = false
    }

    override fun chooseOpenFile(): File? =
        if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null

    override fun chooseSaveFile(): File? =
        if (chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null

    override fun confirmOverwrite(file: File): Boolean = JOptionPane.showConfirmDialog(
        parent, "Заменить файл ${file.name}?", "Сохранение", JOptionPane.YES_NO_OPTION,
    ) == JOptionPane.YES_OPTION

    override fun showError(message: String) {
        JOptionPane.showMessageDialog(parent, message, "Ошибка", JOptionPane.ERROR_MESSAGE)
    }
}
