package top.skyeyefast.hongkong

import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** Each rank run ends in m/p/s/z. Honor ranks are ESWN, white, green, red. */
internal fun tiles(text: String): List<Int> = text.trim().split(Regex("(?<=[mpsz])"))
    .filter { it.isNotBlank() }.flatMap {
        val run = it.trim()
        val suit = "mpsz".indexOf(run.last())
        require(suit >= 0)
        run.dropLast(1).map { rank ->
            val value = rank.digitToInt()
            require(value in 1..(if (suit == 3) 7 else 9))
            suit * 9 + value - 1
        }
    }

internal fun kind(tile: String) = tiles(tile).single()
internal fun chow(tile: String) = Group(GroupType.SEQUENCE, kind(tile))
internal fun pong(tile: String) = Group(GroupType.TRIPLET, kind(tile))
internal fun kong(tile: String, concealed: Boolean = false) =
    Group(if (concealed) GroupType.CONCEALED_KONG else GroupType.OPEN_KONG, kind(tile))
internal fun hand(text: String, vararg melds: Group) = Hand(tiles(text), melds.toList())
internal val discard = WinContext(WinMethod.DISCARD, 27, 27, flowerRule = false)
internal val draw = discard.copy(method = WinMethod.SELF_DRAW)
internal fun score(hand: Hand, tile: String, context: WinContext = discard, flowers: Set<Flower> = emptySet()) =
    assertNotNull(HongKongScoring.score(hand, kind(tile), context, flowers))

internal fun HongKongScore.assertAwards(vararg expected: Pair<String, Int>) {
    assertEquals(expected.map { PatternAward(it.first, it.second) }, awards)
    val total = expected.sumOf { it.second }
    assertEquals(total, rawFaan)
    assertEquals(minOf(total, 10), faan)
    assertEquals(total >= 3, meetsMinimum)
}
