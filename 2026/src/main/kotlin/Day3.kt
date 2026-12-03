import domain.findPositionsOf
import kotlin.collections.filter

class Day3(input: String) : StatefulPuzzle<Int, Int>(input) {
    val treePositions = input.asTyped2DArray { it }.findPositionsOf('#')
    val squareVectors = treePositions.flatMap { t1p -> treePositions.map { t2p -> t1p.vector(t2p) }
        .filter { vector -> vector.dx > 0 && vector.dy >= 0 }
        .filter { vector ->
            val t3p = t1p.plus(vector.rotateClockwise())
            val t4p = t3p.plus(vector)
            t3p in treePositions && t4p in treePositions
        }
    }

    override fun solvePart1(): Int = squareVectors.count { it.dy == 0 }

    override fun solvePart2(): Int = squareVectors.size
}