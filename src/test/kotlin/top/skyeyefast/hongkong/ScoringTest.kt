package top.skyeyefast.hongkong

import org.junit.jupiter.api.Test
import kotlin.test.*

class ScoringTest {
    private val sequences = hand("123456m234p678s11z")

    @Test
    fun minimumAndFinalDraw() {
        score(sequences, "1z").assertAwards("all_sequences" to 1, "concealed_hand" to 1)
        score(sequences, "1z", draw).assertAwards("all_sequences" to 1, "self_draw" to 1, "concealed_hand" to 1)
        score(sequences, "1z", draw.copy(lastTileOfWall = true)).assertAwards(
            "all_sequences" to 1, "self_draw" to 1, "last_wall_draw" to 1, "concealed_hand" to 1,
        )
        score(hand("234m456p789s11z", chow("1m")), "1z").assertAwards("all_sequences" to 1)
        score(hand("234m456p789s11z", kong("9m", true)), "1z").assertAwards()
        assertNull(HongKongScoring.score(hand("19m19p19s11223456z"), kind("1z"), discard))
    }

    @Test
    fun valueHonorsAndCeiling() {
        val dragons = hand("456p22s", kong("5z", true), kong("6z"), pong("7z"))
        score(dragons, "2s").assertAwards("dragon_triplet" to 3, "big_three_dragons" to 5)
        // An ordinary compound hand over ten, without a limit pattern.
        score(hand("11m", pong("1z"), pong("5z"), pong("6z"), pong("7z")), "1m").assertAwards(
            "dragon_triplet" to 3, "seat_wind" to 1, "prevailing_wind" to 1, "mixed_terminals_and_honors" to 1,
            "half_flush" to 3, "all_triplets" to 3, "big_three_dragons" to 5,
        )
        val east = hand("234m456p789s22z", kong("1z"))
        score(east, "2z").assertAwards("seat_wind" to 1, "prevailing_wind" to 1)
        score(east, "2z", discard.copy(seatWind = 28)).assertAwards("prevailing_wind" to 1)
        score(east, "2z", discard.copy(prevailingWind = 28)).assertAwards("seat_wind" to 1)
    }

    @Test
    fun allHonorsFourWindsAndFourKongs() {
        val hand = hand("55z", kong("1z"), kong("2z", true), kong("3z"), kong("4z", true))
        score(hand, "5z").assertAwards(
            "seat_wind" to 1, "prevailing_wind" to 1, "mixed_terminals_and_honors" to 1, "all_triplets" to 3,
            "all_honors" to 10, "big_four_winds" to 10, "four_kongs" to 10,
        )
    }

    @Test
    fun fourConcealedTripletsAndDecomposition() {
        // Both triplet and sequence readings of 111222333m are available.
        val hand = hand("111222333m444p55s")
        assertEquals(2, HongKongMahjong.winningShapes(hand).size)
        val eyes = score(hand, "5s")
        eyes.assertAwards("concealed_hand" to 1, "all_triplets" to 3, "four_concealed_triplets" to 10)
        assertTrue(assertIs<WinningShape.Regular>(eyes.shape).groups.all { it.type == GroupType.TRIPLET })
        assertNull(eyes.winningGroupIndex)
        val claimed = score(hand, "4p")
        claimed.assertAwards("concealed_hand" to 1, "all_triplets" to 3)
        assertEquals(pong("4p"), assertIs<WinningShape.Regular>(claimed.shape).groups[assertNotNull(claimed.winningGroupIndex)])
        score(hand, "4p", draw).assertAwards(
            "self_draw" to 1, "concealed_hand" to 1, "all_triplets" to 3, "four_concealed_triplets" to 10,
        )
        score(hand("111222333m55s", kong("4p", true)), "5s", draw).assertAwards("self_draw" to 1, "all_triplets" to 3)
        score(hand("111222333m55s", pong("4p")), "5s", draw).assertAwards("self_draw" to 1, "all_triplets" to 3)
    }

    @Test
    fun higherSubtotalWinsWhenSeveralReadingsReachTen() {
        val hand = hand("11122233344455m")
        val first = assertIs<WinningShape.Regular>(HongKongMahjong.winningShapes(hand).first())
        assertEquals(kind("2m"), first.pair)
        // The first reading (111 234 345 345, eyes 22) already scores ten on the last draw.
        val best = score(hand, "5m", draw.copy(lastTileOfWall = true))
        assertEquals(kind("5m"), assertIs<WinningShape.Regular>(best.shape).pair)
        assertNull(best.winningGroupIndex)
        best.assertAwards("self_draw" to 1, "last_wall_draw" to 1, "concealed_hand" to 1,
            "all_triplets" to 3, "full_flush" to 7, "four_concealed_triplets" to 10)
    }

