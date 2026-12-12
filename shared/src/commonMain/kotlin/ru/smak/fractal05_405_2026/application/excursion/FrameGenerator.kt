package ru.smak.fractal05_405_2026.application.excursion

import ru.smak.fractal05_405_2026.domain.excursion.ExcursionSettings
import ru.smak.fractal05_405_2026.domain.plane.Plane
import java.awt.image.BufferedImage

/* Интерфейс для генерации видеоряда (Реализует Георгий).
* Отвечает за параллельный рендеринг.
*/
interface FrameGenerator {
    /**
     * Генерирует последовательность кадров.
     * @param renderer Лямбда, которая вызывает существующий FractalRenderer
     * и возвращает готовую картинку.
     * @param onProgress Коллбэк для обновления UI
     */
    fun generate(
        settings: ExcursionSettings,
        renderer: (Plane) -> BufferedImage, // Сюда передаем адаптер к вашему рендереру
        onProgress: (currentFrame: Int, totalFrames: Int) -> Unit
    ): Sequence<BufferedImage> // Или Iterator/BlockingQueue для видеокодера
}