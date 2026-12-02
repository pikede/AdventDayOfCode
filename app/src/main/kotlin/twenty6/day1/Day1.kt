package twenty6.day1

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day1/file")

private fun main() {
    println(Day1.part1()) // 225441216
    println(Day1.part2())  // 62025920
}

private object Day1 : AOCPuzzle {
    var ids = mutableMapOf<Int, Long>()

    init {
        quizInput.forEach { id ->
            val integerFormat = id.toInt()
            ids[integerFormat] = (ids[integerFormat] ?: 0) + 1
        }
        println(ids)
    }

    override fun part1(): Int {
        val top3 = ids.keys.sortedByDescending { ids[it] ?: Long.MIN_VALUE }.take(3)
        return top3[0] * top3[1] * top3[2]
    }

    override fun part2(): Int {
        val top3 = ids.keys.sortedBy { ids[it] ?: Long.MAX_VALUE }.take(3)
        return top3[0] * top3[1] * top3[2]
    }

}