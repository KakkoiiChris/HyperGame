package kakkoiichris.hypergame.util.math

import kotlin.math.floor

class FreeformPath(val spans: List<Span>) {
    val delta = 1.0 / spans.size

    fun getPosition(t: Double): Vector {
        val tc = t.clamp(0.0, 1.0)

        val index = floor(tc * spans.size).toInt()
        val i = (tc * spans.size) % 1.0

        val (a, b) = spans[index]

        val x = a.x + ((b.x - a.x) * i)
        val y = a.y + ((b.y - a.y) * i)

        return Vector(x, y)
    }

    data class Span(val start: Vector, val end: Vector)

    companion object {
        fun of(vararg points: Vector): FreeformPath {
            val spans = mutableListOf<Span>()

            for (i in 0..<points.size - 1) {
                val start = points[i]
                val end = points[i + 1]

                spans += Span(start, end)
            }

            return FreeformPath(spans)
        }
    }
}