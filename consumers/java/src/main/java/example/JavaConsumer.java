package example;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import top.skyeyefast.hongkong.*;

public final class JavaConsumer {
    public static void main(String[] args) {
        var tiles = List.of(0, 1, 2, 3, 4, 5, 10, 11, 12, 23, 24, 25, 33);
        var ready = new Hand(tiles);
        var completed = new ArrayList<>(tiles);
        completed.add(33);
        var complete = new Hand(completed);

        require(ready.getSize() == 13 && HongKongMahjong.shanten(ready) == 0);
        require(HongKongMahjong.waitingTiles(ready).equals(Set.of(33)));
        require(HongKongMahjong.analyze(ready, List.of(33)).getEffectiveTiles().equals(List.of(new EffectiveTile(33, 2))));
        var discard = HongKongMahjong.discards(complete).stream().filter(it -> it.getKind() == 33).findFirst().orElseThrow();
        require(discard.getAnalysis().getRemaining() == 2);
        require(HongKongMahjong.winningShapes(complete).get(0) instanceof WinningShape.Regular);

        var score = HongKongScoring.score(complete, 33, new WinContext(WinMethod.SELF_DRAW, 27, 27, false));
        require(score != null && score.getRawFaan() == 3 && score.getMeetsMinimum());
        require(score.getAwards().equals(List.of(new PatternAward("all_sequences", 1),
            new PatternAward("self_draw", 1), new PatternAward("concealed_hand", 1))));
        require(HongKongScoring.scoreAmounts(score.getFaan()).getSelfDrawEach() == 16);
        // The Java compile classpath must receive Kotlin stdlib transitively from the Maven POM.
        require(WinMethod.getEntries().contains(WinMethod.ROB_CONCEALED_KONG));
        System.out.println("Java consumer PASS (JVM " + Runtime.version().feature() + ")");
    }

    private static void require(boolean value) {
        if (!value) throw new AssertionError();
    }
}
