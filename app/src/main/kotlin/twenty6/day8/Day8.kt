package twenty6.day8

import AOCPuzzle
import org.aoc.utils.readInput

private fun main() {
    println(Day8.part1()) // hfdwnrcnqcdwnqhf
    println(Day8.part2()) // rchfddcqnrchfnwd
}

private object Day8 : AOCPuzzle {
    // given
//    private const val SEED = "abcde"
//    private const val passWordStart = 60
//    private const val length = 8

    private const val SEED = "hrcqnwdf"
    private const val passWordStart = 1454
    private const val length = 16

    override fun part1(): Any {
        return getThePasswordFor(passWordStart)
    }

    private fun getThePasswordFor(startsAt: Int): String {
        val sb = StringBuilder(SEED)
        var index = 0
        var current = 1
        while (sb.length < startsAt + length) {
            val next = sb.toString().substring(index, index + current).reversed()
            sb.append(next)
            index = current
            current++
        }

        return sb.toString().substring(startsAt - 1, startsAt - 1 + length) // -1 is to account for 0 index
    }

    private fun getThePasswordFor(
        startsAt: Long,
        outputLength: Int
    ): String {
        require(startsAt >= 1L)
        require(outputLength >= 0)

        val seedLength = SEED.length.toLong()

        fun totalLength(k: Long): Long =
            seedLength + k * (k + 1) / 2

        fun charAt(position: Long): Char {
            var p = position

            while (p > seedLength) {
                // Find the first block whose end includes p.
                var low = 1L
                var high = 1L

                while (totalLength(high) < p) {
                    high *= 2
                }

                while (low < high) {
                    val mid = low + (high - low) / 2
                    if (totalLength(mid) >= p) high = mid
                    else low = mid + 1
                }

                val k = low
                val blockStart = totalLength(k - 1) + 1
                val offset = p - blockStart

                // Reverse mapping:
                // source index = (k - 1) + (k - 1 - offset)
                p = 2 * k - 2 - offset + 1
            }

            return SEED[(p - 1).toInt()]
        }

        return buildString(outputLength) {
            repeat(outputLength) { offset ->
                append(charAt(startsAt + offset))
            }
        }
    }

    override fun part2(): Any {
        val buffer = 100000000000000
        return getThePasswordFor(passWordStart + buffer, outputLength = length)
    }
}