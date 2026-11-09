package kakkoiichris.hypergame.physics

import kakkoiichris.hypergame.Game
import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.media.Renderable
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.view.View
import java.awt.Color

class Particle(
    var x: Double,
    var y: Double,
    var size: Int,
    var gravity: Double,
    var direction: Int,
    var lifetime: Int,
    var color: Color
) : Renderable {
    private var timer = 0

    var isDead = false

    override fun update(view: View, game: Game, time: Time, input: Input) {
        timer++
        y += gravity
        x += direction

        isDead = timer >= lifetime
    }

    override fun render(view: View, game: Game, renderer: Renderer) {
        renderer.color = color

        renderer.fillRect(x.toInt(), y.toInt(), size, size)
    }
}