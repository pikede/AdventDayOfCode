package twenty6.day10

import AOCPuzzle
import org.aoc.utils.readInput
import utils.isValid

private val quizInput = readInput("twenty6/day10/file")

private fun main() {
    println(Day10.part1()) // 36457574400
    println(Day10.part2()) //
}

private object Day10 : AOCPuzzle {
    val directions = mutableListOf(1 to 0, 0 to 1, -1 to 0, 0 to -1)
    val grids = mutableListOf<RobotMovement>()
    val allowed = mutableSetOf('.', 'S')

    init {
        var previousIndex = 0
        for ((index, s) in quizInput.withIndex()) {
            if (s.isEmpty()) {
                val temp = mutableListOf<CharArray>()
                (previousIndex..index - 1).onEach {
                    temp += quizInput[it].toCharArray()
                }
                grids.add(RobotMovement(temp))
                previousIndex = index + 1
            }
        }
        val temp = mutableListOf<CharArray>()
        (previousIndex..quizInput.size - 1).onEach {
            temp += quizInput[it].toCharArray()
        }
        grids.add(RobotMovement(temp))
    }

    override fun part1(): Any {
        return grids.fold(1L) {acc, next -> acc * traverseBfs(next)}
    }

    private fun traverseBfs(graph: RobotMovement): Long {
        val q = mutableListOf<Pair<Int, Int>>().also { it.addAll(graph.robots) }
        val visited = mutableSetOf<Pair<Int, Int>>().also { it.addAll(graph.robots) }
        var counts = mutableListOf<Long>()
        var count = 0L
        while (q.isNotEmpty()) {
            val size = q.size
            loop@for (i in 0 until size) {
                val current = q.removeFirst()
                if (current in graph.shelters) {
                    counts += count
                    graph.shelters.remove(current)
                    graph.grid[current.first][current.second] = '@'
                    continue@loop
                }
                graph.grid[current.first][current.second] = '.'
                for ((r, c) in directions) {
                    val newR = r + current.first
                    val newC = c + current.second
                    val isValid = isValid(newR to newC, graph.grid)
                    if (isValid) {
                        val value = graph.grid[newR][newC]
                        val next = newR to newC
                        if (value in allowed && next !in visited) {
                            q += next
                            visited += next
                        }
                    }
                }
            }
            if (graph.isGameOver()) {
                break
            }
            count++
        }
        return counts.sum()
    }

    override fun part2(): Any {
        return 0
    }

    private fun traverseBfs2(graph: RobotMovement): Long {
        val q = mutableListOf<Pair<Int, Int>>().also { it.addAll(graph.robots) }
        val visited = mutableSetOf<Pair<Int, Int>>().also { it.addAll(graph.robots) }
        var counts = mutableListOf<Long>()
        var count = 0L
        println(q)
        println()
        while (q.isNotEmpty()) {
            val size = q.size
            loop@for (i in 0 until size) {
                val current = q.removeFirst()
                if (current in graph.shelters) {
                    counts += count
                    graph.shelters.remove(current)
                    graph.grid[current.first][current.second] = '@'
                    println("found $current")
                    continue@loop
                }
                graph.grid[current.first][current.second] = '.'
                for ((r, c) in directions) {
                    val newR = r + current.first
                    val newC = c + current.second
                    val isValid = isValid(newR to newC, graph.grid)
                    if (isValid) {
                        val value = graph.grid[newR][newC]
                        val next = newR to newC
                        if (value in allowed && next !in visited) {
                            q += next
                            visited += next
                        }
                    }
                }
            }
            if (graph.isGameOver()) {
                break
            }
//            println(q)
            count++
        }
//        println(graph.shelters)
//        println(graph)
        println("counts  is $counts")
        return counts.sum()
    }
}

data class RobotMovement(val grid: MutableList<CharArray>) {
    val robots = buildList {
        grid.forEachIndexed { row, line ->
            line.forEachIndexed { col, char ->
                if (char == '@') {
                    add(row to col)
                }
            }
        }
    }
    val shelters = buildSet {
        grid.forEachIndexed { row, line ->
            line.forEachIndexed { col, char ->
                if (char == 'S') {
                    add(row to col)
                }
            }
        }
    }.toMutableSet()

    fun isGameOver() = shelters.isEmpty()

    override fun toString(): String {
        val sb = StringBuilder()
        grid.forEach {
            var temp = ""
            it.forEach { temp += it }
            sb.append("$temp\n")
        }
        return sb.toString()
    }
}
//
//robots -> locations
//
//shelters -> locations
//
//robots -> shelter