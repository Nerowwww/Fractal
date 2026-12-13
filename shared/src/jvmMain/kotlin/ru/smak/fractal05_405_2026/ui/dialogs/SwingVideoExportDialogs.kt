package ru.smak.fractal05_405_2026.ui.dialogs

import ru.smak.fractal05_405_2026.application.excursion.VideoFormat
import java.awt.Component
import java.io.File
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.filechooser.FileNameExtensionFilter

class SwingVideoExportDialogs(
    private val parent: Component?,
) : VideoExportDialogs {

    override fun chooseSaveTarget(defaultFileName: String): VideoSaveTarget? = runOnEdt {
        runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }

        val chooser = JFileChooser().apply {
            dialogTitle = "Сохранить видеоэкскурсию"
            isAcceptAllFileFilterUsed = false
            VideoFormat.entries.forEach { format ->
                addChoosableFileFilter(
                    FileNameExtensionFilter(format.description, *format.extensions.toTypedArray()),
                )
            }
            fileFilter = choosableFileFilters.first()
            selectedFile = File("${defaultFileName}.${VideoFormat.MP4.defaultExtension}")
        }

        while (true) {
            if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return@runOnEdt null

            val format = VideoFormat.entries.firstOrNull {
                it.description == chooser.fileFilter?.description
            } ?: VideoFormat.MP4

            val resolvedPath = format.ensureExtension(chooser.selectedFile.absolutePath)
            val file = File(resolvedPath)

            if (!file.exists()) {
                return@runOnEdt VideoSaveTarget(file.absolutePath, format)
            }

            val answer = JOptionPane.showConfirmDialog(
                parent,
                "Файл «${file.name}» уже существует. Перезаписать?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
            )
            if (answer == JOptionPane.YES_OPTION) {
                return@runOnEdt VideoSaveTarget(file.absolutePath, format)
            }
        }
        @Suppress("UNREACHABLE_CODE")
        null
    }

    override fun showSuccess(filePath: String) {
        SwingUtilities.invokeLater {
            JOptionPane.showMessageDialog(
                parent,
                "Видео успешно сохранено:\n$filePath",
                "Готово",
                JOptionPane.INFORMATION_MESSAGE,
            )
        }
    }

    override fun showError(message: String) {
        SwingUtilities.invokeLater {
            JOptionPane.showMessageDialog(
                parent,
                message,
                "Ошибка сохранения видео",
                JOptionPane.ERROR_MESSAGE,
            )
        }
    }

    private fun <T> runOnEdt(block: () -> T): T {
        if (SwingUtilities.isEventDispatchThread()) return block()
        var result: T? = null
        var failure: Throwable? = null
        SwingUtilities.invokeAndWait {
            try {
                result = block()
            } catch (t: Throwable) {
                failure = t
            }
        }
        failure?.let { throw it }
        @Suppress("UNCHECKED_CAST")
        return result as T
    }
}