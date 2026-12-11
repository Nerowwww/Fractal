package ru.smak.fractal05_405_2026.domain.math

class Mandelbrot(
    var nMax: Int,
    val formula: (z: Complex, c: Complex) -> Complex,
    val rSquared: Double = 4.0,
) : AlgebraicFractal {

    override fun isInSet(c: Complex): Float = isInSet(c, nMax)

    override fun isInSet(c: Complex, nMax: Int): Float {
        val z = Complex()
        for (i in 1..nMax) {
            val nextZ = formula(z, c)
            z.re = nextZ.re
            z.im = nextZ.im
            if (z.modulusSquared >= rSquared) return (i-1).toFloat()/nMax
        }
        return 1f
    }
}