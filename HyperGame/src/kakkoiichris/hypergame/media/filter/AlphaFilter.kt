/**************************************************************
 * ██  ██ ▄▄ ▄▄ ▄▄▄▄  ▄▄▄▄▄ ▄▄▄▄   ▄████   ▄▄▄  ▄▄   ▄▄ ▄▄▄▄▄ *
 * ██████ ▀███▀ ██▄█▀ ██▄▄  ██▄█▄ ██  ▄▄▄ ██▀██ ██▀▄▀██ ██▄▄  *
 * ██  ██   █   ██    ██▄▄▄ ██ ██  ▀███▀  ██▀██ ██   ██ ██▄▄▄ *
 *             Kotlin 2D Game Development Library             *
 *              Copyright (C) 2021, KakkoiiChris              *
 **************************************************************/
package kakkoiichris.hypergame.media.filter

import kakkoiichris.hypergame.media.ColorOp
import kakkoiichris.hypergame.media.Sprite
import kakkoiichris.hypergame.util.math.clamp

/**
 * HyperGame > AcidFilter.kt
 * Copyright (C) 2015, KakkoiiChris
 * Monday, December 14, 2015, 5:34:09 AM
 *
 * A [Filter] which adjusts the percentage of the alpha channel in the [Sprite].
 *
 * @author Christian Bryce Alexander
 */
class AlphaFilter(alpha: Double) : Filter {
    var alpha: Double = 0.0
        set(value) {
            field = value.clamp(0.0, 1.0)
        }

    init {
        this.alpha = alpha
    }

    override fun apply(width: Int, height: Int, pixels: IntArray) {
        for (i in pixels.indices) {
            val op = ColorOp.of(pixels[i])

            op.alpha *= alpha

            pixels[i] = op.value
        }
    }
}