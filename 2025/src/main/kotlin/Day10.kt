import kotlin.collections.map
import kotlin.math.min

class Day10(input: String) : StatefulPuzzle<Int, Int>(input) {
    val diagrams = input.lines().map { line ->
        val processedLine = """\[([.#]+)\](!? (.+))+ \{(.+)\}""".toRegex().matchEntire(line)!!.groupValues
        Diagram(
            processedLine[1].map { it == '#' }.toBooleanArray(),
            processedLine[3].split(" ").map { group -> group.substring(1, group.lastIndex).split(",").map { it.toInt() }.toSet() },
            processedLine.last().split(",").map { it.toInt() }.toIntArray()
        )
    }

    override fun solvePart1(): Int {
        return diagrams.sumOf { it.lightButtonPresses() }
    }

    override fun solvePart2(): Int {
        return diagrams.sumOf { it.joltedButtonPresses() }
    }

    class Diagram(val indicatorLightsState: BooleanArray, buttonSchematics: List<Set<Int>>, val joltageRequirements: IntArray) {
        val knownButtonCombinations = buildMap {
            val n = buttonSchematics.size
            for (mask in 0..<(1 shl n)) {
                val buttonCombinations = mutableSetOf<Set<Int>>()
                for (i in 0..<n) {
                    if (mask and (1 shl i) != 0) {
                        buttonCombinations.add(buttonSchematics[i])
                    }
                }
                this[buttonCombinations] = Joltage(IntArray(indicatorLightsState.size) { 0 }).addAll(buttonCombinations)
            }
        }
        val buttonCombinationsBySwitchesState: Map<Int, List<Set<Set<Int>>>> = knownButtonCombinations
            .map { it.value.asSwitchesState() to it.key }
            .groupBy({ it.first.contentHashCode() }, { it.second })
            .mapValues { it.value.sortedBy { it.size } }

        fun lightButtonPresses(): Int = buttonCombinationsBySwitchesState[indicatorLightsState.contentHashCode()]!!.first().size
        fun joltedButtonPresses(): Int = leastButtonPressesFrom(Joltage(joltageRequirements), mutableMapOf()) ?: 0

        private fun leastButtonPressesFrom(joltage: Joltage, knownStates: MutableMap<Joltage, Int>): Int {
            if (joltage.isZero()) return 0
            knownStates[joltage]?.let { return it }
            var minButtonPressCount = 1_000_000
            val foundButtonPresses = buttonCombinationsBySwitchesState[joltage.asSwitchesState().contentHashCode()] ?: emptyList()
            for (buttonPresses in foundButtonPresses) {
                val remainder = joltage.removeAll(buttonPresses)
                if (!remainder.isValid() || !remainder.isEven()) continue
                val halvePresses = leastButtonPressesFrom(remainder.halve(), knownStates)
                minButtonPressCount = min(minButtonPressCount, buttonPresses.size + 2 * halvePresses)
            }
            knownStates[joltage] = minButtonPressCount
            return minButtonPressCount
        }

        data class Joltage(val state: IntArray) {
            fun asSwitchesState(): BooleanArray = state.map { it % 2 == 1 }.toBooleanArray()
            fun isValid(): Boolean = state.none { it < 0 }
            fun isZero(): Boolean = state.all { it == 0 }
            fun isEven(): Boolean = state.all { it % 2 == 0 }
            fun halve(): Joltage = Joltage(state.map { it / 2 }.toIntArray())
            fun addAll(buttonSchematics: Set<Set<Int>>): Joltage = buttonSchematics.fold(this) { acc, button -> acc.add(button) }
            fun removeAll(buttonSchematics: Set<Set<Int>>): Joltage = buttonSchematics.fold(this) { acc, button -> acc.remove(button) }
            fun add(buttonSchematic: Set<Int>): Joltage = Joltage(IntArray(state.size) { if (it in buttonSchematic) state[it] + 1 else state[it] })
            fun remove(buttonSchematic: Set<Int>): Joltage = Joltage(IntArray(state.size) { if (it in buttonSchematic) state[it] - 1 else state[it] })

            override fun equals(other: Any?): Boolean {
                return state.contentEquals((other as? Joltage)?.state ?: return false)
            }

            override fun hashCode(): Int {
                return state.contentHashCode()
            }
        }
    }
}
