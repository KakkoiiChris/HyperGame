/**************************************************************
 * ██  ██ ▄▄ ▄▄ ▄▄▄▄  ▄▄▄▄▄ ▄▄▄▄   ▄████   ▄▄▄  ▄▄   ▄▄ ▄▄▄▄▄ *
 * ██████ ▀███▀ ██▄█▀ ██▄▄  ██▄█▄ ██  ▄▄▄ ██▀██ ██▀▄▀██ ██▄▄  *
 * ██  ██   █   ██    ██▄▄▄ ██ ██  ▀███▀  ██▀██ ██   ██ ██▄▄▄ *
 *             Kotlin 2D Game Development Library             *
 *              Copyright (C) 2021, KakkoiiChris              *
 **************************************************************/
package kakkoiichris.hypergame.media.filter

import kakkoiichris.hypergame.media.Sprite
import kakkoiichris.hypergame.util.Time

/**
 * HyperGame > AcidFilter.kt
 * Copyright (C) 2015, KakkoiiChris
 * Monday, December 14, 2015, 4:13:30 AM
 *
 * A dynamic [Filter] which applies a trippy, repetitive effect to the [Sprite].
 *
 * @author Christian Bryce Alexander
 */
class AcidFilter : DynamicFilter {
    private var offset = 0.0

    override fun update(time: Time) {
        offset += time.delta
    }

    override fun apply(width: Int, height: Int, pixels: IntArray) {
        for (i in pixels.indices) {
            val index = ((i + offset) % pixels.size).toInt()

            pixels[i] += pixels[index] + i
        }
    }
}