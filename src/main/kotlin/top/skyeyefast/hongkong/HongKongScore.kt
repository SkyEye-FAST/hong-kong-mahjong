package top.skyeyefast.hongkong

/** A stable translation ID and its total faan, including repeated instances of the same award. */
data class PatternAward(val id: String, val faan: Int)

/**
 * The highest-scoring interpretation. [shape] is absent for a flower win. For a regular hand,
 * [winningGroupIndex] indexes its undeclared groups, or is null when the winning tile supplies
 * the eyes. Irregular and flower wins also have a null index.
 *
 * [awards] is an immutable list in Chinese clause order. [rawFaan] sums every counted award.
 * [faan] applies the ceiling. [meetsMinimum] determines eligibility under the scoring threshold.
 */
class HongKongScore internal constructor(
    val shape: WinningShape?,
    val winningGroupIndex: Int?,
    awards: List<PatternAward>,
) {
    val awards: List<PatternAward> = java.util.List.copyOf(awards)
    val rawFaan: Int = this.awards.sumOf { it.faan }
    val faan: Int = rawFaan.coerceAtMost(10)
    val meetsMinimum: Boolean get() = faan >= 3
}

/** The table amount for a single discarder and the individual share of each of three self-draw payers. */
data class ScoreAmounts(val discard: Int, val selfDrawEach: Int)
