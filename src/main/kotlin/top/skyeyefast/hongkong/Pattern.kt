package top.skyeyefast.hongkong

/** Declaration order follows the Chinese ledger, with two awards for clause 1.7. */
internal enum class Pattern(val faan: Int) {
    ALL_SEQUENCES(1), SEAT_FLOWER(1), NO_FLOWERS(1), COMPLETE_FLOWER_SET(1), SELF_DRAW(1),
    DRAGON_TRIPLET(1), SEAT_WIND(1), PREVAILING_WIND(1), MIXED_TERMINALS_AND_HONORS(1),
    ROBBING_A_KONG(1), KONG_REPLACEMENT(1), LAST_WALL_DRAW(1), CONCEALED_HAND(1),
    HALF_FLUSH(3), ALL_TRIPLETS(3), SMALL_THREE_DRAGONS(3), SMALL_FLOWER_WIN(3),
    BIG_THREE_DRAGONS(5), FULL_FLUSH(7),
    ALL_HONORS(10), SMALL_FOUR_WINDS(10), BIG_FOUR_WINDS(10), FOUR_CONCEALED_TRIPLETS(10),
    FOUR_KONGS(10), ALL_TERMINALS(10), HEAVENLY_HAND(10), EARTHLY_HAND(10), THIRTEEN_ORPHANS(10),
    CONSECUTIVE_KONG_WIN(10), NINE_GATES(10), BIG_FLOWER_WIN(10);
}

internal class Awards {
    private val values = java.util.EnumMap<Pattern, Int>(Pattern::class.java)

    fun add(pattern: Pattern, instances: Int = 1) {
        if (instances > 0) values[pattern] = pattern.faan * instances
    }

    fun result(shape: WinningShape?, group: Int?): HongKongScore = HongKongScore(
        shape, group, values.map { (pattern, faan) -> PatternAward(pattern.name.lowercase(), faan) },
    )
}
