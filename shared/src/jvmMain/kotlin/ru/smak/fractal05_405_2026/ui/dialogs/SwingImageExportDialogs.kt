package ru.smak.fractal05_405_2026.ui.dialogs


import ru.smak.fractal05_405_2026.domain.model.ImageFormat
import java.awt.Component
import java.io.File
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.filechooser.FileNameExtensionFilter

class SwingImageExportDialogs(
    private val parent: Component?,
) : ImageExportDialogs {
    override fun chooseSaveTarget(): ImageSaveTarget? {
        runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }

        val chooser = JFileChooser().apply {
            dialogTitle = "Сохранить фрактал"
            isAcceptAllFileFilterUsed = false
            ImageFormat.entries.forEach {
                addChoosableFileFilter(
                    FileNameExtensionFilter(it.description, *it.extensions.toTypedArray())
                )
            }
            fileFilter = choosableFileFilters.first()
        }
        while (true) {
            if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null

            val format = ImageFormat.entries.first { it.description == chooser.fileFilter.description }
            val resolvedPath = format.ensureExtension(chooser.selectedFile.absolutePath)
            val file = File(resolvedPath)

            if (!file.exists()) return ImageSaveTarget(file.absolutePath, format)

            val answer = JOptionPane.showConfirmDialog(
                parent,
                "Файл «${file.name}» уже существует. Перезаписать?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
            )
            if (answer == JOptionPane.YES_OPTION) return ImageSaveTarget(file.absolutePath, format)
        }
    }
    override fun showError(message: String) {
        SwingUtilities.invokeLater {
            JOptionPane.showMessageDialog(parent, message, "Ошибка", JOptionPane.ERROR_MESSAGE)
        }
    }
}