package top.skyeyefast.hongkong

import top.skyeyefast.hongkong.Pattern.*

/** HKMA faan evaluation and the 100/底半辣上 conversion table. */
object HongKongScoring {
    /**
     * Scores 14 structural tiles with [winningTile] already in [Hand.concealed]. Returns null if
     * no eligible shape exists, including an ordinary hand robbing a concealed kong. A complete
     * hand below three faan returns its score with [HongKongScore.meetsMinimum] false.
     *
     * [flowers] contains the distinct physical bonuses held separately from the hand, including
     * any flowers retained after passing a flower win. Inconsistent tile or event inputs throw
     * [IllegalArgumentException]. Only the host can verify the opponent's kong or the opening deal.
     */
    @JvmStatic
    @JvmOverloads
    fun score(hand: Hand, winningTile: Int, context: WinContext, flowers: Set<Flower> = emptySet()): HongKongScore? {
        hand.requireSize(14)
        require(winningTile in hand.concealed) { "The winning tile must be in the concealed hand" }
        require(context.flowerRule || flowers.isEmpty()) { "Holding flowers requires the flower rule" }
        val kongs = hand.melds.count { it.type == GroupType.OPEN_KONG || it.type == GroupType.CONCEALED_KONG }
        require(context.kongReplacement.consecutiveKongs <= kongs) { "The draw requires more kongs than declared" }
        val robbed = context.method == WinMethod.ROB_ADDED_KONG || context.method == WinMethod.ROB_CONCEALED_KONG
        if (robbed) require(hand.knownCounts()[winningTile] == 1) { "The opponent holds the other three copies" }

        val selfDraw = context.method == WinMethod.SELF_DRAW
        val shapes = HongKongMahjong.winningShapes(hand)
        var best: HongKongScore? = null
        for (shape in shapes) {
            if (context.method == WinMethod.ROB_CONCEALED_KONG && shape !is WinningShape.ThirteenOrphans) continue
            val awards = Awards()
            if (selfDraw) awards.add(SELF_DRAW)
            if (robbed) awards.add(ROBBING_A_KONG)
            drawAwards(awards, context)
            if (context.flowerRule) {
                if (flowers.isEmpty()) awards.add(NO_FLOWERS)
                awards.add(SEAT_FLOWER, flowers.count { it.number == context.seatWind - 26 })
                val seasons = flowers.count { it.season }
                awards.add(COMPLETE_FLOWER_SET, seasons / 4 + (flowers.size - seasons) / 4)
            } else if (hand.melds.isEmpty()) {
                awards.add(CONCEALED_HAND)
            }
            if (hand.melds.isEmpty() && !context.eastDeclaredConcealedKong) {
                when (context.opening) {
                    OpeningWin.INITIAL_EAST_HAND -> awards.add(HEAVENLY_HAND)
                    OpeningWin.EAST_FIRST_DISCARD -> awards.add(EARTHLY_HAND)
                    OpeningWin.NONE -> Unit
                }
            }
            val group = when (shape) {
                is WinningShape.ThirteenOrphans -> {
                    awards.add(THIRTEEN_ORPHANS)
                    null
                }
                is WinningShape.Regular -> {
                    // An eye placement preserves every concealed triplet. Other placements within
                    // this decomposition have identical faan, except when they open a triplet.
                    val index = if (shape.pair == winningTile) null else shape.groups.indexOfFirst { it.contains(winningTile) }
                    regularAwards(awards, hand, shape, winningTile, context, kongs, index)
                    index
                }
            }
            val candidate = awards.result(shape, group)
            if (best == null || candidate.rawFaan > best.rawFaan) best = candidate
        }
        return best
    }

