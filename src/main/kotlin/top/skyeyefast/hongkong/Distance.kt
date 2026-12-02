package top.skyeyefast.hongkong

/**
 * Distance to complete targets. A draw improves the distance iff an optimal target needs a copy
 * of that kind. Track the union of these needs at equal costs so analysis runs one search.
 */
internal data class Distance(val missing: Int, private val improving: Long = 0) {
    fun improvesWith(kind: Int): Boolean = improving and (1L shl kind) != 0L

    fun adding(shortfall: Int, kind: Int): Distance =
        if (shortfall <= 0) this else Distance(missing + shortfall, improving or (1L shl kind))

    operator fun plus(other: Distance): Distance = Distance(missing + other.missing, improving or other.improving)

    fun best(other: Distance?): Distance = when {
        other == null || missing < other.missing -> this
        missing > other.missing -> other
        else -> Distance(missing, improving or other.improving)
    }

    companion object {
        fun calculate(hand: Hand): Distance {
            val concealed = counts(hand.concealed)
            val regular = regular(concealed, hand.fixedCounts(), 4 - hand.melds.size)
            return if (hand.melds.isEmpty()) regular.best(thirteenOrphans(concealed))
            else regular
        }

        // A sequence started at rank r adds one owed tile at each of r+1 and r+2.
        private data class State(val carry: Int, val next: Int, val groups: Int, val pairs: Int)

        private fun regular(concealed: IntArray, fixed: IntArray, needed: Int): Distance {
            var combined = Array(needed + 1) { arrayOfNulls<Distance>(2) }
            combined[0][0] = Distance(0)
            for (suit in 0..3) {
                var states = mapOf(State(0, 0, 0, 0) to Distance(0))
                val length = if (suit == 3) 7 else 9
                for (rank in 0 until length) {
                    val kind = suit * 9 + rank
                    val updated = HashMap<State, Distance>()
                    for ((state, distance) in states) {
                        val maxSequences = if (suit < 3 && rank <= 6) needed - state.groups else 0
                        for (sequences in 0..maxSequences) for (triplet in 0..1) for (pair in 0..1) {
                            val groups = state.groups + sequences + triplet
                            val pairs = state.pairs + pair
                            val target = state.carry + sequences + 3 * triplet + 2 * pair
                            if (groups > needed || pairs > 1 || target > 4 - fixed[kind]) continue
                            val next = State(state.next + sequences, sequences, groups, pairs)
                            updated[next] = distance.adding(target - concealed[kind], kind).best(updated[next])
                        }
                    }
                    states = updated
                }

                val next = Array(needed + 1) { arrayOfNulls<Distance>(2) }
                for (groups in 0..needed) for (pairs in 0..1) {
                    val previous = combined[groups][pairs] ?: continue
                    for ((state, distance) in states) {
                        val totalGroups = groups + state.groups
                        val totalPairs = pairs + state.pairs
                        if (totalGroups > needed || totalPairs > 1) continue
                        next[totalGroups][totalPairs] = (previous + distance).best(next[totalGroups][totalPairs])
                    }
                }
                combined = next
            }
            return checkNotNull(combined[needed][1])
        }

        private fun thirteenOrphans(concealed: IntArray): Distance {
            var best: Distance? = null
            for (pair in terminalAndHonorKinds) {
                var distance = Distance(0)
                for (kind in terminalAndHonorKinds) {
                    val target = if (kind == pair) 2 else 1
                    distance = distance.adding(target - concealed[kind], kind)
                }
                best = distance.best(best)
            }
            return checkNotNull(best)
        }
    }
}
