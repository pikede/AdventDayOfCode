package twenty6.day2

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day2/file")

private fun main() {
    println(Day2.part1()) // 3604
    println(Day2.part2()) //
}

private object Day2 : AOCPuzzle {
    val colors = charArrayOf('r', 'o', 'y', 'g', 'b', 'v')

    override fun part1(): Long {
        var index = 0
        var total = 0L
        var distance = 0
        for (targetColor in quizInput[0]) {
            if (index == colors.size) index = 0
            while (index in colors.indices) {
                if (targetColor != colors[index]) {
                    index++
                    distance++
                } else {
                    total += distance
                    distance++
                    index++
                    println("$targetColor is $distance")
                    if (index == colors.size) index = 0
                    break
                }
                if (index == colors.size) index = 0
            }
            distance = 1
        }
        return total
    }

    override fun part2(): Long {
        return 0
    }
}