    /**
     * Scores an immediate flower claim, including a caller-certified deferred opening claim
     * under Flower Wins §4. Requires the flower rule and a self-draw context. Fewer than seven
     * distinct flowers return null. The host certifies the declaration and supplement history.
     */
    @JvmStatic
    fun scoreFlowerWin(flowers: Set<Flower>, context: WinContext): HongKongScore? {
        require(context.flowerRule && context.method == WinMethod.SELF_DRAW) { "Flower wins require a flower-rule self-draw" }
        if (flowers.size < 7) return null
        val awards = Awards()
        awards.add(if (flowers.size == 7) SMALL_FLOWER_WIN else BIG_FLOWER_WIN)
        drawAwards(awards, context)
        return awards.result(null, null)
    }

    /** Converts final eligible faan (3 through 10) into table amounts. Out-of-range values throw. */
    @JvmStatic
    fun scoreAmounts(faan: Int): ScoreAmounts {
        require(faan in 3..10) { "Expected final faan in 3..10" }
        val discard = discardAmounts[faan - 3]
        return ScoreAmounts(discard, discard / 2)
    }

    private val discardAmounts = intArrayOf(32, 64, 96, 128, 192, 256, 384, 512)

    private fun drawAwards(awards: Awards, context: WinContext) {
        if (context.lastTileOfWall) awards.add(LAST_WALL_DRAW)
        val chain = context.kongReplacement.consecutiveKongs
        if (chain >= 1) awards.add(KONG_REPLACEMENT)
        if (chain >= 2) awards.add(CONSECUTIVE_KONG_WIN)
    }

    private fun regularAwards(
        awards: Awards, hand: Hand, shape: WinningShape.Regular, winningTile: Int,
        context: WinContext, kongs: Int, winningGroup: Int?,
    ) {
        val sets = shape.groups + hand.melds
        val triplets = sets.filter { it.type != GroupType.SEQUENCE }.map { it.kind }
        if (triplets.isEmpty()) awards.add(ALL_SEQUENCES)
        if (triplets.size == 4) {
            awards.add(ALL_TRIPLETS)
            if (hand.melds.isEmpty() && (context.method == WinMethod.SELF_DRAW || winningGroup == null)) {
                awards.add(FOUR_CONCEALED_TRIPLETS)
            }
            if ((triplets + shape.pair).all { it.isTerminal() || it >= 27 }) awards.add(MIXED_TERMINALS_AND_HONORS)
        }
        if (kongs == 4) awards.add(FOUR_KONGS)
        val dragons = triplets.count { it >= 31 }
        awards.add(DRAGON_TRIPLET, dragons)
        if (dragons == 3) awards.add(BIG_THREE_DRAGONS)
        if (dragons == 2 && shape.pair >= 31) awards.add(SMALL_THREE_DRAGONS)
        if (context.seatWind in triplets) awards.add(SEAT_WIND)
        if (context.prevailingWind in triplets) awards.add(PREVAILING_WIND)
        val winds = triplets.count { it in 27..30 }
        if (winds == 4) awards.add(BIG_FOUR_WINDS)
        if (winds == 3 && shape.pair in 27..30) awards.add(SMALL_FOUR_WINDS)

        val kinds = hand.concealed + hand.melds.flatMap { it.tiles }
        val suits = kinds.filter { it < 27 }.map { it / 9 }.distinct()
        val hasHonors = kinds.any { it >= 27 }
        if (suits.isEmpty()) awards.add(ALL_HONORS)
        if (kinds.all { it.isTerminal() }) awards.add(ALL_TERMINALS)
        if (suits.size == 1) {
            awards.add(if (hasHonors) HALF_FLUSH else FULL_FLUSH)
            if (!hasHonors && hand.melds.isEmpty() && nineGates(kinds, winningTile, context.method)) awards.add(NINE_GATES)
        }
    }

    private fun nineGates(kinds: List<Int>, winningTile: Int, method: WinMethod): Boolean {
        val ranks = IntArray(9)
        for (kind in kinds) ranks[kind % 9]++
        // On a claim the pre-win thirteen must contain the full seed. On a draw the
        // full fourteen need only contain it, so the drawn tile can fill a hole in the seed.
        if (method != WinMethod.SELF_DRAW) ranks[winningTile % 9]--
        return ranks.first() >= 3 && ranks.last() >= 3 && ranks.all { it >= 1 }
    }
}
