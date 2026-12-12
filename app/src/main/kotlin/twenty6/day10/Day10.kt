package twenty6.day10

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day10/file")

private fun main() {
    println(Day10.part1()) // 36457574400
    println(Day10.part2()) // 27 * 24 * 32 * 68* 529 => 745915392 *******
}

private object Day10 : AOCPuzzle {
    val directions = mutableListOf(1 to 0, 0 to 1, -1 to 0, 0 to -1)
    val grids = mutableListOf<RobotMovement>()
    val allowed = mutableSetOf('.', 'S', '@')

    init {
        var previousIndex = 0
        for ((index, s) in quizInput.withIndex()) {
            if (s.isEmpty()) {
                val temp = mutableListOf<String>()
                (previousIndex..index - 1).onEach {
                    temp += quizInput[it]
                }
                grids.add(RobotMovement(temp))
                previousIndex = index + 1
            }
        }
        val temp = mutableListOf<String>()
        (previousIndex..quizInput.size - 1).onEach {
            temp += quizInput[it]
        }
        grids.add(RobotMovement(temp))
    }

    // used in part 1
    fun RobotMovement.isGameOver() = shelters.isEmpty()

    override fun part1(): Any {
        return grids.fold(1L) { acc, next -> acc * traverseBfs(next) }
    }

