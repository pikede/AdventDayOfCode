package twenty6.day11

import AOCPuzzle
import org.aoc.utils.readInput
import java.math.BigInteger

private val quizInput = readInput("twenty6/day11/file")

private fun main() {
    println(Day11.part1()) // 551968297
    println(Day11.part2()) // 153509377631616
}

private object Day11 : AOCPuzzle {
    private val ZERO = BigInteger.ZERO
    private val ONE = BigInteger.ONE
    private val MOD = ONE.shiftLeft(64)
    private val MAX = MOD - ONE

    private val LONG_MIN = BigInteger.valueOf(Long.MIN_VALUE)
    private val TARGET = BigInteger.valueOf(2026L)

    private var acc = 2026L
    override fun part1(): Any {
        for (i in quizInput) {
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

    private data class Range(
        val lo: BigInteger,
        val hi: BigInteger
    )

    private data class Instruction(
        val constant: BigInteger,
        val transform: Char,
        val condition: Char?,
        val threshold: BigInteger?
    )

    private fun signedToUnsigned(value: BigInteger): BigInteger =
        (value - LONG_MIN).mod(MOD)

    private fun parseInstructions(): List<Instruction> {
        return quizInput.map { line ->
            val index = line.indexOf("= ")

            val text = if (index >= 0) {
                line.substring(index + 2).trim()
            } else {
                line.trim()
            }

            val conditionIndex = text.indexOf(" if ")

            val operation = if (conditionIndex >= 0) {
                text.substring(0, conditionIndex)
            } else {
                text
            }

            val conditionText = if (conditionIndex >= 0) {
                text.substring(conditionIndex + 4).trim()
            } else {
                null
            }

            val parts = operation.trim().split(Regex("\\s+"))

            val leftIsAcc = parts[0] == "acc"

            val constant = BigInteger(
                if (leftIsAcc) parts[2] else parts[0]
            ).mod(MOD)

            val transform = when {
                leftIsAcc && parts[1] == "+" -> '+'
                leftIsAcc && parts[1] == "-" -> '-'
                !leftIsAcc && parts[1] == "+" -> '+'
                else -> 'r'
            }

            val condition = conditionText?.let {
                if ('<' in it) '<' else '>'
            }

            val threshold = conditionText?.let {
                signedToUnsigned(
                    BigInteger.valueOf(it.substringAfterLast(' ').trim().toLong())
                )
            }

            Instruction(
                constant = constant,
                transform = transform,
                condition = condition,
                threshold = threshold
            )
        }
    }

    private fun normalize(input: List<Range>): List<Range> {
        if (input.isEmpty()) return emptyList()

        val sorted = input.sortedBy { it.lo }
        val result = ArrayList<Range>()

        var current = sorted[0]

        for (i in 1 until sorted.size) {
            val next = sorted[i]

            if (next.lo <= current.hi + ONE) {
                current = Range(
                    current.lo,
                    current.hi.max(next.hi)
                )
            } else {
                result.add(current)
                current = next
            }
        }

        result.add(current)
        return result
    }

    private fun intersect(
        first: List<Range>,
        second: List<Range>
    ): List<Range> {
        val result = ArrayList<Range>()

        var i = 0
        var j = 0

        while (i < first.size && j < second.size) {
            val a = first[i]
            val b = second[j]

            val lo = a.lo.max(b.lo)
            val hi = a.hi.min(b.hi)

            if (lo <= hi) {
                result.add(Range(lo, hi))
            }

            if (a.hi < b.hi) {
                i++
            } else {
                j++
            }
        }

        return result
    }

    private fun shiftRanges(
        ranges: List<Range>,
        delta: BigInteger
    ): List<Range> {
        val result = ArrayList<Range>()

        val shift = delta.mod(MOD)

        for (range in ranges) {
            val start = (range.lo + shift).mod(MOD)
            val length = range.hi - range.lo
            val end = start + length

            if (end < MOD) {
                result.add(Range(start, end))
            } else {
                result.add(Range(start, MAX))
                result.add(Range(ZERO, end - MOD))
            }
        }

        return normalize(result)
    }

    private fun reflectRanges(
        ranges: List<Range>,
        constant: BigInteger
    ): List<Range> {
        val result = ArrayList<Range>()

        for (range in ranges) {
            val start = (constant - range.hi).mod(MOD)
            val length = range.hi - range.lo
            val end = start + length

            if (end < MOD) {
                result.add(Range(start, end))
            } else {
                result.add(Range(start, MAX))
                result.add(Range(ZERO, end - MOD))
            }
        }

        return normalize(result)
    }

    private fun reverseInstruction(
        target: List<Range>,
        instruction: Instruction
    ): List<Range> {

        val condition = instruction.condition
        val threshold = instruction.threshold

        val inside: List<Range>
        val outside: List<Range>

        when (condition) {
            '<' -> {
                inside = if (threshold!! > ZERO) {
                    listOf(Range(ZERO, threshold - ONE))
                } else {
                    emptyList()
                }

                outside = listOf(Range(threshold, MAX))
            }

            '>' -> {
                inside = if (threshold!! < MAX) {
                    listOf(Range(threshold + ONE, MAX))
                } else {
                    emptyList()
                }

                outside = listOf(Range(ZERO, threshold))
            }

            else -> {
                inside = listOf(Range(ZERO, MAX))
                outside = emptyList()
            }
        }

        // When the condition is false, the instruction does nothing.
        val result = ArrayList<Range>()

        result.addAll(intersect(target, outside))

        // Reverse the arithmetic operation.
        val reversed = when (instruction.transform) {
            '+' -> shiftRanges(
                target,
                -instruction.constant
            )

            '-' -> shiftRanges(
                target,
                instruction.constant
            )

            'r' -> reflectRanges(
                target,
                instruction.constant
            )

            else -> error("Unknown operation")
        }

        result.addAll(intersect(reversed, inside))

        return normalize(result)
    }

    override fun part2(): Any {
        val instructions = parseInstructions()

        // Final accumulator must equal 2026.
        var possible = listOf(
            Range(
                signedToUnsigned(TARGET),
                signedToUnsigned(TARGET)
            )
        )

        // Work backwards through the instructions.
        for (instruction in instructions.asReversed()) {
            possible = reverseInstruction(
                possible,
                instruction
            )

            if (possible.isEmpty()) return ZERO
        }

        // Count every possible initial Long value.
        return possible.fold(ZERO) { total, range ->
            total + range.hi - range.lo + ONE
        }
    }

}