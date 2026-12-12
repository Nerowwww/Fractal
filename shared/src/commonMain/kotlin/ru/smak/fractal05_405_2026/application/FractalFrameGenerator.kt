package ru.smak.fractal05_405_2026.application

import ru.smak.fractal05_405_2026.application.interfaces.FrameGenerator
import ru.smak.fractal05_405_2026.application.model.ExcursionSettings
import ru.smak.fractal05_405_2026.application.rendering.FractalRenderer
import ru.smak.fractal05_405_2026.domain.model.ViewRect


class FractalFrameGenerator(
    private val renderer: FractalRenderer
): FrameGenerator {

    override fun generate(
        view: ViewRect,
        settings: ExcursionSettings
    ): IntArray{
        val plane = view.ToPlane(
            settings.width,
            settings.height
        )

        return renderer.render(plane)
    }
}