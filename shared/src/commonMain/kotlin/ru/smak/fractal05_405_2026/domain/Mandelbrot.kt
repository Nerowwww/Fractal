package ru.smak.fractal05_405_2026.domain

class Mandelbrot(
    val nMax: Int,
    val formula: (z: Complex, c: Complex) -> Complex, //лямбда принимающая z и с, возвращает кч
    val rSquared: Double = 4.0,
) : AlgebraicFractal {

    override fun isInSet(c: Complex): Float {
        val z = Complex()
        for (i in 1..nMax) {
            val nextZ = formula(z, c) // вызываем переданную ф
            z.re = nextZ.re // обнов действ и мнимую части
            z.im = nextZ.im // обнов действ и мнимую части
            if (z.modulusSquared >= rSquared) return (i-1).toFloat()/nMax
        }
        return 1f
    }

}