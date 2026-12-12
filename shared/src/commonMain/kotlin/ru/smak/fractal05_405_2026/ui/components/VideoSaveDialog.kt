package ru.smak.fractal05_405_2026.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.smak.fractal05_405_2026.application.excursion.FrameGenerator
import ru.smak.fractal05_405_2026.application.excursion.VideoEncoder
import ru.smak.fractal05_405_2026.domain.excursion.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.plane.Plane

import java.awt.Component
import java.awt.image.BufferedImage
import java.io.File
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.filechooser.FileNameExtensionFilter

@Composable
fun rememberVideoSaver(
    parent: Component?,
    frameGenerator: FrameGenerator,
    videoEncoder: VideoEncoder,
    settings: ExcursionSettings,
    onProgress: (Int, Int) -> Unit = { _, _ -> },
    onError: (String) -> Unit = {}
): (renderer: (Plane) -> BufferedImage) -> Unit {
    val scope = rememberCoroutineScope()
    val chooser = remember {
        JFileChooser().apply {
            fileFilter = FileNameExtensionFilter("Видео (*.mp4)", "mp4")
            isAcceptAllFileFilterUsed = false
        }
    }

    return { renderer ->
        if (chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            var file = chooser.selectedFile
            // Автоматически добавляем .mp4, если расширение не указано или неверное
            if (!file.extension.equals("mp4", ignoreCase = true)) {
                file = File(file.parentFile, file.name + ".mp4")
            }
            val outputFile = file

            scope.launch {
                try {
                    withContext(Dispatchers.Default) {
                        // Генерируем кадры (пока — заглушка, см. ниже)
                        val frames = frameGenerator.generate(settings, renderer, onProgress)
                        // Кодируем видео
                        videoEncoder.encode(frames, settings.fps, outputFile)
                    }
                    withContext(Dispatchers.Main) {
                        JOptionPane.showMessageDialog(
                            parent,
                            "Видео сохранено:\n${outputFile.absolutePath}",
                            "Готово",
                            JOptionPane.INFORMATION_MESSAGE
                        )
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        JOptionPane.showMessageDialog(
                            parent,
                            "Не удалось сохранить видео:\n${e.message}",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE
                        )
                    }
                }
            }
        }
    }
}