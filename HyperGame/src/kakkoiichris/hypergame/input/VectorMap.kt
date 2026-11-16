package kakkoiichris.hypergame.input

import kakkoiichris.hypergame.util.math.Vector

class VectorMap(val vector: Vector, val up: Key, val right: Key, val down: Key, val left: Key) {
    fun update(input: Input) {
        vector.zero()

        if (input.keyHeld(up)) vector.y -= 1
        if (input.keyHeld(right)) vector.x += 1
        if (input.keyHeld(down)) vector.y += 1
        if (input.keyHeld(left)) vector.x -= 1

        vector.normalize()
    }

    companion object {
        fun getWASD(vector: Vector) =
            VectorMap(vector, Key.W, Key.D, Key.S, Key.A)

        fun getArrows(vector: Vector) =
            VectorMap(vector, Key.UP, Key.RIGHT, Key.DOWN, Key.LEFT)

        fun getNumpad(vector: Vector) =
            VectorMap(vector, Key.NUMPAD_UP, Key.NUMPAD_RIGHT, Key.NUMPAD_DOWN, Key.NUMPAD_LEFT)
    }
}