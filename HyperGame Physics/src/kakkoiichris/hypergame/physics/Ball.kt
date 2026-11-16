package kakkoiichris.hypergame.physics

import kakkoiichris.hypergame.Game
import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.media.Renderable
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.media.Sprite
import kakkoiichris.hypergame.media.filter.ColorFilter
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.Box
import kakkoiichris.hypergame.util.math.Vector
import kakkoiichris.hypergame.view.View
import java.awt.Graphics2D
import java.awt.geom.Ellipse2D
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class Ball(
    x: Double,
    y: Double,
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
    private var angular_speed = 0.0  // because apparently rotation is super complicated
    private var position = Vector(x, y)
    private var speed = (Vector.random() * 10) - 5

    private var fire_effect = FireEffect(x, y, radius)
    private var temperature = ROOM_TEMP  // Temperature is in °C
    private var ignition_temp = 100.0  // Temperature required for a ball to catch on fire
    private var flame_temp = 400.0  // Temperature kept while flame is burning
    private val max_burn_level = 100.0
    private var burn_level = 0.0
    private var active = true  // When this is set to false, the ball is removed from the simulation in main.py
    private var trail = mutableListOf<Unit>()  // trail history array
    private var grabbed = false
    private var prevGrabbedPos = Vector(x, y)
    private var scored = false
    private var shot_frames = 0
    private val bounce_stop = 0.3
    private val ashes = mutableListOf<Ash>()
    private val bounds get() = Box(position.x, position.y, radius * 2.0, radius * 2.0)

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

        fire_effect.update_pos(position)
        fire_effect.update(view, game, time, input)
        // self.update_temp()
        update_fire()

        position += speed
        angle += angular_speed
        angular_speed *= 0.98

        if (grabbed) {
            handleGrab(input.x, input.y)
        }
    }

    private fun apply_gravity_and_velocity(windowHeight: Int, wallThickness: Int) {
        // if the ball's y position is less than the bottom of the screen pretty much
        if (position.y < floor(windowHeight, wallThickness)) {
            speed.y += gravity
        }

        // ball is rolling along the ground, slow it down
        if (speed.y == 0.0 && speed.x != 0.0) {
            if (speed.x > 0) {
                speed.x -= friction
            }
            else {
                speed.x += friction
            }

            if (abs(speed.x) < friction) {
                speed.x = 0.0
            }
        }
    }

    private fun floor(windowHeight: Int, wallThickness: Int) =
        windowHeight - radius - (wallThickness / 2)

    private fun ceiling(windowHeight: Int, wallThickness: Int) =
        0 + radius + (wallThickness / 2)

    private fun bounds(windowWidth: Int, windowHeight: Int, wallThickness: Int) {
        val floor_y = floor(windowHeight, wallThickness)
        val ceiling_y = ceiling(windowHeight, wallThickness)
        val left_x = radius + wallThickness / 2
        val right_x = windowWidth - radius - wallThickness / 2

        // ceiling
        if (position.y < ceiling_y) {
            position.y = ceiling_y.toDouble()

            angular_speed -= speed.x / radius

            val rebound = speed.y * retention - gravity

            if (rebound > bounce_stop) {
                speed.y = -rebound
            }
            else {
                speed.y = 0.0
            }
        }

        // floor
        if (position.y > floor_y) {
            position.y = floor_y.toDouble()

            angular_speed += speed.x / radius

            // minus one frame of gravity, else the floor snap-up feeds balls energy and they bounce forever
            val rebound = (speed.y * retention - gravity)

            if (rebound > bounce_stop) {
                speed.y = -rebound
            }
            else {
                speed.y = 0.0
            }
        }

        if (position.x < left_x) {
            position.x = left_x.toDouble()

            angular_speed -= speed.x / radius

            if (speed.x < 0) {
                speed.x *= -1 * retention

                if (abs(speed.x) < bounce_stop) {
                    speed.x = 0.0
                }
            }
        }
        else if (position.x > right_x) {
            position.x = right_x.toDouble()

            angular_speed += speed.x / radius

            if (speed.x > 0) {
                speed.x *= -1 * retention

                if (abs(speed.x) < bounce_stop) {
                    speed.x = 0.0
                }
            }
        }
    }

    // I made this because the other one both checks if it's being selected
    //       and selects it, but I just wanted to check if it was within the click
    private fun check_if_selected(mouseX: Int, mouseY: Int): Boolean {
        val dx = mouseX - position.x
        val dy = mouseY - position.y
        return dx * dx + dy * dy <= radius * radius
    }

    private fun update_temp() {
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

    private fun update_fire() {
        if (temperature > ROOM_TEMP) {
            temperature -= 0.1
            temperature = max(ROOM_TEMP, temperature)
        }

        if (temperature >= ignition_temp) {
            // This will only play damage sound for one ball, it avoids having a bunch of burning sounds playing all at once
            //if pygame.mixer.Channel(0).get_busy() == False:
            //self.damageSound.play()
            fire_effect.active = true
        }
        else {
            temperature = ROOM_TEMP
            // self.burn_level = 0
            fire_effect.active = false
        }
    }

    private fun increase_burn() {
        if (fire_effect.active) {
            burn_level += Random.nextDouble(0.1, 0.3)
        }

        /*if (burn_level >= max_burn_level) {
            if (deathSound is not None){
                deathSound.play()
            }

            // ASHES nonsense here
            for (dx in -radius.toInt()..radius step 8) {
                for (dy in -radius.toInt()..radius step 8) {
                    //literally span then inside the entire ball circle
                    if (dx * dx + dy * dy <= radius * radius) {
                        ashes += Ash(
                            position.x + dx,
                            position.y + dy,
                            ashes.size,
                            gravity,
                            speed.x + Random.nextDouble(-1, 1), // give the ashes left / right motion
                            speed.y + Random.nextDouble(-1, 0),
                        )  //screw it, also up/down random
                    }
                }
            }
            active = false
        }*/
    }

    private fun handleGrab(mouseX: Int, mouseY: Int) {
        prevGrabbedPos = position.copy()
        position = Vector(mouseX, mouseY)
        val diff = position - prevGrabbedPos
        apply_forces(diff)
    }

    private fun apply_forces(force: Vector) {
        speed += force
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

    private fun releaseGrab() {
        if (!grabbed) return

        val diff = position - prevGrabbedPos

        apply_forces(diff)
        grabbed = false

        shot_frames = 120
    }

    override fun render(view: View, game: Game, renderer: Renderer) {
        // Glow on the objects based on temp
        val heat_ratio = min(1.0, max(0.0, temperature - ROOM_TEMP) / (ignition_temp - ROOM_TEMP))

        // Make the image to coal
        val burn_ratio = min(1.0, burn_level / max_burn_level)
        val char_factor = 1.0 - burn_ratio

        // Combine the glow with coal effect
        val red_color = char_factor
        val green_blue_color = (1.0 - heat_ratio * 0.5) * char_factor

        val filter = ColorFilter(red_color, green_blue_color, green_blue_color)

        val filtered = image.copy()
        filtered.filter(filter)

        // Fill the texture
        renderer.push()
        renderer.translate(position)
        renderer.rotate(angle)
        renderer.translate(-radius, -radius)

        renderer.drawImage(filtered, 0, 0)

        renderer.pop()

        // Draw the fire effect
        fire_effect.render(view, game, renderer)
    }
}