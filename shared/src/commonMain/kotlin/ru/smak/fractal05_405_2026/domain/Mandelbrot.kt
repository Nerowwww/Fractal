package ru.smak.fractal05_405_2026.domain

class Mandelbrot(
    var nMax: Int,
    val formula: (Complex, Complex) -> Complex = FractalFormulas.Square,
    val rSquared: Double = 4.0,
) : AlgebraicFractal {

    override fun isInSet(c: Complex): Float = isInSet(c, nMax)

    override fun isInSet(c: Complex, nMax: Int): Float {
        val z = Complex()
        for (i in 1..nMax) {
            val next = formula(z, c)
            z.re = next.re
            z.im = next.im
            if (z.modulusSquared >= rSquared) return (i - 1).toFloat() / nMax
        }
        return 1f
    }
}