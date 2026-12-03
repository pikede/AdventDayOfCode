package twenty6.day3

import AOCPuzzle
import org.aoc.utils.readInput
import utils.getValueOf
import utils.isValid

private val quizInput = readInput("twenty6/day3/file").toMutableList()

private fun main() {
    println(Day3.part1())   // 277
    println(Day3.part2())  //  1103 (needed help)
}

private object Day3 : AOCPuzzle {
    val points = buildList {
        quizInput.mapIndexed { row, line ->
            line.forEachIndexed { col, item ->
                if (item == '#') {
                    add(col to row)
                }
            }
        }
    }

    override fun part1(): Long {
        var total = 0L
        for (r in quizInput.indices) {
            loop@ for (c in quizInput[r].indices) {
                if(quizInput[r][c] == '.') continue
                if (quizInput[r][c] == '#') {
                    var down =  r + 1 to  c
                    var downRight =  r +1 to c + 1
                    var right =  r to  c + 1
                    var isValid = isValid(down, quizInput) && isValid(right, quizInput) && isValid(downRight, quizInput)
                    while (isValid) {
                        if (isValid) {
                            val downValue = quizInput.getValueOf(down.first, down.second)
                            val rightValue = quizInput.getValueOf(right.first, right.second)
                            val downRightValue = quizInput.getValueOf(downRight.first, downRight.second)
                            val allTrees = downValue == '#' && rightValue == '#' && downRightValue == '#'
                            if (allTrees ) {
                                total++
                            }
                        } else {
                            continue@loop
                        }
                        down =  down.first + 1 to  c
                        downRight =  downRight.first +1 to downRight.second + 1
                        right =  right.first to  right.second + 1
                        isValid = isValid(down, quizInput) && isValid(right, quizInput) && isValid(downRight, quizInput)
                    }
                }
            }
        }

        return total
    }


    override fun part2(): Long {
        var total = 0L
        for (p1 in points.indices) {
            val (x1, y1) = points[p1]
            for (p2 in (p1 + 1)..points.lastIndex) {
                val (x2, y2) = points[p2]
                val dx = x2 - x1
                val dy = y2 - y1

                // rotate (dx, dy) by +90 degrees -> -dy, dx
                val c1 = (x1 - dy) to (y1 + dx)
                val d1 = (x2 - dy) to (y2 + dx)
                if(c1 in points && d1 in points){
                    total++
                }

                // rotate (dx, dy) by -90 degrees -> dy, -dx
                val c2 = (x1 + dy) to (y1 - dx)
                val d2 = (x2 + dy) to (y2 - dx)
                if(c2 in points && d2 in points){
                    total++
                }
            }
        }

        // Each of the 4 edges of a square is visited once across all pairs, so divided by 4!
        return total / 4
    }
}
