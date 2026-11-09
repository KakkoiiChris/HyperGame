import kakkoiichris.hypergame.Game
import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.physics.World
import kakkoiichris.hypergame.scene.SceneManager
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.view.Config
import kakkoiichris.hypergame.view.View
import kakkoiichris.hypergame.view.Window
import java.awt.Color

const val WIDTH = 1029
const val HEIGHT = 720

fun main() {
    val config = Config(width = WIDTH, height = HEIGHT, title = "Physics Test")
    val window = Window(config)

    window.open(PhysicsTest)
}

object PhysicsTest : Game {
    private val sceneManager = SceneManager()

    override fun init(view: View) {
        sceneManager.push(World())

        sceneManager.init(view, this)
    }

    override fun update(view: View, time: Time, input: Input) {
        sceneManager.update(view, this, time, input)
    }

    override fun render(view: View, renderer: Renderer) {
        sceneManager.render(view, this, renderer)
    }

    override fun halt(view: View) {
        sceneManager.halt(view, this)
    }
}