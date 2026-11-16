package kakkoiichris.hypergame.physics

import kakkoiichris.hypergame.Game
import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.media.Renderable
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.Vector
import kakkoiichris.hypergame.view.View
import java.awt.Color
import kotlin.random.Random

class FireEffect(x: Double, y: Double, var size: Int) : Renderable {
    private val particles = mutableListOf<Particle>()
    private val gravity = -3.0
    private val particleLifetime = 20
    private var position = Vector(x, y)
    var active = false

    fun update_pos(vector: Vector) {
        position = vector
    }

    fun startParticles() {
        active = true
    }

    fun endParticles() {
        active = false
    }

    fun addParticle() {
        /*val x = Random.nextInt((x - size).toInt(), (x + size).toInt())
        val y = Random.nextInt((y - size).toInt(), (y + size).toInt())
        val size = Random.nextInt(2, 10)
        val direction = Random.nextInt(-1, 1)
        val color = Color(255, Random.nextInt(0, 140), 0)

        val particle = Particle(x.toDouble(), y.toDouble(), size, gravity, direction, particleLifetime, color)

        particles += particle*/
    }

    fun removeParticle(particle: Particle) {
        particles.remove(particle)

        if (active) {
            addParticle()
        }
    }

    override fun update(view: View, game: Game, time: Time, input: Input) {
        if (active && particles.size < 20) {
            addParticle()
        }

        particles.forEach { it.update(view, game, time, input) }

        particles.removeIf { it.isDead }
    }

    override fun render(view: View, game: Game, renderer: Renderer) {
        for (particle in particles) {
            particle.render(view, game, renderer)
        }
    }
}