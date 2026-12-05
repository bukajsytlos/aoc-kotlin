class Day5(input: String) : StatefulPuzzle<Int, Int>(input) {
    val instructions = input.split(" ").map { Instruction.parse(it) }

    override fun solvePart1(): Int = instructions.flatMap { i1 ->
        instructions.flatMap { i2 ->
            instructions.map { i3 ->
                i1(i2(i3(0)))
            }
        }
    }.distinct().sum()

    override fun solvePart2(): Int {
        val distinctNumbers = mutableSetOf<Int>()
        val instructionNumSet = ArrayDeque(instructions.map { 0 to it})
        while (instructionNumSet.isNotEmpty()) {
            val (num, instruction) = instructionNumSet.removeFirst()
            val value = instruction(num)
            if (value !in distinctNumbers && value < 10000) {
                distinctNumbers.add(value)
                instructionNumSet.addAll(instructions.map { value to it})
            }
        }
        return distinctNumbers.sum()
    }

    sealed class Instruction {
        class Divide(val v: Int): Instruction() {
            override fun invoke(v: Int): Int = v / this.v
        }
        class Multiply(val v: Int): Instruction() {
            override fun invoke(v: Int): Int = v * this.v
        }
        class Append(val v: Int): Instruction() {
            override fun invoke(v: Int): Int = v * 10 + this.v
        }
        data object Oct : Instruction() {
            override fun invoke(v: Int): Int = v.toString(8).toInt()
        }
        class Replace(val from: Int, val to: Int): Instruction() {
            override fun invoke(v: Int): Int = v.toString().replace(from.toString(), to.toString()).toInt()
        }

        abstract operator fun invoke(v: Int): Int

        companion object {
            fun parse(definition: String): Instruction {
                val instructionText = definition.substring(1, definition.length - 1)
                return when {
                    instructionText == "oct" -> Oct
                    instructionText == "bksp" -> Divide(10)
                    instructionText.startsWith("*") -> Multiply(instructionText.substring(1).toInt())
                    instructionText.startsWith("/") -> Divide(instructionText.substring(1).toInt())
                    instructionText.contains("->") -> Replace(instructionText.substringBefore("->").toInt(), instructionText.substringAfter("->").toInt())
                    else -> Append(instructionText.toInt())
                }
            }
        }
    }
}