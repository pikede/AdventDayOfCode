package twenty6.day4

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day4/file")

private fun main() { // needed help
    println(Day4.part1()) // 8052
    println(Day4.part2()) //
}

private object Day4 : AOCPuzzle {
    override fun part1(): Int {
        return quizInput.sumOf { findLength(it)  }
    }

    fun findLength(barcode: String): Int {
        val distinct =
            buildSet {
                add('?')
                addAll(barcode.asIterable())
            }
                .size - 1

        if (distinct == 0) {
            return 1
        }

        for (length in distinct..barcode.length) {
            val groups = barcode.windowed(length, length, true)

            if (
                (0..groups[0].length).all { i ->
                    val differentColors =
                        buildSet {
                            add('?')
                            groups.forEach { add(it.getOrElse(i) { '?' }) }
                        }
                            .size - 1

                    differentColors <= 1
                }
            ) {
                return length
            }
        }

        throw IllegalStateException("Should not be reached")
    }

    override fun part2(): Int {
        val barcode = buildString { quizInput.forEach { append(it) } }
        return findLength(barcode)
    }
}