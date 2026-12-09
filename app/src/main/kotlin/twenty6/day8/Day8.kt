package twenty6.day8

import AOCPuzzle
import org.aoc.utils.readInput

private fun main() {
    println(Day8.part1()) // hfdwnrcnqcdwnqhf
    println(Day8.part2()) // rchfddcqnrchfnwd
}

private object Day8 : AOCPuzzle {
    // given
//    private const val SEED = "abcde"
//    private const val passWordStart = 60
//    private const val length = 8

    private const val SEED = "hrcqnwdf"
    private const val passWordStart = 1454
    private const val length = 16

    override fun part1(): Any {
        return getThePasswordFor(passWordStart)
    }

    private fun getThePasswordFor(startsAt: Int): String {
        val sb = StringBuilder(SEED)
        var index = 0
        var current = 1
        while (sb.length < startsAt + length) {
            val next = sb.toString().substring(index, index + current).reversed()
            sb.append(next)
            index = current
            current++
        }

        return sb.toString().substring(startsAt - 1, startsAt - 1 + length) // -1 is to account for 0 index
    }

    /**
     * Returns the total number of characters after generating
     * the specified number of blocks.
     *
     * Each generated block has an incrementally increasing length:
     * 1 + 2 + 3 + ... + blockNumber.
     */
    private fun getTotalGeneratedLength(
        seedLength: Long,
        blockNumber: Long
    ): Long {
        return seedLength + (blockNumber * (blockNumber + 1) / 2)
    }

    /**
     * Finds the generated block containing a 1-based character position.
     *
     * Uses binary search instead of generating preceding blocks.
     */
    private fun findBlockContaining(
        position: Long,
        seedLength: Long
    ): Long {
        var low = 1L
        var high = 1L

        // Find an upper boundary for the binary search.
        while (getTotalGeneratedLength(seedLength, high) < position) {
            high *= 2
        }

        // Find the first block whose ending position includes the target.
        while (low < high) {
            val middle = low + (high - low) / 2

            if (getTotalGeneratedLength(seedLength, middle) >= position) {
                high = middle
            } else {
                low = middle + 1
            }
        }

        return low
    }

    /**
     * Retrieves a character at a 1-based position without
     * generating the string preceding that position.
     *
     * Each lookup traces the character backwards through
     * the reversed source blocks until reaching the seed.
     */
    private fun getCharacterAt(
        position: Long,
        seed: String
    ): Char {
        var currentPosition = position
        val seedLength = seed.length.toLong()

        while (currentPosition > seedLength) {

            // Identify which generated block contains this character.
            val blockNumber = findBlockContaining(
                position = currentPosition,
                seedLength = seedLength
            )

            // Calculate where this block begins in the generated string.
            val previousLength = getTotalGeneratedLength(
                seedLength = seedLength,
                blockNumber = blockNumber - 1
            )

            // Find the character's zero-based offset within the block.
            val offsetWithinBlock = currentPosition - previousLength - 1

            /*
             * Original algorithm:
             *
             * val next = sb.substring(index, index + current).reversed()
             *
             * At block k:
             * index = k - 1
             * current = k
             *
             * Reversal maps the requested character back to:
             *
             * sourcePosition = 2 * k - 1 - offset
             *
             * Positions here are 1-based.
             */
            currentPosition =
                2 * blockNumber - 1 - offsetWithinBlock
        }

        // The character ultimately comes from the original seed.
        return seed[(currentPosition - 1).toInt()]
    }

    /**
     * Returns a portion of the generated password sequence.
     *
     * startsAt is 1-based.
     * outputLength determines the number of characters returned.
     */
    private fun getThePasswordFor(
        startsAt: Long,
        outputLength: Int,
        seed: String = SEED
    ): String {
        // for sanity
        require(startsAt >= 1L) {
            "startsAt must be positive"
        }

        // for sanity
        require(outputLength >= 0) {
            "outputLength cannot be negative"
        }

        // for sanity
        require(seed.length >= 2) {
            "Seed must contain at least 2 characters"
        }

        if (outputLength == 0) return ""

        // Check for Long overflow before calculating character positions.
        Math.addExact(startsAt, outputLength.toLong() - 1L)

        return buildString(outputLength) {
            repeat(outputLength) { offset ->
                append(
                    getCharacterAt(
                        position = startsAt + offset,
                        seed = seed
                    )
                )
            }
        }
    }

    override fun part2(): Any {
        val buffer = 100000000000000
        return getThePasswordFor(passWordStart + buffer, outputLength = length)
    }
}