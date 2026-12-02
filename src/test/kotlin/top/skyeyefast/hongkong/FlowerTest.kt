package top.skyeyefast.hongkong

import org.junit.jupiter.api.Test
import kotlin.test.*

class FlowerTest {
    private val flowerDraw = draw.copy(flowerRule = true)
    private val all = Flower.entries.toSet()
    private val seven = all - Flower.WINTER

    @Test
    fun ordinaryFlowerAwards() {
        val hand = hand("123456m234p678s11z")
        score(hand, "1z", discard).assertAwards("all_sequences" to 1, "concealed_hand" to 1)
        val context = discard.copy(flowerRule = true)
        score(hand, "1z", context).assertAwards("all_sequences" to 1, "no_flowers" to 1)
        val families = listOf(
            listOf(Flower.SPRING, Flower.SUMMER, Flower.AUTUMN, Flower.WINTER),
            listOf(Flower.PLUM, Flower.ORCHID, Flower.CHRYSANTHEMUM, Flower.BAMBOO),
        )
        for (seat in 0..3) {
            val seated = context.copy(seatWind = 27 + seat)
            val own = families.map { it[seat] }.toSet()
            score(hand, "1z", seated, own).assertAwards("all_sequences" to 1, "seat_flower" to 2)
            for (family in families) score(hand, "1z", seated, family.toSet()).assertAwards(
                "all_sequences" to 1, "seat_flower" to 1, "complete_flower_set" to 1,
            )
            score(hand, "1z", seated, all - own).assertAwards("all_sequences" to 1)
        }
        score(hand, "1z", context, all).assertAwards("all_sequences" to 1, "seat_flower" to 2, "complete_flower_set" to 2)
        assertFailsWith<IllegalArgumentException> { score(hand, "1z", discard, setOf(Flower.PLUM)) }
    }

    @Test
    fun kongSupplementSequences() {
        // §1.10 gives K-F, K-F-K and K-K-F. F replaces the flower just drawn.
        val hand = hand("234m567p11s", kong("2z"), kong("3z", true))
        val first = KongReplacement().afterKong()
        val consecutive = first.afterKong()
        fun supplements(state: KongReplacement) =
            score(hand, "1s", flowerDraw.copy(kongReplacement = state), setOf(Flower.SUMMER))
        supplements(first).assertAwards("self_draw" to 1, "kong_replacement" to 1)
        supplements(first.afterFlower()).assertAwards("self_draw" to 1)
        supplements(first.afterFlower().afterKong()).assertAwards("self_draw" to 1, "kong_replacement" to 1)
        supplements(consecutive.afterFlower()).assertAwards("self_draw" to 1)
        supplements(consecutive).assertAwards("self_draw" to 1, "kong_replacement" to 1, "consecutive_kong_win" to 10)
        assertFailsWith<IllegalArgumentException> { KongReplacement(-1) }
        assertFailsWith<IllegalArgumentException> { KongReplacement(4).afterKong() }
    }

    @Test
    fun flowerWinsOnlyReceiveTheListedAdditions() {
        fun flowerWin(flowers: Set<Flower>, context: WinContext) =
            assertNotNull(HongKongScoring.scoreFlowerWin(flowers, context)).also {
                assertNull(it.shape)
                assertNull(it.winningGroupIndex)
            }
        flowerWin(seven, flowerDraw).assertAwards("small_flower_win" to 3)
        flowerWin(all, flowerDraw.copy(opening = OpeningWin.INITIAL_EAST_HAND)).assertAwards("big_flower_win" to 10)
        val first = flowerDraw.copy(lastTileOfWall = true, kongReplacement = KongReplacement(1))
        flowerWin(seven, first).assertAwards("kong_replacement" to 1, "last_wall_draw" to 1, "small_flower_win" to 3)
        val consecutive = first.copy(kongReplacement = first.kongReplacement.afterKong())
        flowerWin(seven, consecutive).assertAwards(
            "kong_replacement" to 1, "last_wall_draw" to 1, "small_flower_win" to 3, "consecutive_kong_win" to 10,
        )
        flowerWin(all, consecutive).assertAwards(
            "kong_replacement" to 1, "last_wall_draw" to 1, "consecutive_kong_win" to 10, "big_flower_win" to 10,
        )
        flowerWin(seven, first.copy(kongReplacement = first.kongReplacement.afterFlower()))
            .assertAwards("last_wall_draw" to 1, "small_flower_win" to 3)
        assertNull(HongKongScoring.scoreFlowerWin(seven - Flower.SUMMER, flowerDraw))
        assertFailsWith<IllegalArgumentException> { HongKongScoring.scoreFlowerWin(all, draw) }
        assertFailsWith<IllegalArgumentException> { HongKongScoring.scoreFlowerWin(seven, discard.copy(flowerRule = true)) }
    }
}
