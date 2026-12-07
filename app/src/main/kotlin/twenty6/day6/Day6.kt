package twenty6.day6

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day6/file")

private fun main() {
    println(Day6.part1()) // 787
    println(Day6.part2()) //
}

private object Day6 : AOCPuzzle {
    val graph = mutableMapOf<Int, MutableList<Int>>()
    val allLocations = mutableSetOf<Int>()

    init {
        quizInput.forEach { line ->
            val (originString, destinations) = line.split("-")
            val locations = destinations.split(",").map { it.toInt() }
            val origin = originString.toInt()
            graph[origin] = graph.getOrDefault(origin, mutableListOf()).also { it.addAll(locations) }
            locations.forEach { destination ->
                graph[destination] = graph.getOrDefault(destination, mutableListOf()).also { it.add(origin) }
            }
            allLocations.addAll(locations)
            allLocations.add(origin)
        }
        println(graph)
    }

    override fun part1(): Any {
        val max = graph.minBy {
            val count = checkLocationBFS(it.key)
            count
        }.key
        return max
    }

    fun checkLocationBFS(start: Int): Int {
        val q = mutableListOf(start)
        var count = 1
        val visited = mutableListOf<Int>()

        while (q.isNotEmpty()) {
            val size = q.size
            for (i in 0 until size) {
                val node = q.removeFirst()
                visited += node
                graph[node]?.forEach { nextLocation ->
                    if (nextLocation !in visited) {
                        q += nextLocation
                        visited += nextLocation
                    }
                }
            }
            count++
        }
        return count
    }

    fun checkLocationDFS(start: Int, visited: MutableSet<Int>) {
        if (start in visited) return
        visited += start
        graph[start]?.forEach { nextLocation ->
            checkLocationDFS(nextLocation, visited)
        }
    }

    override fun part2(): Any {
        return 0
    }
}

