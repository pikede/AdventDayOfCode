package twenty6.day4

import AOCPuzzle
import org.aoc.utils.readInput

private val quizInput = readInput("twenty6/day4/file")

private fun main() { // needed help
    println(Day4.part1()) // 8052
    println(Day4.part2()) //
}

private object Day4 : AOCPuzzle {
    val colors = "roygbv"
    override fun part1(): Int {
        var total = 0
        return quizInput.sumOf { findLength(it)  }

       /* for (barcode in quizInput) {
            if (barcode.hasNoIllegibleColors() && barcode.isUnique()) {

                total += barcode.length
            } else if (barcode.hasNoIllegibleColors()) {

                total += getInstructionLength(barcode)
            } else {
                // buildIllegible colors and getInstructionLength.
                if (barcode.isAllIllegible()) {
                    println("allillegible")
                    total += 1
                } else {
                    val all = mutableSetOf<String>()
                    println("some illegible")
                    buildIllegalColors(barcode, all)
                    val matchingValidBarcodes = all.filter { it.length == barcode.length }.toSet()

                    total += minMatchingValidBarcode(barcode, matchingValidBarcodes)
                }
            }
        }
        return total*/
    }

    fun findLength(barcode: String): Int {
        val distinct =
            buildSet {
                add('?')
                addAll(barcode.asIterable())
            }
                .size - 1

        if (distinct == 0) {
            return 1
        }

        for (length in distinct..barcode.length) {
            val groups = barcode.windowed(length, length, true)

            if (
                (0..groups[0].length).all { i ->
                    val differentColors =
                        buildSet {
                            add('?')
                            groups.forEach { add(it.getOrElse(i) { '?' }) }
                        }
                            .size - 1

                    differentColors <= 1
                }
            ) {
                return length
            }
        }

        throw IllegalStateException("Should not be reached")
    }

    private fun minMatchingValidBarcode(barcode: String, all: Set<String>): Int {
        var min = barcode.length
        var built = barcode
        for (i in all) {
            val found = getInstructionLength(i)
            if (min >= found) {
                min = found
                built = i
            }
        }
        println("$barcode ->  $built    ->  $min")
        return min
    }

    fun buildIllegalColors(current: String, all: MutableSet<String>) {
        all.add("")
        val currentSet = mutableSetOf<String>()
        val totalSet = mutableSetOf<String>()
        currentSet.add("")

        for (i in current) {
            if (i != '?') {
                for (temp in currentSet) {
                    totalSet.add(temp + i)
                }
            } else {
                for (temp in currentSet) { // kg, gk,
                    for (i in colors) { // kgr, gkr
                        totalSet.add(temp + i)
                    }
                }
            }
            currentSet.clear()
            currentSet.addAll(totalSet)
            totalSet.clear()
        }
        all.clear()
        all.addAll(currentSet.filter { it.length == current.length })
    }

    fun String.isAllIllegible() = this.all { it == '?' }

    fun String.hasNoIllegibleColors() = this.none { it == '?' }

    fun getInstructionLength(target: String): Int {
        if (target.isUnique()) return target.length
        if (target.toSet().size == 1) return 1
        val instructionRequired = target.getUniqueSequenceMinInstructions()

        val length = instructionRequired.length
        return length
    }

    fun String.getUniqueSequenceMinInstructions(): String {
        var end = 0
        val map = mutableMapOf<String, String>()
        var remainingLength = this.length

        while (end < this.length) {
            var built = this.substring(0, end + 1)
            var remaining = this.replace(built, "")

//            println("$built  -->  $remaining ${built.startsWith(remaining)}     -> ${remainingLength >= remaining.length}")
            if (remainingLength >= remaining.length && built.startsWith(remaining)) {
                remainingLength = minOf(remaining.length, remainingLength)
                map[built] = remaining
            }
            end++
        }

        val matching = map.filter { it.key.startsWith(it.value) && it.value.isNotEmpty() }
        if (matching.isEmpty()) return this
        val temp = matching.minBy { it.key.length }


        return temp.key
    }

    fun String.isUnique() = this.toSet().size == this.length

    override fun part2(): Int {
        return 0
    }
}


// rgbrgb
// r -> gbgb
// rg-> bbr
// rgb -> r


// miniomum colors count
// repeatign patterns
// if all chars are unique i.e. with no ? -> total length of string

// if no ? character are duplicated -> minimum repeated sequence to build most of the string
// count how many times a sequence of string appears in a string with a sliding window
// split on a length of string. if empty or the remaining chars in teh string is less than it.split
// return the color control split string length

// if non repeated appears after repeated print this one out and handle edge case


// ? ->
// for each ? replace it with a different color, when no ? in the string... after building,
// after building  run that against the no ?, characters algoritghm
// fill with existing characters in the given barcode to build and split