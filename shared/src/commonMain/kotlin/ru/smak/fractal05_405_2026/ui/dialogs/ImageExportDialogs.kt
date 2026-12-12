package ru.smak.fractal05_405_2026.ui.dialogs

import ru.smak.fractal05_405_2026.domain.model.ImageFormat

data class ImageSaveTarget(
    val filePath: String,
    val format: ImageFormat,
)

interface ImageExportDialogs {
    fun chooseSaveTarget(): ImageSaveTarget?
    fun showError(message: String)
}