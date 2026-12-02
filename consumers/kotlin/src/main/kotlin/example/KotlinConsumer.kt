package example

import top.skyeyefast.hongkong.*

fun main() {
    val terminalsAndHonors = listOf(0, 8, 9, 17, 18, 26, 27, 28, 29, 30, 31, 32, 33)
    val ready = Hand(terminalsAndHonors)
    val complete = Hand(terminalsAndHonors + 27)
    check(ready.size == 13 && HongKongMahjong.shanten(ready) == 0)
    check(HongKongMahjong.waitingTiles(ready) == terminalsAndHonors.toSet())
    check(HongKongMahjong.analyze(ready, listOf(33, 33, 33)).effectiveTiles.size == 12)
    val discard = HongKongMahjong.discards(complete).single { it.kind == 27 }
    check(discard.analysis.effectiveTiles.first { it.kind == 27 }.remaining == 2)
    check(HongKongMahjong.winningShapes(complete).single() is WinningShape.ThirteenOrphans)

    val context = WinContext(WinMethod.ROB_CONCEALED_KONG, 28, 27, flowerRule = true)
    val score = checkNotNull(HongKongScoring.score(complete, 33, context, setOf(Flower.SPRING)))
    check(score.awards == listOf(PatternAward("robbing_a_kong", 1), PatternAward("thirteen_orphans", 10)))
    check(score.rawFaan == 11 && score.faan == 10)
    val flowerWin = checkNotNull(HongKongScoring.scoreFlowerWin(Flower.entries.toSet(), context.copy(method = WinMethod.SELF_DRAW)))
    check(flowerWin.awards.single() == PatternAward("big_flower_win", 10) && flowerWin.shape == null)
    println("Kotlin consumer PASS (JVM ${Runtime.version().feature()})")
}
