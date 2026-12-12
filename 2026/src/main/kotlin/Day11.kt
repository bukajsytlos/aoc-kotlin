import kotlin.collections.listOf

class Day11(input: String) : StatefulPuzzle<Long, Long>(input) {
    val instructions = input.lines().map { Instruction.parse(it) }

    override fun solvePart1(): Long = instructions.fold(2026) { acc, instruction -> instruction.eval(acc) }

    override fun solvePart2(): Long = instructions.reversed().fold(listOf(2026L..2026L)) { accs, instruction -> accs.flatMap(instruction::reverseEval).compress() }.sumOf { it.last - it.first + 1 }

    sealed class Instruction {

        data class Add(val value: Long, val condition: Condition?) : Instruction() {
            override fun eval(input: Long): Long = if (condition?.check(input) ?: true) input + value else input
            override fun reverseEval(input: LongRange): List<LongRange>  = (input.first - value..input.last - value).let { range ->
                    condition?.let { condition ->
                        listOf(
                            condition.filter(range),
                            condition.reversed().filter(input)
                        )
                        .filterNot(LongRange::isEmpty)
                    } ?: listOf(range)
            }
        }

        data class Sub(val value: Long, val condition: Condition?) : Instruction() {
            override fun eval(input: Long): Long = if (condition?.check(input) ?: true) value - input else input
            override fun reverseEval(input: LongRange): List<LongRange> = (value - input.last..value - input.first).let { range ->
                    condition?.let { condition ->
                        listOf(
                            condition.filter(range),
                            condition.reversed().filter(input)
                        ).filterNot(LongRange::isEmpty)
                    } ?: listOf(range)
            }
        }

        abstract fun eval(input: Long): Long
        abstract fun reverseEval(input: LongRange): List<LongRange>

        sealed class Condition {
            data class LessThan(val threshold: Long) : Condition() {
                override fun check(value: Long): Boolean = value < threshold
                override fun filter(value: LongRange): LongRange = value.first.. minOf(value.last, threshold - 1)
                override fun reversed(): Condition = GreaterThan(threshold - 1)
            }
            data class GreaterThan(val threshold: Long) : Condition() {
                override fun check(value: Long): Boolean = value > threshold
                override fun filter(value: LongRange): LongRange = maxOf(value.first, threshold + 1)..value.last
                override fun reversed(): Condition = LessThan(threshold + 1)
            }
            abstract fun check(value: Long): Boolean
            abstract fun filter(value: LongRange): LongRange
            abstract fun reversed(): Condition
        }

        companion object {
            fun parse(input: String): Instruction {
                val rhs = input.substringAfter(" = ")
                val ruleCondS = rhs.split(" if ")
                val ruleS = ruleCondS[0]
                val condS = ruleCondS.getOrNull(1)
                val condition = condS?.let { if (it.contains(" > ")) Condition.GreaterThan(it.substringAfter(" > ").toLong())
                else Condition.LessThan(it.substringAfter(" < ").toLong()) }
                return if (ruleS.contains(" + ")) Add(ruleS.substringAfter(" + ").toLong(), condition) else Sub(ruleS.substringBefore(" - ").toLong(), condition)
            }
        }
    }

    private fun List<LongRange>.compress(): List<LongRange> = sortedBy(LongRange::first).fold(mutableListOf()) { compressed, range ->
        val previous = compressed.lastOrNull()
        if (previous == null || previous.last < range.first - 1) compressed.add(range)
        else compressed[compressed.lastIndex] = previous.first..range.last
        compressed
    }
}

