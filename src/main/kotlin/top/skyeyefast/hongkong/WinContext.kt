package top.skyeyefast.hongkong

/** Claimed wins distinguish the two robbable declarations. A discard-called kong is an ordinary discard claim. */
enum class WinMethod { SELF_DRAW, DISCARD, ROB_ADDED_KONG, ROB_CONCEALED_KONG }

/** The host identifies East's initial deal or a non-East player's win on East's first discard. */
enum class OpeningWin { NONE, INITIAL_EAST_HAND, EAST_FIRST_DISCARD }

/** Eight distinct physical bonuses. [number] is 1 for East through 4 for North in each family. */
enum class Flower(val number: Int, internal val season: Boolean) {
    SPRING(1, true), SUMMER(2, true), AUTUMN(3, true), WINTER(4, true),
    PLUM(1, false), ORCHID(2, false), CHRYSANTHEMUM(3, false), BAMBOO(4, false)
}

/**
 * Provenance of the current draw. Start at zero on an ordinary draw. Before drawing a supplement
 * call [afterKong] or [afterFlower] according to what is being replaced. A winning flower uses
 * the state of the draw that delivered it, before replacing that flower.
 */
data class KongReplacement @JvmOverloads constructor(val consecutiveKongs: Int = 0) {
    init {
        require(consecutiveKongs in 0..4) { "Expected zero to four consecutive kongs" }
    }

    /** Draw the next tile to replace a declared kong. */
    fun afterKong(): KongReplacement = KongReplacement(consecutiveKongs + 1)

    /** Draw the next tile to replace a flower, ending the previous kong chain. */
    fun afterFlower(): KongReplacement = KongReplacement()
}

/**
 * Event facts supplied by the host. Winds are tile kinds 27 (East) through 30 (North).
 * [flowerRule] selects the 144-tile game when true and the 136-tile game otherwise.
 * [lastTileOfWall] identifies a win on the actual last draw, including a supplement.
 * [eastDeclaredConcealedKong] voids either opening award. The caller verifies claim timing.
 */
data class WinContext @JvmOverloads constructor(
    val method: WinMethod,
    val seatWind: Int,
    val prevailingWind: Int,
    val flowerRule: Boolean,
    val lastTileOfWall: Boolean = false,
    val kongReplacement: KongReplacement = KongReplacement(),
    val opening: OpeningWin = OpeningWin.NONE,
    val eastDeclaredConcealedKong: Boolean = false,
) {
    init {
        require(seatWind in 27..30 && prevailingWind in 27..30) { "Expected two wind kinds in 27..30" }
        require(method == WinMethod.SELF_DRAW || !lastTileOfWall && kongReplacement.consecutiveKongs == 0) {
            "A last-wall draw or kong supplement requires a self-draw"
        }
        when (opening) {
            OpeningWin.NONE -> Unit
            OpeningWin.INITIAL_EAST_HAND -> require(method == WinMethod.SELF_DRAW && seatWind == 27 && !lastTileOfWall)
            OpeningWin.EAST_FIRST_DISCARD -> require(method == WinMethod.DISCARD && seatWind != 27)
        }
    }
}
