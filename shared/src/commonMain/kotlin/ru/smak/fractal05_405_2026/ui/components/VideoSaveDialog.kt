package ru.smak.fractal05_405_2026.ui.dialogs

import ru.smak.fractal05_405_2026.application.excursion.VideoFormat

data class VideoSaveTarget(
    val filePath: String,
    val format: VideoFormat,
)

interface VideoExportDialogs {
    fun chooseSaveTarget(defaultFileName: String = "fractal_excursion"): VideoSaveTarget?
    fun showSuccess(filePath: String)
    fun showError(message: String)
}