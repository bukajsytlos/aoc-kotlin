import domain.Position
import domain.Vector
import domain.findPositionsOf
import kotlin.math.sqrt

class Day6(input: String) : StatefulPuzzle<Int, String>(input) {
    val connections = input.lines().flatMap {
        val n1 = it.substringBefore("-").toInt()
        it.substringAfter("-").split(",").flatMap { n2 -> setOf(n2.toInt() to n1, n1 to n2.toInt()) } }
    val connectionsByNode = connections.groupBy ({ it.first }, { it.second })
    val numberOfNodes = connections.map { it.first }.toSet().size
    val gridSize = sqrt(numberOfNodes.toDouble()).toInt()
    val grid = Array(gridSize) { Array(gridSize) { 0 } }
    init {
        grid[0][0] = connectionsByNode.entries.first { it.value.size == 2 }.key
        val visited = mutableSetOf(grid[0][0])
        for (y in 0 ..<gridSize - 1) for (x in 0 ..<gridSize) {
            val node = grid[y][x]
            val connectedNodes = connectionsByNode[node]!!
            val unMappedNodes = connectedNodes
                .filter { it !in visited }
            if (x > 0) {
                val bottomLeft = grid[y + 1][x - 1]
                unMappedNodes.filter { connectionsByNode[it]!!.contains(bottomLeft) }.let {
                    grid[y + 1][x] = it.first()
                    visited.add(it.first())
                }
            } else {
                unMappedNodes.firstOrNull { it !in visited }?.let {
                    grid[y + 1][x] = it
                    visited.add(it)
                }
            }
            unMappedNodes.firstOrNull { it !in visited }?.let {
                grid[y][x + 1] = it
                visited.add(it)
            }
        }
    }

    override fun solvePart1(): Int {
        return grid[gridSize/2][gridSize/2]
    }

    override fun solvePart2(): String {
        val positionsOf2026 = grid.findPositionsOf(2026).firstOrNull() ?: return "0"

        val positionsOf1 = grid.findPositionsOf(1).first()
        val positionsOf2 = grid.findPositionsOf(2).first()
        val positionsOf3 = grid.findPositionsOf(3).first()
        val desiredPositionOf1 = Position(47,30)
        val desiredPositionOf2 = Position(29,59)
        val desiredPositionOf3 = Position(56,35)

        val vec12 = positionsOf1.vector(positionsOf2)
        val vec13 = positionsOf1.vector(positionsOf3)
        val dVec12 = desiredPositionOf1.vector(desiredPositionOf2)
        val dVec13 = desiredPositionOf1.vector(desiredPositionOf3)

        val vec12026 = positionsOf1.vector(positionsOf2026)

        val dVec12026 = setOf(
            Vector::identity,
            Vector::rotateClockwise,
            Vector::rotate180,
            Vector::rotateCounterClockwise,
            Vector::flipX,
            Vector::flipY,
            Vector::flipXY,
            Vector::flipYX,
        ).filter { it(vec12) == dVec12 && it(vec13) == dVec13 }
            .map { it(vec12026) }
            .first()

        (val x, val y) = desiredPositionOf1.plus(dVec12026)
        return "$x,$y"
    }
}


