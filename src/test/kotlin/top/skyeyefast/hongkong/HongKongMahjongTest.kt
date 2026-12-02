package top.skyeyefast.hongkong

import org.junit.jupiter.api.Test
import kotlin.random.Random
import kotlin.test.*

class HongKongMahjongTest {
    @Test
    fun regularHandAndEveryFixedMeldCount() {
        val groups = listOf(chow("6s"), chow("1p"), pong("6p"), pong("4z"))
        for (fixed in 0..4) {
            val declared = groups.takeLast(fixed)
            val ready = Hand(groups.dropLast(fixed).flatMap { it.tiles } + kind("4m"), declared)
            val complete = Hand(ready.concealed + kind("4m"), declared)
            assertEquals(0, HongKongMahjong.shanten(ready))
            assertEquals(setOf(kind("4m")), HongKongMahjong.waitingTiles(ready))
            assertEquals(-1, HongKongMahjong.shanten(complete))
            val shape = assertIs<WinningShape.Regular>(HongKongMahjong.winningShapes(complete).single())
            assertEquals(kind("4m"), shape.pair)
            assertEquals(4 - fixed, shape.groups.size)
        }
    }

    @Test
    fun irregularWaitsAndDistance() {
        val pairs = Hand(tiles("11122m3344p5566s"))
        assertTrue(HongKongMahjong.shanten(pairs) > 0)
        assertTrue(HongKongMahjong.waitingTiles(pairs).isEmpty())
        val pairWin = Hand(pairs.concealed + kind("1m"))
        assertTrue(HongKongMahjong.shanten(pairWin) >= 0)
        assertTrue(HongKongMahjong.winningShapes(pairWin).isEmpty())

        val thirteenSided = Hand(tiles("19m19p19s1234567z"))
        assertEquals(0, HongKongMahjong.shanten(thirteenSided))
        assertEquals(thirteenSided.concealed.toSet(), HongKongMahjong.waitingTiles(thirteenSided))
        val singleWait = Hand(tiles("19m19p19s1123456z"))
        assertEquals(setOf(kind("7z")), HongKongMahjong.waitingTiles(singleWait))
        val complete = Hand(singleWait.concealed + kind("7z"))
        assertEquals(-1, HongKongMahjong.shanten(complete))
        assertIs<WinningShape.ThirteenOrphans>(HongKongMahjong.winningShapes(complete).single())
        assertEquals(1, HongKongMahjong.shanten(Hand(tiles("12m19p19s1123456z"))))
    }

    @Test
    fun fixedKongsAndOtherKnownCopiesConstrainDraws() {
        val groups = listOf(kong("1z", true), chow("1m"), chow("1p"), pong("5z"))
        val green = kind("6z")
        val ready = Hand(listOf(green), groups)
        assertEquals(listOf(EffectiveTile(green, 3)), HongKongMahjong.analyze(ready).effectiveTiles)
        val exhausted = HongKongMahjong.analyze(ready, List(3) { green })
        assertEquals(0, exhausted.shanten)
        assertTrue(exhausted.effectiveTiles.isEmpty())
        val complete = Hand(List(2) { green }, groups)
        val discard = HongKongMahjong.discards(complete, listOf(green)).single()
        assertEquals(green, discard.kind)
        assertEquals(listOf(EffectiveTile(green, 1)), discard.analysis.effectiveTiles)
        assertFailsWith<IllegalArgumentException> { HongKongMahjong.analyze(ready, tiles("1z")) }
        assertFailsWith<IllegalArgumentException> { Hand(tiles("1z"), groups) }

        val blocked = Hand(tiles("5z"), groups)
        assertEquals(1, HongKongMahjong.shanten(blocked))
        assertTrue(HongKongMahjong.waitingTiles(blocked).isEmpty())
        assertFalse(HongKongMahjong.analyze(blocked).effectiveTiles.any { it.kind == kind("5z") })
    }

    @Test
    fun inputValidationAndSnapshots() {
        val source = tiles("111222333m456p5z").toMutableList()
        val ready = Hand(source)
        source.clear()
        assertEquals(13, ready.size)
        assertFailsWith<UnsupportedOperationException> { (ready.concealed as MutableList).clear() }
        val complete = Hand(ready.concealed + kind("5z"))
        val shapes = HongKongMahjong.winningShapes(complete)
        assertEquals(2, shapes.size)
        assertFailsWith<UnsupportedOperationException> { (shapes as MutableList).clear() }
        assertFailsWith<IllegalArgumentException> { Hand(List(13) { 34 }) }
        assertFailsWith<IllegalArgumentException> { Hand((0..11).toList()) }
        assertFailsWith<IllegalArgumentException> { chow("8m") }
        assertFailsWith<IllegalArgumentException> { chow("1z") }
        assertFailsWith<IllegalArgumentException> { HongKongMahjong.winningShapes(ready) }
        assertFailsWith<IllegalArgumentException> { HongKongMahjong.waitingTiles(complete) }
        assertFailsWith<IllegalArgumentException> { HongKongMahjong.discards(ready) }
    }

    @Test
    fun seededTargetsAgreeWithDecompositionAndDirectDrawSearch() {
        val random = Random(33136)
        val readyHands = mutableListOf<Hand>()
        val stock = (0..33).flatMap { kind -> List(4) { kind } }
        while (readyHands.size < 24) {
            val groups = List(4) {
                if (random.nextBoolean()) Group(GroupType.TRIPLET, random.nextInt(34))
                else Group(GroupType.SEQUENCE, 9 * random.nextInt(3) + random.nextInt(7))
            }
            val pair = random.nextInt(34)
            val complete = groups.flatMap { it.tiles } + List(2) { pair }
            if (complete.groupingBy { it }.eachCount().values.any { it > 4 }) continue
            val fixed = random.nextInt(5)
            val concealed = groups.dropLast(fixed).flatMap { it.tiles } + List(2) { pair }
            val hand = Hand(concealed, groups.takeLast(fixed))
            assertEquals(-1, HongKongMahjong.shanten(hand))
            assertTrue(HongKongMahjong.winningShapes(hand).isNotEmpty())
            readyHands += Hand(concealed.dropLast(1), hand.melds)
        }
        for (hand in readyHands + List(12) { Hand(stock.shuffled(random).take(13)) }) {
            val known = hand.knownCounts()
            val analysis = HongKongMahjong.analyze(hand)
            val wins = mutableSetOf<Int>()
            val improving = buildList {
                for (kind in 0..33) {
                    if (known[kind] == 4) continue
                    val drawn = Hand(hand.concealed + kind, hand.melds)
                    val shanten = HongKongMahjong.shanten(drawn)
                    if (HongKongMahjong.winningShapes(drawn).isNotEmpty()) {
                        wins += kind
                        assertEquals(-1, shanten)
                    } else {
                        assertTrue(shanten >= 0)
                    }
                    if (shanten < analysis.shanten) add(EffectiveTile(kind, 4 - known[kind]))
                }
            }
            assertEquals(wins, HongKongMahjong.waitingTiles(hand))
            assertEquals(improving, analysis.effectiveTiles)
        }
    }
}
