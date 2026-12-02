package top.skyeyefast.hongkong

import org.junit.jupiter.api.Test

/** All five illustrated hands or fragments in the Chinese pattern ledger, in clause order. */
class PublishedExamplesTest {
    // The diagrams do not specify the round or flowers. Use East/East and an off-seat flower.
    private fun illustrated(hand: Hand, tile: String) =
        score(hand, tile, discard.copy(flowerRule = true), setOf(Flower.SUMMER))

    @Test
    fun mixedTerminals() {
        // §1.8: 999m 111p EEE RR 999s. Assign 1p as the discard.
        illustrated(hand("999m111p11177z999s"), "1p").assertAwards(
            "seat_wind" to 1, "prevailing_wind" to 1, "mixed_terminals_and_honors" to 1, "all_triplets" to 3,
        )
    }

    @Test
    fun smallThreeDragons() {
        // §2.3 depicts green triplet, white eyes and red triplet. Supply 123m and 456p.
        illustrated(hand("66655777z123m456p"), "4p").assertAwards("dragon_triplet" to 2, "small_three_dragons" to 3)
    }

    @Test
    fun smallFourWinds() {
        // §6.2 depicts East, South and West triplets with North eyes. Supply 123m.
        illustrated(hand("11122233344z123m"), "1m").assertAwards(
            "seat_wind" to 1, "prevailing_wind" to 1, "half_flush" to 3, "small_four_winds" to 10,
        )
    }

    @Test
    fun allTerminals() {
        // §6.6: 111p 999p 111m 999s 99m. Assign 1m as the discard.
        illustrated(hand("111999p111m999s99m"), "1m").assertAwards(
            "mixed_terminals_and_honors" to 1, "all_triplets" to 3, "all_terminals" to 10,
        )
    }

    @Test
    fun nineGates() {
        // §6.11 separates the winning 9m from the thirteen-tile seed.
        illustrated(hand("11123456789999m"), "9m").assertAwards("full_flush" to 7, "nine_gates" to 10)
    }
}
