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
import kakkoiichris.hypergame.media.Renderable
import kakkoiichris.hypergame.media.Renderer
import kakkoiichris.hypergame.media.SpriteSheet
import kakkoiichris.hypergame.util.Time
import kakkoiichris.hypergame.util.math.Box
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
class Level(
    val viewport: Box,
    val cols: Int,
    val rows: Int,
    val blockSize: Int,
    val tileSet: SpriteSheet,
    val blocks: Array<Block>
) : Renderable {
    val entities = mutableListOf<Entity>()

    val camera = Camera(this, viewport.copy(x = 0.0, y = 0.0) / blockSize.toDouble())

    fun addEntity(entity: Entity) {
        entity.level = this

        entities += entity

        if (camera.target == null) {
            camera.target = entity
        }
    }

    fun collides(entity: Entity): Boolean {
        val left = entity.left.toInt()
        val right = entity.right.toInt()
        val top = entity.top.toInt()
        val bottom = entity.bottom.toInt()

        if (left < 0) entity.x = 0.0
        if (right > cols) entity.x = cols - entity.width
        if (top < 0) entity.y = 0.0
        if (bottom > rows) entity.position.y = rows - entity.height

        for (x in left..right) {
            for (y in top..bottom) {
                val tile = blocks[x + y * cols]

                if (tile.collider == Block.Collider.BOX) {
                    return true
                }
            }
        }

        return false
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