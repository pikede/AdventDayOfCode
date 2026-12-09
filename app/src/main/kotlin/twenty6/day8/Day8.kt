package twenty6.day8

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day7/file")

private fun main() {
    println(Day8.part1()) // hfdwnrcnqcdwnqhf
    println(Day8.part2()) //
}

private object Day8 : AOCPuzzle {
    /*private const val SEED = "abcde"
    private const val passWordStart = 60
    private const val length = 8*/

    private const val SEED = "hrcqnwdf"
    private const val passWordStart = 1454
    private const val length = 16

    override fun part1(): Any {
        var sb = StringBuilder(SEED)
        var index = 0
        var current = 1
        while (sb.length < passWordStart + length) {
            val next = sb.toString().substring(index, index + current).reversed()
            sb.append(next)
            println("$current -> $next")
            index = current
            current++
        }
        println(sb)
        return sb.toString().substring(passWordStart-1, passWordStart-1 + length)
    }

    override fun part2(): Any {
        return 0 - 1
        TODO("Not yet implemented")
    }
}