/**************************************************************
 * ██  ██ ▄▄ ▄▄ ▄▄▄▄  ▄▄▄▄▄ ▄▄▄▄   ▄████   ▄▄▄  ▄▄   ▄▄ ▄▄▄▄▄ *
 * ██████ ▀███▀ ██▄█▀ ██▄▄  ██▄█▄ ██  ▄▄▄ ██▀██ ██▀▄▀██ ██▄▄  *
 * ██  ██   █   ██    ██▄▄▄ ██ ██  ▀███▀  ██▀██ ██   ██ ██▄▄▄ *
 *             Kotlin 2D Game Development Library             *
 *              Copyright (C) 2021, KakkoiiChris              *
 **************************************************************/
package kakkoiichris.hypergame.media.filter

import kakkoiichris.hypergame.media.ColorOp
import kakkoiichris.hypergame.media.Gradient
import kakkoiichris.hypergame.util.math.clamp

/**
 * HyperGame > GradientFilter.kt
 * Copyright (C) 2015, KakkoiiChris
 * A [Filter]
 *
 * @author Christian Bryce Alexander
 * @since Dec 15, 2026, 11:37:32 PM
 */
class GradientFilter(val gradient: Gradient) : Filter {
    var minSample = 0.0
        set(value) {
            field = value.clamp(0.0, 1.0)
        }

    var maxSample = 1.0
        set(value) {
            field = value.clamp(0.0, 1.0)
        }

    override fun apply(width: Int, height: Int, pixels: IntArray) {
        for (i in pixels.indices) {
            val op = ColorOp.of(pixels[i])

            val sample = (op.average * (maxSample - maxSample)) + minSample

            pixels[i] = gradient.sample(sample)
        }
    }
}