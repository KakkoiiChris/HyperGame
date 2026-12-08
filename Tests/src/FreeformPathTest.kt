import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.FreeformPath
import kakkoiichris.hypergame.util.math.Vector
import kakkoiichris.hypergame.util.math.easing.Path
import kakkoiichris.hypergame.view.Sketch
import kakkoiichris.hypergame.view.View
import java.awt.Color
import kotlin.random.Random

fun main() {
    FreeformPathTest.open()
}

object FreeformPathTest : Sketch(500, 500, "Freeform Paths") {
    private val points = arrayOf(
        Vector(100, 400),
        Vector(100, 100),
        Vector(250, 175),
        Vector(400, 100),
        Vector(400, 400),
        Vector(250, 325),
        Vector(100, 400),
    )

    private val freeformPath = FreeformPath.of(*points)
    private val easing = Path.Equation.ELASTIC_IN

    private const val TOTAL_TIME = 10.0
    private var pathTime = 0.0

    private var position = freeformPath.spans.first().start.copy()

    private fun createPoints(count: Int): Array<Vector> {
        val points = Array(count + 1) { (Vector.random() * Random.nextDouble() * 200) + 250 }

        points[points.lastIndex] = points.first().copy()

        return points
    }

    override fun update(view: View, time: Time, input: Input) {
        pathTime += time.seconds / TOTAL_TIME

        val target = freeformPath.getPosition(easing(pathTime, 1.0, 1.0, 1.0))//(cos(pathTime * PI) + 1) / 2)

        position += (target - position) * time.delta * 0.1
    }

    override fun render(view: View, renderer: Renderer) {
        renderer.color = Color(0, 0, 0, 15)
        renderer.fillRect(view.bounds)

        val (x, y) = position

        renderer.color = Color.yellow
        renderer.fillOval((x - 10).toInt(), (y - 10).toInt(), 20, 20)
    }
}