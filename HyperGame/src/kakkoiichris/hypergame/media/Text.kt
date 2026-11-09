package kakkoiichris.hypergame.media

import kakkoiichris.hypergame.util.math.Box
import java.awt.Color
import java.awt.Font

data class Text(
    var string: String,
    var font: Font,
    var color: Color,
    var bounds: Box,
    var alignX: Double = 0.5,
    var alignY: Double = 0.5
)