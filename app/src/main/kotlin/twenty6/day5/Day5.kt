package twenty6.day5

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day5/file")

private fun main() {
    println(Day5.part1()) // 26346
    println(Day5.part2()) // 39894698
}

private object Day5 : AOCPuzzle {
    val combinations = mutableSetOf<MutableList<String>>()
    val usableInput = quizInput[0].split(" ")
    val operations = quizInput[0].replace("[", "").replace("]", "").split(" ").map {
        { n: Int -> resolve(it, n) } // reuses number 1
//            when {
//                it.length == 1 -> { n: Int -> if (n == 0) it.toInt() else n * 10 + it.toInt() }
//                it == "bksp" -> { n: Int -> n / 10 }
//                it.startsWith("*") -> { n: Int -> n * it.drop(1).toInt() }
//                it.startsWith("/") -> { n: Int -> n / it.drop(1).toInt() }
//                it == "oct" -> { n: Int -> n.toString(8).toInt() }
//                "->" in it -> { n: Int -> it.split("->").let { (a, b) -> "$n".replace(a, b).toInt() } }
//                else -> error("Unknown operation: $it")
//            }
    }

    override fun part1(): Int {
        buildCombinations(mutableListOf())
        val foundNumbers = mutableSetOf(0)

        combinations.forEach {
            val resolvedValue = resolve(it)
            if (resolvedValue !in foundNumbers) {
                foundNumbers += resolvedValue
            } else {
                0
            }
        }

        return foundNumbers.sum()
    }

    fun String.isNumber(): Boolean? {
        return runCatching {
            this.toInt()
            true
        }.onFailure {
            false
        }.getOrNull()
    }

    fun buildCombinations(current: MutableList<String>) {
        if (current.size > 3) {
            return
        }
        if (current.isNotEmpty()) combinations.add(current.toMutableList())

        for (i in usableInput) {
            current += i
            buildCombinations(current)
            current.removeLast()
        }
    }

    override fun part2(): Int {
        val result = mutableListOf(0)
        val numbers = mutableSetOf(0)

        while (result.isNotEmpty()) {
            val current = result.removeFirst()
            operations.map { operation -> operation(current) }
                .filter { it < 10000 }
                .forEach { numberReached ->
                    if (numberReached !in numbers) {
                        result += numberReached
                        numbers += numberReached
                    }
                }
        }

        return numbers.sum()
    }

    // used for number 1
    private fun resolve(buttons: MutableList<String>): Int {
        var total = StringBuilder()
        total.append(0)
        for (i in buttons) {
            val button = i.replace("[", "").replace("]", "")
            when {
                total.isEmpty() && button == "bksp" -> continue
                button.isNumber() == true -> total.append(button)
                total.isNotEmpty() && button[0] == '*' -> {
                    val number = button.substring(1)
                    val temp = total.toString().toInt() * number.toInt()
                    total.clear()
                    total.append(temp)
                }

                total.isNotEmpty() && button[0] == '/' -> {
                    val number = button.substring(1)
                    val temp = total.toString().toInt() / number.toInt()
                    total.clear()
                    total.append(temp)
                }

                total.isNotEmpty() && button.contains("->") -> {
                    val (left, right) = button.split("->")
                    val temp = total.toString().replace(left, right)
                    total.clear()
                    total.append(temp)
                }

                button == "bksp" -> {
                    total.deleteCharAt(total.lastIndex)
                }

                total.isNotEmpty() && button == "oct" -> {
                    val value = total.toString().toInt()
                    val temp = Integer.toOctalString(value)
                    total.clear()
                    total.append(temp)
                }
            }
        }
        if (total.isEmpty()) return 0
        return total.toString().toInt()
    }

    // used for number 2
    private fun resolve(button: String, current: Int): Int {

        return when {
            button.isNumber() == true -> {
                if (current == 0) button.toInt() else (current * 10) + button.toInt()
            }

            button[0] == '*' -> {
                val number = button.substring(1)
                current * number.toInt()
            }

            button[0] == '/' -> {
                val number = button.substring(1)
                current / number.toInt()
            }

            button.contains("->") -> {
                val (left, right) = button.split("->")
                current.toString().replace(left, right).toInt()
            }

            button == "bksp" -> current / 10
            button == "oct" -> current.toString(8).toInt()
            else -> throw Exception("Unknown shouldn't be here")
        }
    }
}