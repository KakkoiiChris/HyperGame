import kakkoiichris.hypergame.Game
import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.input.Key
import kakkoiichris.hypergame.input.VectorMap
import kakkoiichris.hypergame.media.Colors
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.media.Sprite
import kakkoiichris.hypergame.media.SpriteSheet
import kakkoiichris.hypergame.play.Block
import kakkoiichris.hypergame.play.Entity
import kakkoiichris.hypergame.play.Level
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.tween
import kakkoiichris.hypergame.view.Config
import kakkoiichris.hypergame.view.View
import kakkoiichris.hypergame.view.Window

/**
 * HyperGame Play
 *
 * Copyright (C) 2023, KakkoiiChris
 *
 * File:    LevelTest.kt
 *
 * Created: Monday, June 05, 2023, 21:43:20
 *
 * @author Christian Bryce Alexander
 */
fun main() {
    val window = Window(Config(320, 240, 4, title = "Level Test"))

    window.open(LevelTest)
}

object LevelTest : Game {
    private lateinit var level: Level

    override fun init(view: View) {
        val blockSize = 16

        val size = blockSize * 2
        val sizeSq = size * size
        val tiles = Sprite(size, size, IntArray(sizeSq) { i -> (i * (0xFFFFFF / sizeSq)) or 0xFF000000.toInt() })

        val tileSet = SpriteSheet(tiles, blockSize)

        val cols = 30
        val rows = 30

        val blocks = Array<Block>(cols * rows) { MyBlocks.random() }

        level = Level(
            view.bounds.resized(-10.0),
            cols,
            rows,
            blockSize,
            tileSet,
            blocks
        )

        level.addEntity(TestEntity())
    }

    override fun update(view: View, time: Time, input: Input) {
        level.update(view, this, time, input)
    }

    override fun render(view: View, renderer: Renderer) {
        level.render(view, this, renderer)
    }

    override fun halt(view: View) {
    }
}

enum class MyBlocks(override val collider: Block.Collider) : Block {
    A(Block.Collider.NONE),
    B(Block.Collider.NONE),
    C(Block.Collider.BOX),
    D(Block.Collider.BOX);

    override val spriteIndex = ordinal

    companion object {
        fun random() = entries.random()
    }
}

class TestEntity: Entity( 0.0, 0.0, 1.0, 1.0) {
    private val wasd = VectorMap.getWASD(velocity)

    private val walkSpeed = 0.1
    private val runSpeed = 0.25

    private var speed = 0.0

    override fun update(view: View, game: Game, time: Time, input: Input) {
        wasd.update(input)

        val targetSpeed = if (input.keyHeld(Key.J)) runSpeed else walkSpeed

        speed = speed.tween(targetSpeed, 0.1, 0.001)

        position += velocity * speed * time.delta
    }

    override fun render(view: View, game: Game, renderer: Renderer) {
        renderer.color = Colors.CSS.mediumPurple

        renderer.fillOval(this * level.blockSize.toDouble())
    }
}