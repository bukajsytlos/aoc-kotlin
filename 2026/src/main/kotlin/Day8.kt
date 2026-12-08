import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sqrt

class Day8(input: String) : StatefulPuzzle<String, String>(input) {
    val seed = input.lines()[0].substringAfter("Seed: ")
    val passStart = input.lines()[1].substringAfter("Password start: ").toLong() - 1L
    val passLength = input.lines()[2].substringAfter("Password length: ").toInt()

    override fun solvePart1(): String = findPassword(passStart)

    override fun solvePart2(): String = findPassword(passStart + 10.toDouble().pow(14).toLong())

    fun findPassword(start: Long): String {
        var password = ""
        for (i in start ..< start + passLength) {
            password += findSeedLetterFrom(i)
        }
        return password
    }

    fun findSeedLetterFrom(i: Long): Char {
        var seedIndex = i
        while (seedIndex >= seed.length) {
            val step = floor((1 + sqrt((1 + 4 * 2 * (seedIndex - seed.length)).toDouble())) / 2).toLong()
            seedIndex = 2 * (step - 1) - seedIndex + seed.length + (step - 1) * step / 2
        }
        return seed[seedIndex.toInt()]
    }
}


