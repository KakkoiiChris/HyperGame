import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.util.math.FreeformPath
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.Vector
import kakkoiichris.hypergame.view.Sketch
import kakkoiichris.hypergame.view.View
import java.awt.Color

fun main() {
    FreeformPathTest.open()
}

object FreeformPathTest : Sketch(500, 500, "Freeform Paths") {
    private val path = FreeformPath.of(
        Vector(100, 400),
        Vector(100, 100),
        Vector(250, 250),
        Vector(400, 100),
        Vector(400, 400),
    )

    private val totalTime = 1.0
    private var time = 0.0

    override fun update(
        view: View,
        time: Time,
        input: Input
    ) {
        this.time += time.seconds / totalTime
    }

    override fun render(view: View, renderer: Renderer) {
        renderer.clearRect(view.bounds)

        val (x,y) = path.getPosition(time)

        renderer.color =  Color.blue
        renderer.fillOval((x-10).toInt(), (y-10).toInt(),20,20)
    }

}