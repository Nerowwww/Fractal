package ru.smak.fractal05_405_2026.application

import ru.smak.fractal05_405_2026.application.interfaces.CameralInterpolator
import ru.smak.fractal05_405_2026.domain.animation.Easing
import ru.smak.fractal05_405_2026.domain.animation.EaseInOutCubic
import ru.smak.fractal05_405_2026.domain.model.KeyFrame
import ru.smak.fractal05_405_2026.domain.model.ViewRect
import ru.smak.fractal05_405_2026.domain.utils.ViewRectUtils

class DefaultCameralInterpolator(
    private val easing: Easing = EaseInOutCubic
) : CameralInterpolator {
    override fun at(
        keyframes: List<KeyFrame>,
        progress: (Double)
    ): ViewRect {
        require(keyframes.size >=2)

        val p = progress.coerceIn(0.0, 1.0)

        val scaled = p * (keyframes.size-1)

        val segment = scaled.toInt()
            .coerceAtMost(keyframes.size-2)

        val localProgress = if (p >=1.0){
            1.0
        } else{
            scaled - segment
        }

        val eased = easing.transform(localProgress)

        return ViewRectUtils.interpolate(
            keyframes[segment].view,
            keyframes[segment+1].view,
            eased
        )
    }
}