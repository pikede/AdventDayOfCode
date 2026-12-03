package twenty6.day3

import AOCPuzzle
import org.aoc.utils.readInput
import utils.Direction
import utils.getValueOf
import utils.isValid

private val quizInput = readInput("twenty6/day3/file").toMutableList()

private fun main() {
    println(Day3.part1())   // 277
    println(Day3.part2())  //
}

private object Day3 : AOCPuzzle {
    override fun part1(): Long {
        var total = 0L
        for (r in quizInput.indices) {
            loop@ for (c in quizInput[r].indices) {
                if(quizInput[r][c] == '.') continue
                if (quizInput[r][c] == '#') {
//                    println("$r,$c")
//                    println(total)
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
//                            val equiDistant =
//                                (down.second == c && right.second == downRight.second) && (down.first == downRight.first && r == right.first)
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

//                        down = Direction.DOWN.y + r to Direction.DOWN.x + c
//                        downRight = Direction.DOWN_RIGHT.y + r to Direction.DOWN_RIGHT.x + c
//                        right = Direction.RIGHT.y + r to Direction.RIGHT.x + c
                    }
                }
            }
        }
        return total
    }

    fun isValid(point: Pair<Int, Int>) =
        point.first in quizInput.indices && point.second in quizInput[point.first].indices


    override fun part2(): Long {
        return 0L
    }
}

// a square is 4 trees equi distant to each other in direction wise
//