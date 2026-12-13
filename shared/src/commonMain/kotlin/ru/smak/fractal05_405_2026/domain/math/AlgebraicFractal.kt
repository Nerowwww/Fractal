package ru.smak.fractal05_405_2026.domain.math

/** Treat the input point as read-only and use it only during the call. */
interface AlgebraicFractal {
    fun isInSet(c: Complex): Float
    fun isInSet(c: Complex, nMax: Int): Float = isInSet(c)
}