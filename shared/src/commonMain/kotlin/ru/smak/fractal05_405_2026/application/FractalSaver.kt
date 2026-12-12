package ru.smak.fractal05_405_2026.application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.application.storage.FrameBuffer
import ru.smak.fractal05_405_2026.application.storage.ImageExporter
import ru.smak.fractal05_405_2026.domain.plane.Plane
import ru.smak.fractal05_405_2026.ui.dialogs.ImageExportDialogs



object FractalImageSaver {
    fun saveFractal(
        plane: Plane,
        renderer: FractalRenderer,
        scope: CoroutineScope,
        dialogs: ImageExportDialogs,
        exporter: ImageExporter,
        nMax: Int? = null,
    ) {
        val snapshot = plane.copy()
        if (snapshot.width <= 0 || snapshot.height <= 0) return

        val target = dialogs.chooseSaveTarget() ?: return

        scope.launch(Dispatchers.Default) {
            try {
                val pixels = renderer.render(snapshot, nMax)
                val frame = FrameBuffer(snapshot.width, snapshot.height, pixels)
                exporter.export(frame, snapshot, target.filePath, target.format)
            } catch (e: Exception) {
                dialogs.showError("Не удалось сохранить файл:\n${e.message}")
            }
        }
    }
}





