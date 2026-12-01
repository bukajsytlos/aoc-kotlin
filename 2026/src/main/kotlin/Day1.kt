class Day1(input: String) : StatefulPuzzle<Int, Int>(input) {
    val ids = input.lines().map { it.toInt() }
    val frequency = ids.groupingBy { it }.eachCount()

    override fun solvePart1(): Int {
        return frequency.entries.sortedByDescending { it.value }
            .map { it.key }
            .productOfThreeIds()
    }

    override fun solvePart2(): Int {
        return frequency.entries.sortedBy { it.value }
            .map { it.key }
            .productOfThreeIds()
    }

    fun List<Int>.productOfThreeIds() = take(3)
        .reduce { acc, id -> acc * id }
}