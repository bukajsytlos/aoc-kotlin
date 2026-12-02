class Day2(input: String) : StatefulPuzzle<Int, Int>(input) {
    val waypoints = "roygbv"
    val waypointDistances = waypoints.map { it to waypoints.indexOf(it) }.toMap()
    val waypointFrequency = input.groupingBy { it }.eachCount()

    override fun solvePart1(): Int {
        return ("r$input").totalDistance()
    }

    override fun solvePart2(): Int {
        val sortedWaypoints = "rvbgyo".map { c -> c.toString().repeat(waypointFrequency[c] ?: 0) }.joinToString("")
        return ("r$sortedWaypoints").totalDistance()
    }

    fun String.totalDistance()= windowed(2).map { distance(it[1], it[0]) }.sum()

    private fun distance(t: Char, s: Char): Int {
        val targetIndex = waypointDistances[t]!!
        val sourceIndex = waypointDistances[s]!!
        return if (targetIndex > sourceIndex) targetIndex - sourceIndex else 6 - (sourceIndex - targetIndex)
    }
}