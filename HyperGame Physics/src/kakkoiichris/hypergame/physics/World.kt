package kakkoiichris.hypergame.physics

import kakkoiichris.hypergame.Game
import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.media.Text
import kakkoiichris.hypergame.scene.Scene
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.Box
import kakkoiichris.hypergame.view.View
import java.awt.Color
import java.awt.Font

const val LASSO_FADE_TIME = 1000  // ms
const val WALL_THICKNESS = 10
const val BASE_FORCE = 10_000  // Force for explosion on other balls
const val MAX_TRAIL = 30       // Ball trail max length


// Heat
const val ROOM_TEMP = 21.0  // Room temperature in °C
const val BASE_CONDUCT_MULT = 0.0005  // Conductivity multiplier for fire spread
const val IMPACT_HEAT_MULT = 1.5  // Heat multiplication for kinetic impacts
const val BASE_EXPLOSION_HEAT = 350.0  // Heat of the explosion


open class World : Scene {
    private val background = Color(24, 92, 248)

    private val helpText = Text(
        """
        Press [LEFT CLICK] to spawn ball.
        Press [RIGHT CLICK] to ignite a ball.
        Hold [SHIFT] while dragging mouse to lasso. Lasso around ball to make boom boom.
        Press [M] to mute background music.
        Hold [G + LEFT CLICK] and drag to attract balls to your mouse.
        Press [F] to toggle gravity.
    """.trimIndent(),
        Font(Font.SANS_SERIF, Font.PLAIN, 24),
        Color.WHITE,
        Box(),
        0.0,
        0.0
    )

    private var numFramesToSpawnBalls = 0
    private var ballsToSpawnPerFrame = 0
    private var exactRemainingBalls = 0
    private var ballsPerClick = 1
        set(value) {
            field = value

            ballsPerClickText.string = "Balls per click: $value"
        }

    private val ballsPerClickText = Text(
        "",
        Font(Font.SANS_SERIF, Font.BOLD, 64),
        Color.GREEN,
        Box(),
        0.0,
        0.0
    )

    private val ballsPerClickPlusMinusHelpText = Text(
        "(use + or -)",
        Font(Font.SANS_SERIF, Font.BOLD, 32),
        Color.GREEN,
        Box(),
        0.0,
        0.0
    )

    private var gravity = 0.6
    private val balls = mutableListOf<Ball>()
    private val explosions = mutableListOf<Explosion>()
    private val dice = Dice(900, 25)
    private var currentLevel = 4
    private var won = false
    private var gravityEnabled = true

    private val hoopLeft = 335
    private val hoppRight = 375
    private val hoopY = 450

    override fun swapTo(view: View, game: Game) {
    }

    override fun swapFrom(view: View, game: Game) {
    }

    override fun update(view: View, game: Game, time: Time, input: Input) {
        if(numFramesToSpawnBalls > 0) {
            var extraBalls = 0

            if(numFramesToSpawnBalls == 1) {
                extraBalls=exactRemainingBalls
            }

            for(i in 0..<(ballsToSpawnPerFrame+extraBalls)) {
                createBall(input.x, input.y)
            }
        }
    }

    private fun createBall(x:Int, y:Int) {
        dice.roll()

        val ballGravity = dice.getGravity()

        /*balls += Ball(
            x,
            y,
            balls.size,
            ballGravity,
            maxLevel = currentLevel
        )*/
    }

    override fun render(view: View, game: Game, renderer: Renderer) {
        renderer.color = background
        renderer.fillRect(view.bounds)

        dice.render(view, game, renderer)
    }

    override fun halt(view: View, game: Game) {
    }
}