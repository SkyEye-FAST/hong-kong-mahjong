package top.skyeyefast.hongkong

/** Structural analysis for HKMA classical mahjong. Faan and flowers are evaluated separately. */
object HongKongMahjong {
    /**
     * All distinct regular and irregular decompositions of a 14-structural-tile hand.
     * Returns an empty list for an incomplete shape. A hand of the wrong size throws.
     */
    @JvmStatic
    fun winningShapes(hand: Hand): List<WinningShape> {
        hand.requireSize(14)
        val tiles = counts(hand.concealed)
        val shapes = mutableListOf<WinningShape>()
        val groups = mutableListOf<Group>()

        fun visit(pair: Int) {
            val first = tiles.indexOfFirst { it > 0 }
            if (first == -1) {
                shapes += WinningShape.Regular(pair, groups)
                return
            }
            // At the same start kind use triplet-before-sequence order to avoid duplicate shapes.
            if (tiles[first] >= 3 && groups.lastOrNull()?.kind != first) {
                tiles[first] -= 3
                groups += Group(GroupType.TRIPLET, first)
                visit(pair)
                groups.removeAt(groups.lastIndex)
                tiles[first] += 3
            }
            if (first < 27 && first % 9 <= 6 && tiles[first + 1] > 0 && tiles[first + 2] > 0) {
                for (kind in first..first + 2) tiles[kind]--
                groups += Group(GroupType.SEQUENCE, first)
                visit(pair)
                groups.removeAt(groups.lastIndex)
                for (kind in first..first + 2) tiles[kind]++
            }
        }

        for (pair in tiles.indices) if (tiles[pair] >= 2) {
            tiles[pair] -= 2
            visit(pair)
            tiles[pair] += 2
        }
        if (hand.melds.isEmpty() && terminalAndHonorKinds.all { tiles[it] > 0 }) {
            terminalAndHonorKinds.firstOrNull { tiles[it] == 2 }?.let { shapes += WinningShape.ThirteenOrphans(it) }
        }
        return java.util.List.copyOf(shapes)
    }

    /**
     * Minimum number of tile copies to draw to reach any legal shape, minus one.
     * Accepts 13 or 14 structural tiles. Complete is −1, ready is 0. Fixed melds constrain
     * the target's copy counts. Other visible copies do not affect structural shanten.
     */
    @JvmStatic
    fun shanten(hand: Hand): Int = Distance.calculate(hand).missing - 1

    /** All winning draw kinds for a 13-structural-tile hand, excluding impossible fifth copies. */
    @JvmStatic
    fun waitingTiles(hand: Hand): Set<Int> {
        val analysis = analyze(hand)
        return if (analysis.shanten == 0) {
            java.util.Collections.unmodifiableSet(analysis.effectiveTiles.mapTo(linkedSetOf()) { it.kind })
        } else {
            emptySet()
        }
    }

    /**
     * Analyzes a 13-structural-tile hand. [visibleTiles] lists additional known physical copies
     * by kind, disjoint from the hand and its reserved melds. Invalid size or copy counts throw.
     */
    @JvmStatic
    @JvmOverloads
    fun analyze(hand: Hand, visibleTiles: List<Int> = emptyList()): HandAnalysis {
        hand.requireSize(13)
        val known = hand.knownCounts(visibleTiles)
        val distance = Distance.calculate(hand)
        val effective = known.indices.filter { known[it] < 4 && distance.improvesWith(it) }
            .map { EffectiveTile(it, 4 - known[it]) }
        return HandAnalysis(distance.missing - 1, effective)
    }

    /**
     * Analyzes the 13-tile hands left by discarding each distinct concealed kind from a
     * 14-structural-tile hand. The discarded copy remains visible. See [analyze] for visibility.
     */
    @JvmStatic
    @JvmOverloads
    fun discards(hand: Hand, visibleTiles: List<Int> = emptyList()): List<DiscardAnalysis> {
        hand.requireSize(14)
        hand.knownCounts(visibleTiles)
        return java.util.List.copyOf(hand.concealed.distinct().sorted().map { kind ->
            val after = hand.concealed.toMutableList().apply { remove(kind) }
            DiscardAnalysis(kind, analyze(Hand(after, hand.melds), visibleTiles + kind))
        })
    }
}
