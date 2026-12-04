class Day4(input: String) : StatefulPuzzle<Int, Int>(input) {
    val barcodes = input.lines().map { Barcode(it) }

    override fun solvePart1(): Int = barcodes.sumOf { it.getMinimalPatternLength() }

    override fun solvePart2(): Int = Barcode(input.replace("\n", "")).getMinimalPatternLength()

    class Barcode(val v: String) {
        fun getMinimalPatternLength(): Int {
            for (i in 1 ..< v.length) {
                val chunked: List<String> = v.chunked(i)
                (0..<i)
                    .map { j -> chunked.map { it.getOrNull(j) }.filter { it != null && it != '?' }.toSet().size }
                    .firstOrNull { it > 1 }
                    ?: return i
            }
            return v.length
        }
    }
}