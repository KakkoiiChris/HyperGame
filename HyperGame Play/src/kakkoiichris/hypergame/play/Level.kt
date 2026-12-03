/**************************************************************
 * ██  ██ ▄▄ ▄▄ ▄▄▄▄  ▄▄▄▄▄ ▄▄▄▄   ▄████   ▄▄▄  ▄▄   ▄▄ ▄▄▄▄▄ *
 * ██████ ▀███▀ ██▄█▀ ██▄▄  ██▄█▄ ██  ▄▄▄ ██▀██ ██▀▄▀██ ██▄▄  *
 * ██  ██   █   ██    ██▄▄▄ ██ ██  ▀███▀  ██▀██ ██   ██ ██▄▄▄ *
 *             Kotlin 2D Game Development Library             *
 *              Copyright (C) 2021, KakkoiiChris              *
 **************************************************************/
package kakkoiichris.hypergame.play

import kakkoiichris.hypergame.Game
import kakkoiichris.hypergame.input.Input
import kakkoiichris.hypergame.input.Key
import kakkoiichris.hypergame.input.VectorMap
import kakkoiichris.hypergame.media.*
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.Box
import kakkoiichris.hypergame.util.math.tween
import kakkoiichris.hypergame.view.View

/**
 * HyperGame Play
 *
 * Copyright (C) 2023, KakkoiiChris
 *
 * File:    Level.kt
 *
 * Created: Monday, June 05, 2023, 22:19:42
 *
 * @author Christian Bryce Alexander
 */
class Level(private val viewport: Box, val cols: Int, val rows: Int, val blockSize: Int) : Renderable {
    private val blocks: Array<Block>

    private val tileSet: SpriteSheet

    private val entities = mutableListOf<Entity>()

    private val camera = Camera(this, viewport.copy(x = 0.0, y = 0.0) / blockSize.toDouble())

    init {
        val size = blockSize * 2
        val sizeSq = size * size
        val tiles = Sprite(size, size, IntArray(sizeSq) { i -> (i * (0xFFFFFF / sizeSq)) or 0xFF000000.toInt() })

        tileSet = SpriteSheet(tiles, blockSize, blockSize)

        blocks = Array(cols * rows) { MyBlocks.random() }

        val e = TestEntity(this)

        entities += e

        camera.target = e
    }

    fun addEntity(entity: Entity) {
        entities += entity
    }

    override fun update(view: View, game: Game, time: Time, input: Input) {
        entities.forEach { it.update(view, game, time, input) }

        camera.update(view, game, time, input)
    }

    override fun render(view: View, game: Game, renderer: Renderer) {
        renderer.push()

        renderer.clip = viewport.rectangle

        renderer.translate(viewport.position)

        renderer.push()

        renderer.translate(-camera.position * blockSize)

        for (y in 0..<rows) {
            val by = y * blockSize

            for (x in 0..<cols) {
                val bx = x * blockSize

                val (spriteIndex, collider) = blocks[x + y * cols]

                if (spriteIndex >= 0) {
                    renderer.drawImage(tileSet[spriteIndex], bx, by, blockSize, blockSize)
                    renderer.drawString(spriteIndex.toString(), bx, by + blockSize)
                }

                val shape = collider.shape(bx, by, blockSize)

                if (shape != null) {
                    renderer.draw(shape)
                }
            }
        }

        entities.forEach { it.render(view, game, renderer) }

        renderer.pop()

        camera.render(view, game, renderer)

        renderer.pop()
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

class TestEntity(level: Level) : Entity(level, 0.0, 0.0, 1.0, 1.0) {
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