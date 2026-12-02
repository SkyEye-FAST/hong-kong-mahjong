package top.skyeyefast.hongkong

/** Declared sequences and triplets are open. Both kinds of kong count as declarations. */
enum class GroupType { SEQUENCE, TRIPLET, OPEN_KONG, CONCEALED_KONG }

/**
 * A set identified by its lowest tile [kind] for a sequence, or its repeated kind otherwise.
 * [tiles] lists the physical copies, including the fourth tile of a kong.
 */
data class Group(val type: GroupType, val kind: Int) {
    init {
        require(kind in 0..33) { "Expected a tile kind in 0..33" }
        require(type != GroupType.SEQUENCE || kind < 27 && kind % 9 <= 6) { "Invalid sequence start" }
    }

    val tiles: List<Int>
        get() = when (type) {
            GroupType.SEQUENCE -> listOf(kind, kind + 1, kind + 2)
            GroupType.TRIPLET -> java.util.Collections.nCopies(3, kind)
            GroupType.OPEN_KONG, GroupType.CONCEALED_KONG -> java.util.Collections.nCopies(4, kind)
        }.let { java.util.List.copyOf(it) }

    internal fun contains(tile: Int): Boolean =
        if (type == GroupType.SEQUENCE) tile in kind..kind + 2 else tile == kind
}

/**
 * A snapshot of 13 or 14 structural tiles. Each declared meld contributes three structural tiles
 * and all its physical copies. A kind may occur at most four times across the entire snapshot.
 *
 * Kinds are 1–9 characters (0–8), dots (9–17), bamboo (18–26), East/South/West/North
 * (27–30), and white/green/red dragons (31–33). Declared sequences and triplets are open.
 * Keep undeclared sets, including all four copies of an undeclared kong candidate, in [concealed].
 * Invalid kinds, meld counts, sizes or copy counts throw [IllegalArgumentException].
 */
class Hand @JvmOverloads constructor(concealed: List<Int>, melds: List<Group> = emptyList()) {
    val concealed: List<Int> = java.util.List.copyOf(concealed)
    val melds: List<Group> = java.util.List.copyOf(melds)
    val size: Int get() = concealed.size + 3 * melds.size

    init {
        require(this.melds.size <= 4 && size in 13..14) { "Expected 13/14 structural tiles and at most four melds" }
        counts(this.concealed + this.melds.flatMap { it.tiles })
    }

    internal fun requireSize(expected: Int) {
        require(size == expected) { "Expected $expected structural tiles" }
    }

    internal fun fixedCounts(): IntArray = counts(melds.flatMap { it.tiles })

    internal fun knownCounts(visible: List<Int> = emptyList()): IntArray =
        counts(concealed + melds.flatMap { it.tiles } + visible)
}

/** An arrangement of the concealed tiles of a winning [Hand]. Declared melds remain in the hand. */
sealed interface WinningShape {
    /** Four sets (including the hand's declared melds) and an eye pair. */
    class Regular internal constructor(val pair: Int, groups: List<Group>) : WinningShape {
        /** Undeclared sequences and triplets in deterministic order. */
        val groups: List<Group> = java.util.List.copyOf(groups)
    }

    /** One of each terminal and honor, with [pair] identifying the duplicate. */
    class ThirteenOrphans internal constructor(val pair: Int) : WinningShape
}

/** An improving draw kind and the number of copies outside the hand and known visible tiles. */
data class EffectiveTile(val kind: Int, val remaining: Int)

/** Structural distance and available improving draws, in ascending tile-kind order. */
class HandAnalysis internal constructor(val shanten: Int, effectiveTiles: List<EffectiveTile>) {
    val effectiveTiles: List<EffectiveTile> = java.util.List.copyOf(effectiveTiles)
    val remaining: Int get() = effectiveTiles.sumOf { it.remaining }
}

/** The analysis after discarding one concealed tile of [kind]. */
data class DiscardAnalysis(val kind: Int, val analysis: HandAnalysis)

internal val terminalAndHonorKinds = listOf(0, 8, 9, 17, 18, 26, 27, 28, 29, 30, 31, 32, 33)

internal fun Int.isTerminal(): Boolean = this < 27 && (this % 9 == 0 || this % 9 == 8)

internal fun counts(tiles: List<Int>): IntArray = IntArray(34).also { result ->
    for (kind in tiles) {
        require(kind in 0..33) { "Expected a tile kind in 0..33" }
        require(++result[kind] <= 4) { "A kind has more than four physical copies" }
    }
}