    @Test
    fun nineGatesActualWait() {
        val seed = tiles("1112345678999s")
        val suit = 18..26
        assertEquals(suit.toSet(), HongKongMahjong.waitingTiles(Hand(seed)))
        for (extra in suit) {
            val hand = Hand(seed + extra)
            for (winning in suit) {
                fun qualifies(context: WinContext) = assertNotNull(HongKongScoring.score(hand, winning, context))
                    .awards.any { it.id == "nine_gates" }
                assertEquals(extra == winning, qualifies(discard))
                assertTrue(qualifies(draw))
            }
        }
        score(hand("23455678999m", pong("1m")), "5m", draw).assertAwards("self_draw" to 1, "full_flush" to 7)
    }

    @Test
    fun openings() {
        val heaven = draw.copy(opening = OpeningWin.INITIAL_EAST_HAND)
        val earth = discard.copy(seatWind = 29, opening = OpeningWin.EAST_FIRST_DISCARD)
        score(sequences, "1z", heaven).assertAwards(
            "all_sequences" to 1, "self_draw" to 1, "concealed_hand" to 1, "heavenly_hand" to 10,
        )
        score(sequences, "1z", earth).assertAwards("all_sequences" to 1, "concealed_hand" to 1, "earthly_hand" to 10)
        score(hand("234m456p678s11z", kong("9m", true)), "1z", heaven.copy(eastDeclaredConcealedKong = true))
            .assertAwards("self_draw" to 1)
        score(sequences, "1z", earth.copy(eastDeclaredConcealedKong = true))
            .assertAwards("all_sequences" to 1, "concealed_hand" to 1)
    }

    @Test
    fun robbingAKong() {
        val added = discard.copy(method = WinMethod.ROB_ADDED_KONG)
        val concealed = discard.copy(method = WinMethod.ROB_CONCEALED_KONG)
        score(sequences, "4m", added).assertAwards("all_sequences" to 1, "robbing_a_kong" to 1, "concealed_hand" to 1)
        assertNull(HongKongScoring.score(sequences, kind("4m"), concealed))
        val orphans = hand("19m19p19s11234567z")
        for (context in listOf(added, concealed)) {
            val scored = score(orphans, "7z", context)
            assertIs<WinningShape.ThirteenOrphans>(scored.shape)
            scored.assertAwards("robbing_a_kong" to 1, "concealed_hand" to 1, "thirteen_orphans" to 10)
            assertFailsWith<IllegalArgumentException> { score(orphans, "1z", context) }
        }
    }

    @Test
    fun invalidInputsAndConversion() {
        assertFailsWith<IllegalArgumentException> { score(sequences, "4z") }
        assertFailsWith<IllegalArgumentException> { discard.copy(seatWind = 31) }
        assertFailsWith<IllegalArgumentException> { draw.copy(prevailingWind = 26) }
        assertFailsWith<IllegalArgumentException> { discard.copy(lastTileOfWall = true) }
        assertFailsWith<IllegalArgumentException> { discard.copy(kongReplacement = KongReplacement(1)) }
        assertFailsWith<IllegalArgumentException> { score(sequences, "1z", draw.copy(kongReplacement = KongReplacement(1))) }
        assertFailsWith<IllegalArgumentException> { discard.copy(opening = OpeningWin.EAST_FIRST_DISCARD) }
        assertFailsWith<IllegalArgumentException> { draw.copy(seatWind = 28, opening = OpeningWin.INITIAL_EAST_HAND) }
        val amounts = listOf(32 to 16, 64 to 32, 96 to 48, 128 to 64, 192 to 96, 256 to 128, 384 to 192, 512 to 256)
        amounts.forEachIndexed { i, (discard, each) -> assertEquals(ScoreAmounts(discard, each), HongKongScoring.scoreAmounts(i + 3)) }
        for (outOfRange in listOf(0, 2, 11)) assertFailsWith<IllegalArgumentException> { HongKongScoring.scoreAmounts(outOfRange) }
    }
}
