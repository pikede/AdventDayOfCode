package twenty6.day2

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day2/file")

private fun main() {
    println(Day2.part1()) // 3604
    println(Day2.part2()) // 5965
}

private object Day2 : AOCPuzzle {
    override fun part1(): Int {
        return calculateDistance(quizInput[0])
    }

    private fun calculateDistance(input: String): Int{
        val pattern = "roygbv"
        var currentPosChar = 'r'
        return input.sumOf { nextChar ->
            val currentPos = pattern.lastIndexOf(currentPosChar)
            val nextPos = pattern.lastIndexOf(nextChar)
            currentPosChar = nextChar
            if(nextPos <= currentPos){
                nextPos - currentPos + pattern.length
            } else {
                nextPos - currentPos
            }
        }
    }

    override fun part2(): Int {
        // valid very large distances are rvbgyo, rvbygo
        val reorderedString = quizInput[0].toList().sortedBy { "rvbygo".indexOf(it) }.joinToString("")
        println(reorderedString)
        return calculateDistance(reorderedString)
    }
}