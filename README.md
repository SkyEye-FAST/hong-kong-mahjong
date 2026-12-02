# hong-kong-mahjong

A Kotlin/JVM hand analyzer and faan scorer for the Hong Kong Mahjong Association's
classical rules, 香港麻雀總例 (© HKMA 2025). MChjong can use the same 34 ordinary
tile kinds for both the 136-tile and 144-tile games. The engine owns match state,
claim timing and priority, dealer progression, liability, penalties and settlement.

## Dependency

The release coordinate is `top.skyeyefast:hong-kong-mahjong:0.1.0`.
The library targets Java 17 and depends only on the Kotlin standard library.

```kotlin
repositories { mavenCentral() }
dependencies { implementation("top.skyeyefast:hong-kong-mahjong:0.1.0") }
```

## Scoring a hand

```kotlin
import top.skyeyefast.hongkong.*

val ready = Hand(listOf(0, 1, 2, 3, 4, 5, 10, 11, 12, 23, 24, 25, 33))
check(HongKongMahjong.waitingTiles(ready) == setOf(33))
val complete = Hand(ready.concealed + 33, ready.melds)
val win = WinContext(WinMethod.SELF_DRAW, seatWind = 27, prevailingWind = 27, flowerRule = false)
val result = checkNotNull(HongKongScoring.score(complete, 33, win))
check(result.meetsMinimum && result.faan == 3) // 平糊 + 自摸 + 門前清
check(HongKongScoring.scoreAmounts(result.faan).selfDrawEach == 16)
```

| Entry point | Caller contract |
| --- | --- |
| `Hand(concealed, melds)` | Supply ordinary tile kinds in MChjong order. Characters are 0–8, dots 9–17, bamboo 18–26, winds East through North 27–30, dragons white/green/red 31–33. The hand snapshots its inputs. |
| `Group(type, kind)` | A sequence uses its lowest kind. A triplet or kong uses its repeated kind. Each declaration occupies three structural tiles. A kong owns all four physical copies. |
| `HongKongMahjong.shanten` | Takes 13 or 14 structural tiles. Returns −1 for complete, 0 for ready, and otherwise the minimum number of further improvements needed to reach ready. |
| `waitingTiles`, `analyze` | Take 13 structural tiles. The first returns all structural wins. The second returns shanten and improving draw kinds with remaining counts. Its optional visible list supplies one kind per known physical copy outside the hand and melds. |
| `discards` | Takes 14 structural tiles. Returns a 13-tile analysis for each distinct concealed discard. The discarded copy stays visible. |
| `winningShapes` | Takes 14 structural tiles. Each regular reading gives the eyes and undeclared groups. Thirteen Orphans gives the duplicated kind. An incomplete hand gives an empty list. |
| `HongKongScoring.score(hand, winningTile, context, flowers)` | Include the winning tile in the concealed hand. Supply the two winds, flower switch and win method. Optional event facts describe the opening, the last wall tile and the immediate replacement draw. Flowers are a separate set of eight possible enum values. |
| `scoreFlowerWin(flowers, context)` | Supply seven or eight distinct flowers and a self-draw context with flowers enabled. Supply the supplement state of the winning draw. The host verifies the opportunity to declare. |
| `scoreAmounts(faan)` | Takes a final score from 3 through 10. Returns the discard amount and the amount per opponent for self-draw. |

A score includes each award's stable ID and faan, the uncapped sum, final faan,
minimum eligibility, chosen shape and winning group index. The index is absent
for eyes, Thirteen Orphans and flower wins. A flower win also has no shape.
An incomplete hand or ineligible concealed-kong claim returns null. A complete
hand below the minimum returns a score. Invalid inputs throw `IllegalArgumentException`.

`KongReplacement(n)` accepts the engine's known count of uninterrupted kongs.
Starting from `KongReplacement()`, `afterKong()` advances the count and
`afterFlower()` clears it before the next draw. A flower claimed for a win
is scored before its replacement.

The [rules ledger](RULES.md) gives the 31 IDs, clauses, source illustrations,
conversion amounts and interpretation decisions. The [ABI dump](api/hong-kong-mahjong.api)
records the public Kotlin/JVM boundary.

## Verification

Build with JDK 21. The independent [Java and Kotlin consumers](consumers/README.md)
compile and run on Java 17 against the Maven Local artifacts.

```sh
./gradlew build --warning-mode fail
./gradlew publishToMavenLocal verifyPublication --warning-mode fail
./gradlew -p consumers clean verify --warning-mode fail
```

The build checks tests, Spotless, ABI, Dokka, class-file versions, source and
documentation JARs, license and publication metadata. After an intentional API
change, regenerate the baseline with `./gradlew updateKotlinAbi`.

## Publishing

The nmcp Central Portal deployment uses user-managed release. For a future
upload, configure `CENTRAL_PORTAL_USERNAME`, `CENTRAL_PORTAL_PASSWORD`,
`MAVEN_CENTRAL_SIGNING_KEY` (ASCII-armored OpenPGP key) and
`MAVEN_CENTRAL_SIGNING_PASSWORD` as protected secrets. Gradle property
equivalents are `centralPortalUsername`, `centralPortalPassword`,
`signingKey` and `signingPassword`. The upload task is
`publishAggregationToCentralPortal`. Review the deployment in Central Portal.

Release history and library license are in [CHANGELOG.md](CHANGELOG.md) and [LICENSE](LICENSE).
