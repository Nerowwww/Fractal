package ru.smak.fractal05_405_2026.domain

class Julia(
    val c: Complex,
    var nMax: Int,
    val rSquared: Double = 4.0,
) : AlgebraicFractal {

    override fun isInSet(z0: Complex, nMax: Int): Float {
        val z = Complex(z0.re, z0.im)
        for (i in 1..nMax) {
            z *= z
            z += c
            if (z.modulusSquared >= rSquared) return (i - 1).toFloat() / nMax
        }
        return 1f
    }

    override fun isInSet(z0: Complex): Float = isInSet(z0, nMax)
}
