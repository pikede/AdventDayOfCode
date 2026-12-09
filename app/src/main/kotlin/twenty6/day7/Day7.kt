package twenty6.day7

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day7/file")

private fun main() {
    println(Day7.part1()) // 15286,14726
    println(Day7.part2()) //
}

private object Day7 : AOCPuzzle {
    val graph = mutableMapOf<String, Point>()

    init {
        quizInput.forEach { coordinateLine ->
            val split = coordinateLine.split(" ")
            val point = split.first()
            if (coordinateLine.contains("at")) {
                val (x, y) = split.last().split(',').map { it.toInt() }
                graph[point] = Point.At(x, y)
            }
            if (coordinateLine.contains("from")) {
                val source = split.last()
                val (xDelta, yDelta) = split[2].split(',').map { it.toInt() }
                graph[point] = Point.From(xDelta, yDelta, source)
            }
            if (coordinateLine.contains("between")) {
                graph[point] = Point.Between(point1 = split[3], point2 = split.last())
            }
        }
    }

    override fun part1(): Any {
        val visited = mutableSetOf<String>()
        graph.filter { it.value is Point.At }.onEach {
            checkLocationDFS(start = it.key, visited)
        }

        return graph["SHOVEL"]!!.getCoordinates() ?: "Not found"
    }

    /*fun checkLocationBFS(start: Int): Int {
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
    }*/

    fun checkLocationDFS(start: String, visited: MutableSet<String>) {
        if (start in visited || graph[start]!!.getCoordinates() == null) return
        visited += start
        val startX = graph[start]?.getCoordinates() ?: return

        // from
        graph.filter {
            (it.value as? Point.From)?.source == start && it.value.getCoordinates() == null && it.key !in visited
        }.onEach {
//            println("from $it")
            if (it.value.getCoordinates() != null) return@onEach
            val point = it.value as? Point.From ?: return@onEach
            point.x = point.xDelta + startX.first
            point.y = point.yDelta + startX.second
            graph[it.key] = point
//            println("checking $point")
            checkLocationDFS(it.key, visited)
        }

        graph.filter { it.value is Point.Between && it.value.getCoordinates() == null }.filter {
            val left = (it.value as? Point.Between)?.point1
            val right = (it.value as? Point.Between)?.point2

            (left == start || right == start) &&
            (left in visited && right in visited) &&
                    (graph[left]!!.getCoordinates() != null && graph[right]!!.getCoordinates() != null)
                    && it.key !in visited
        }.onEach {
//            println("between $it")
            if (it.value.getCoordinates() != null) return@onEach
            val point = it.value as? Point.Between ?: return@onEach
            val source = point.point1
            val destination = point.point2
            val sourceCoordinate = graph[source]!!.getCoordinates()
            val destinationCoordinate = graph[destination]!!.getCoordinates()
            if (sourceCoordinate != null && destinationCoordinate != null) {
                point.x = (sourceCoordinate.first + destinationCoordinate.first) / 2
                point.y = (sourceCoordinate.second + destinationCoordinate.second) / 2
//                println("checking ${it.key}  $point")
                graph[it.key] = point
                checkLocationDFS(it.key, visited)
            } else {
                return@onEach
            }
        }

    }

    override fun part2(): Any {
        val visited = mutableSetOf<String>()
        graph.filter { it.value.getCoordinates() != null }.onEach {
            checkLocationDFS(start = it.key, visited)
        }
//        PVDV
        println(graph["PVDV"])
        println(graph["CD"])
        println(graph["PCH"])
        println(graph["FTH"])


        return graph["X"] ?: "Not found"
    }
}

sealed interface Point {
    fun getCoordinates(): Pair<Int, Int>?
    data class Between(val point1: String, val point2: String) : Point {
        var x: Int? = null
        var y: Int? = null
        override fun getCoordinates(): Pair<Int, Int>? {
            if (x != null && y != null) {
                return x!! to y!!
            }
            return null
        }

        override fun toString(): String {
            return "x: $x y: $y point1: $point1 point2 $point2"
        }
    }

    data class At(val x: Int, val y: Int) : Point {
        override fun getCoordinates(): Pair<Int, Int> {
            return x to y
        }
    }

    data class From(val xDelta: Int, val yDelta: Int, val source: String) : Point {
        var x: Int? = null
        var y: Int? = null
        override fun getCoordinates(): Pair<Int, Int>? {
            if (x != null && y != null) return x!! to y!!
            return null
        }

        override fun toString(): String {
            return "x: $x y: $y xdelta: $xDelta $yDelta: $yDelta source $source"
        }
    }
}
// at starting exact (x, y)
// between needs both pointA  | pointB in the middle
// from (x, y) to Z
// start using an at then add other found locations