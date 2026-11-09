package kakkoiichris.hypergame.physics

import kakkoiichris.hypergame.Game
import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.media.Renderable
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.media.Sprite
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.Box
import kakkoiichris.hypergame.util.math.Vector
import kakkoiichris.hypergame.view.View
import java.awt.Graphics2D
import java.awt.geom.Ellipse2D
import kotlin.math.max
import kotlin.random.Random

class Ball(
    var x: Double,
    var y: Double,
    var id: Int,
    var gravity: Double,
    var ySpeed: Double = 0.0,
    var xSpeed: Double = 0.0,
    var maxLevel: Int = 4
) : Renderable {
    private var radius = Random.nextInt(25, 45)
    private var level = Random.nextInt(1, maxLevel)
    private var image = makeCircularImage(radius)
    private var density = Random.nextDouble(0.5, 2.0)
    private var mass =
        (20 + radius * 4 * density).toInt()  // 50 - 500, but based on size and random density to feel more natural
    private var retention = Random.nextDouble(0.7, 0.95)
    private var friction = Random.nextDouble(0.05, 0.3)
    private var angle = 0.0  // for making the balls rotate
    private var angular_speed = 0  // because apparently rotation is super complicated
    private var y_speed = Random.nextInt(-5, 5)
    private var x_speed = Random.nextInt(-5, 5)

    private var fire_effect = FireEffect(x, y, radius)
    private var temperature = ROOM_TEMP  // Temperature is in °C
    private var ignition_temp = 100.0  // Temperature required for a ball to catch on fire
    private var flame_temp = 400.0  // Temperature kept while flame is burning
    private var burn_level = 0.0
    private var active = true  // When this is set to false, the ball is removed from the simulation in main.py
    private var trail = mutableListOf<Unit>()  // trail history array
    private var grabbed = false
    private var prevGrabbedPos = Vector(x, y)
    private var scored = false
    private var shot_frames = 0

    private val bounds get() = Box(x, y, radius * 2.0, radius * 2.0)

    private fun makeCircularImage(radius: Int): Sprite {
        val diameter = radius * 2

        val texture = Sprite.load("assets/balls/$level.png")

        val sprite = Sprite(diameter, diameter)

        val g = sprite.graphics as Graphics2D

        g.clip = Ellipse2D.Double(0.0, 0.0, diameter.toDouble(), diameter.toDouble())

        g.drawImage(texture, 0, 0, diameter, diameter, null)

        g.dispose()

        return sprite
    }

    override fun update(view: View, game: Game, time: Time, input: Input) {
        if (input.mouse in bounds) {
            updateTemp()
            grab()
        }
    }

    private fun updateTemp() {
        // Cool down if the temp is above room temp
        if (temperature > ROOM_TEMP) {
            temperature -= 150
            temperature = max(ROOM_TEMP, temperature)
        }

        if (temperature >= ignition_temp) {
            fire_effect.active = true
        }
        else {
            temperature = ROOM_TEMP
            // self.burn_level = 0
            fire_effect.active = false
        }
    }

    private fun grab() {
        grabbed = true
    }

    override fun render(view: View, game: Game, renderer: Renderer) {
    }
}