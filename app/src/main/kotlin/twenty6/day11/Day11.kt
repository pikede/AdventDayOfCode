package twenty6.day11

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day11/file")

private fun main() {
    println(Day11.part1()) // 551968297
    println(Day11.part2()) //
}

private object Day11 : AOCPuzzle {
    // <, >
    //
    private var acc = 2026L
    override fun part1(): Any {
        for (i in quizInput){
            val operation = i.indexOf("= ")
            i.substring(operation + 1).trim().accumulate()
        }
        return acc
    }

    private fun String.accumulate() {
        when {
            this.contains('>') || this.contains('<') -> {
                // acc + 48 if acc < 460
                var isRequired = false
                val (operation, condition) = this.split(" if ")
                if (condition.contains('<')) {
                    // less than
                    val temp = condition.split(" < ").last().toLong()
                    isRequired = acc < temp
                } else {
                    // greater than
                    val temp = condition.split(" > ").last().toLong()
                    isRequired = acc > temp
                }
                if (!isRequired) return
                val (left, middle, right) = operation.split(" ")
                val sign = if (middle == "+") 1 else -1
                val isACCLeft = left == "acc"
                if (isACCLeft) {
                    acc += (sign * right.toLong())
                } else {
                    acc = left.toLong() + (sign * acc)
                }
            }

            else -> { // + or minus
                val (left, middle, right) = this.split(" ")
                println("left: $left middle $middle right $right")
                val sign = if (middle == "+") 1 else -1
                val isACCLeft = left == "acc"
                if (isACCLeft) {
                    acc += (sign * right.toLong())
                } else {
                    acc = left.toLong() + (sign * acc)
                }
            }
        }
    }

    override fun part2(): Any {
        return -9
    }
}