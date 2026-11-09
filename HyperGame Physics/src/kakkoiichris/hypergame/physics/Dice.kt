package kakkoiichris.hypergame.physics

import kakkoiichris.hypergame.Game
import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.media.Renderable
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.media.Text
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.Box
import kakkoiichris.hypergame.view.View
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import kotlin.random.Random

class Dice(x: Int, y: Int) : Renderable {
    private var value = 1

    private val size = 70

    private val font = Font(Font.SANS_SERIF, Font.PLAIN, 40)

    private val bounds = Box(x, y, size, size)

    private val text = Text(
        "$value",
        font,
        Color.BLACK,
        bounds
    )

    private val gravityValues = mapOf(
        1 to 0.6,
        2 to 0.9,
        3 to 1.2,
        4 to 1.5,
        5 to 1.8,
        6 to 2.0
    )

    fun roll(): Int {
        value = Random.nextInt(1, 6)

        return value
    }

    fun getGravity() =
        gravityValues[value]!!

    override fun update(view: View, game: Game, time: Time, input: Input) = Unit

    override fun render(view: View, game: Game, renderer: Renderer) {
        renderer.color = Color.WHITE
        renderer.fillRoundRect(bounds, 10,10)

        renderer.color = Color.BLACK
        renderer.stroke = BasicStroke(3F)
        renderer.drawRoundRect(bounds, 10,10)

        renderer.drawString(text)
    }
}