    private fun traverseBfs(graph: RobotMovement): Long {
        val q = mutableListOf<Pair<Int, Int>>().also { it.addAll(graph.robots) }
        val visited = mutableSetOf<Pair<Int, Int>>().also { it.addAll(graph.robots) }
        var counts = mutableListOf<Long>()
        var count = 0L
        while (q.isNotEmpty()) {
            val size = q.size
            loop@ for (i in 0 until size) {
                val current = q.removeFirst()
                if (current in graph.shelters) {
                    counts += count
                    graph.shelters.remove(current)
                    continue@loop
                }
                for ((r, c) in directions) {
                    val newR = r + current.first
                    val newC = c + current.second
                    val isValid = newR in graph.grid.indices && newC in graph.grid[newR].indices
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
        return grids.fold(1L) { acc, next ->
            val timeTaken = next.solve()
            acc * timeTaken
        }
    }

    data class RobotMovement(
        val grid: List<String>
    ) {
        private val rows = grid.size
        private val cols = grid.firstOrNull()?.length ?: 0
        private val cellCount = rows * cols

        // used in part 1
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
        // end part 1

        private val robotCount: Int
        private val initialState: LongArray

        companion object {
            private const val BITS = 14
            private const val MASK = (1 shl BITS) - 1
            private const val TABLE_SIZE = 100_000
            private const val INF = Int.MAX_VALUE / 4
        }

        private val nextCell: Array<IntArray>
        private val distances: Array<IntArray>
        private val wordCount: Int

        init {
            require(rows > 0 && cols > 0) {
                "Grid must not be empty"
            }
            require(grid.all { it.length == cols }) {
                "Grid must be rectangular"
            }
            require(cellCount <= (1 shl BITS)) {
                "Grid is too large for 14-bit positions"
            }

            val robots = ArrayList<Int>()
            val shelters = ArrayList<Int>()

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    when (grid[r][c]) {
                        '@' -> robots.add(r * cols + c)
                        'S' -> shelters.add(r * cols + c)
                    }
                }
            }

            require(robots.isNotEmpty()) {
                "Grid must contain at least one robot"
            }
            require(shelters.isNotEmpty()) {
                "Grid must contain at least one shelter"
            }

            robotCount = robots.size
            wordCount = (robotCount + 3) / 4

            robots.sort()
            initialState = encode(robots.toIntArray())

            // Precompute movement destinations.
            // A blocked movement leaves the robot in its current cell.
            nextCell = Array(cellCount) { IntArray(4) }

            for (pos in 0 until cellCount) {
                val r = pos / cols
                val c = pos % cols

                for (d in 0 until 4) {
                    val nr = r + when (d) {
                        0 -> -1
                        1 -> 1
                        else -> 0
                    }

                    val nc = c + when (d) {
                        2 -> -1
                        3 -> 1
                        else -> 0
                    }

                    nextCell[pos][d] =
                        if (
                            nr in 0 until rows &&
                            nc in 0 until cols &&
                            grid[nr][nc] != '#'
                        ) {
                            nr * cols + nc
                        } else {
                            pos
                        }
                }
            }

            // Multi-source BFS: distance from every cell to its
            // nearest shelter.
            distances = Array(cellCount) { IntArray(1) }

            val dist = IntArray(cellCount) { INF }
            val queue = IntArray(cellCount)
            var head = 0
            var tail = 0

            for (s in shelters) {
                dist[s] = 0
                queue[tail++] = s
            }

            while (head < tail) {
                val pos = queue[head++]
                val nextDistance = dist[pos] + 1

                for (d in 0 until 4) {
                    val next = nextCell[pos][d]

                    if (next != pos && dist[next] == INF) {
                        dist[next] = nextDistance
                        queue[tail++] = next
                    }
                }
            }

            // Replace the temporary array with the computed distances.
            for (i in dist.indices) {
                distances[i][0] = dist[i]
            }
        }

        private fun encode(positions: IntArray): LongArray {
            val result = LongArray(wordCount)

            for (i in positions.indices) {
                val word = i / 4
                val shift = (i % 4) * BITS

                result[word] =
                    result[word] or (positions[i].toLong() shl shift)
            }

            return result
        }

        private fun getPosition(state: LongArray, index: Int): Int {
            val word = state[index / 4]
            val shift = (index % 4) * BITS

            return ((word ushr shift) and MASK.toLong()).toInt()
        }

        private fun heuristic(state: LongArray): Int {
            var result = 0

            for (i in 0 until robotCount) {
                val pos = getPosition(state, i)
                val distance = distances[pos][0]

                if (distance == INF) return INF

                if (distance > result) {
                    result = distance
                }
            }

            return result
        }

        // Move every robot in the same direction simultaneously.
        // Robots are sorted so interchangeable robots share one state.
        private fun move(state: LongArray, direction: Int): LongArray {
            val positions = IntArray(robotCount)

            for (i in 0 until robotCount) {
                val pos = getPosition(state, i)
                positions[i] = nextCell[pos][direction]
            }

            positions.sort()

            return encode(positions)
        }

        private fun isGoal(state: LongArray): Boolean {
            return heuristic(state) == 0
        }

        private class TranspositionTable(
            private val capacity: Int,
            private val wordCount: Int
        ) {
            private val hashes = LongArray(capacity)
            private val depths = IntArray(capacity) { Int.MAX_VALUE }
            private val states = LongArray(capacity * wordCount)

            fun clear() {
                depths.fill(Int.MAX_VALUE)
            }

            fun shouldPrune(state: LongArray, depth: Int): Boolean {
                var hash = -3750763034362895579L

                for (word in state) {
                    hash = (hash xor word) * 1099511628211L
                }

                val slot = Math.floorMod(hash, capacity.toLong()).toInt()
                val offset = slot * wordCount

                if (
                    depths[slot] != Int.MAX_VALUE &&
                    hashes[slot] == hash
                ) {
                    var equal = true

                    for (i in 0 until wordCount) {
                        if (states[offset + i] != state[i]) {
                            equal = false
                            break
                        }
                    }

                    if (equal) {
                        if (depths[slot] <= depth) return true

                        depths[slot] = depth
                        return false
                    }
                }

                hashes[slot] = hash
                depths[slot] = depth

                for (i in 0 until wordCount) {
                    states[offset + i] = state[i]
                }

                return false
            }
        }

        private data class Candidate(
            val state: LongArray,
            val heuristic: Int,
            val direction: Int
        )

        private val table = TranspositionTable(TABLE_SIZE, wordCount)

        private fun search(
            state: LongArray,
            depth: Int,
            bound: Int
        ): Int {
            val h = heuristic(state)
            val f = depth + h

            if (f > bound) return f
            if (h == 0) return -1

            if (table.shouldPrune(state, depth)) {
                return INF
            }

            val candidates = ArrayList<Candidate>(4)

            for (direction in 0 until 4) {
                val next = move(state, direction)

                if (next.contentEquals(state)) continue

                val nextH = heuristic(next)
                if (nextH == INF) continue

                candidates.add(
                    Candidate(next, nextH, direction)
                )
            }

            // Try the direction with the lowest heuristic first.
            candidates.sortBy { it.heuristic }

            var minimum = INF

            for (candidate in candidates) {
                val result = search(
                    candidate.state,
                    depth + 1,
                    bound
                )

                if (result == -1) {
                    return -1
                }

                if (result < minimum) {
                    minimum = result
                }
            }

            return minimum
        }

        fun solve(): Int {
            if (isGoal(initialState)) return 0

            var bound = heuristic(initialState)

            if (bound == INF) return -1

            while (bound < INF) {
                table.clear()

                val result = search(
                    initialState,
                    0,
                    bound
                )

                if (result == -1) {
                    return bound
                }

                if (result == INF) {
                    return -1
                }

                bound = result
            }

            return -1
        }
    }
}
