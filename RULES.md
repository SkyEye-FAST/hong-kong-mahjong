# Hong Kong classical scoring sources and decisions

Checked 2026-12-02. This release follows the Hong Kong Mahjong Association's
香港麻雀總例 (© HKMA 2025). With four copies of 34 ordinary kinds the stock is
136. The flower option adds the four seasons 春夏秋冬 and four plants 梅蘭菊竹,
one of each. In each family 1–4 correspond to East, South, West and North.
See 麻雀牌的構成 §§1–5 and 番種 §1.2.

## Source register

| ID | Source | Use |
| --- | --- | --- |
| Z | [HKMA Chinese original](https://docs.google.com/document/d/1TgdYpE_5Qiht_lBco3BqN_ijZJDRWugwzRzv946raq0/edit), linked from the [association rules index](https://www.hkmahjong.org/rules) | Governs forms, faan, combinations, events and conversion. Checked the 2026-12-02 export and the original embedded tile images. Unless a section is named, clause numbers below refer to 番種一覧表 in Z. |
| E | [HKMA English edition](https://docs.google.com/document/d/1a66AhGRZE6IJmA_nd-C7gIQfSJ7sXo_2-c4XgVnMpTQ/edit), dated 2023-05-17 in the document | Cross-check for concealment, triplet/kong equivalence, the two-pair wait and the timing of a consecutive-kong win. Its pattern list omits the flower entries and numbers some ordinary entries differently. |
| M | MegaMahj bilingual tournament edition (2026) | Consulted only as a transcription aid for the illustrated tiles, including Z §1.8. All five scoring fixtures below were checked against Z's images. |

糊牌形 §§1–3 allow four sets and a pair of eyes, or Thirteen Orphans. A kong
must be declared to count as a set of four. A flower claim needs no ordinary-tile
shape. Seven Pairs has no entry. A hand arranged in pairs can still qualify
through a regular decomposition.

## Pattern ledger

基本計分原則 §§2–4 add awards whose requirements hold in one reading, require
at least three faan and cap the result at ten. A listed limit contributes ten
faan. The scope column gives the applicable tile stock. The ordinary rows
apply to hand wins. Flower wins use the whitelist in 花糊牌例 §§1–2.

Coverage names are test methods in `ScoringTest` or `FlowerTest`. **Image**
identifies a test in `PublishedExamplesTest`. **Text** identifies a worked
situation from Z. Other hands or event facts are local fixtures.

| Z § | Stable ID | 中文 | English | Faan | Scope | Combinations and requirements | Test |
| --- | --- | --- | --- | ---: | --- | --- | --- |
| 1.1 | `all_sequences` | 平糊 | All Sequences | 1 | Both | Four sequences. Any eyes, exposure or wait. | minimumAndFinalDraw |
| 1.2 | `seat_flower` | 門風花 | Seat Flower | 1 each | 144 | Count either family's matching number, including tiles within a complete family. | ordinaryFlowerAwards |
| 1.3 | `no_flowers` | 無花 | No Flowers | 1 | 144 | Empty flower holding on a hand win. | ordinaryFlowerAwards |
| 1.4 | `complete_flower_set` | 一台花 | Complete Flower Set | 1 each | 144 | All four seasons or all four plants. Adds matching seat flowers. | ordinaryFlowerAwards |
| 1.5 | `self_draw` | 自摸 | Self-Draw | 1 | Both | Win by drawing an ordinary tile. Adds eligible last-tile and supplement awards. | minimumAndFinalDraw |
| 1.6 | `dragon_triplet` | 三元牌 | Dragon Triplet | 1 each | Both | Each dragon triplet or kong, including those in either dragon pattern. | valueHonorsAndCeiling, **Image** smallThreeDragons |
| 1.7 | `seat_wind` | 風牌 | Seat Wind | 1 | Both | Triplet or kong of the seat wind. Adds Prevailing Wind when applicable. | valueHonorsAndCeiling |
| 1.7 | `prevailing_wind` | 風牌 | Prevailing Wind | 1 | Both | Triplet or kong of the round wind. The same set can earn both IDs. | valueHonorsAndCeiling |
| 1.8 | `mixed_terminals_and_honors` | 花么 | Mixed Terminals and Honors | 1 | Both | All Triplets using only terminals and honors, including the eyes. Adds All Triplets. See the tile-composition decision below. | **Image** mixedTerminals |
| 1.9 | `robbing_a_kong` | 搶槓 | Robbing a Kong | 1 | Both | Claim an added kong, or a concealed kong with Thirteen Orphans. Uses discard wait conditions. | robbingAKong |
| 1.10 | `kong_replacement` | 槓上自摸 | Kong Replacement | 1 | Both | Immediate kong supplement. Adds Self-Draw on a hand win. Can add to a flower win. | **Text** kongSupplementSequences, flowerWinsOnlyReceiveTheListedAdditions |
| 1.11 | `last_wall_draw` | 海底撈月 | Last Wall Draw | 1 | Both | Actual final draw, including a final supplement. Adds Self-Draw on a hand win. Can add to a flower win. | minimumAndFinalDraw, flowerWinsOnlyReceiveTheListedAdditions |
| 1.12 | `concealed_hand` | 門前清 | Concealed Hand | 1 | 136 | No declared sets, including concealed kongs. May win on a claim. | ordinaryFlowerAwards, fourConcealedTripletsAndDecomposition |
| 2.1 | `half_flush` | 混一色 | Half Flush | 3 | Both | Exactly one numbered suit plus honors. | **Image** smallFourWinds, valueHonorsAndCeiling |
| 2.2 | `all_triplets` | 對對糊 | All Triplets | 3 | Both | Four triplets or kongs. Adds all applicable value and composition awards. | fourConcealedTripletsAndDecomposition, **Image** mixedTerminals |
| 2.3 | `small_three_dragons` | 小三元 | Small Three Dragons | 3 | Both | Two dragon sets and eyes of the third dragon. Adds two Dragon Triplets. | **Image** smallThreeDragons |
| 3.4 | `small_flower_win` | 小花糊 | Small Flower Win | 3 | 144 | Claim with exactly seven. Self-draw settlement, with only §§1.10, 1.11 and 6.10 eligible as additions. | flowerWinsOnlyReceiveTheListedAdditions |
| 4.1 | `big_three_dragons` | 大三元 | Big Three Dragons | 5 | Both | All three dragon sets. Adds three Dragon Triplets. | valueHonorsAndCeiling |
| 5.1 | `full_flush` | 清一色 | Full Flush | 7 | Both | One numbered suit throughout, including the eyes. | nineGatesActualWait, **Image** nineGates |
| 6.1 | `all_honors` | 全番子 | All Honors | 10 | Both | Every tile is a wind or dragon. Adds compatible wind, dragon and triplet awards. | allHonorsFourWindsAndFourKongs |
| 6.2 | `small_four_winds` | 小四喜 | Small Four Winds | 10 | Both | Three wind sets and eyes of the fourth wind. | **Image** smallFourWinds |
| 6.3 | `big_four_winds` | 大四喜 | Big Four Winds | 10 | Both | Four wind sets. | allHonorsFourWindsAndFourKongs |
| 6.4 | `four_concealed_triplets` | 坎坎糊 | Four Concealed Triplets | 10 | Both | Four undeclared triplets. A claimed winning tile must complete the eyes. | fourConcealedTripletsAndDecomposition |
| 6.5 | `four_kongs` | 十八羅漢 | Four Kongs | 10 | Both | Four declared kongs of either kind. | allHonorsFourWindsAndFourKongs |
| 6.6 | `all_terminals` | 清么九 | All Terminals | 10 | Both | Only numbered ones and nines throughout. | **Image** allTerminals |
| 6.7 | `heavenly_hand` | 天糊 | Heavenly Hand | 10 | Both | East completes on the deal before declaring a concealed kong. | openings |
| 6.8 | `earthly_hand` | 地糊 | Earthly Hand | 10 | Both | Non-East wins with the initial thirteen and East's first discard. East's concealed kong voids the award. | openings |
| 6.9 | `thirteen_orphans` | 十三么 | Thirteen Orphans | 10 | Both | One of each of the thirteen terminals and honors, with one duplicate. Can rob a concealed kong. No set-based awards. | robbingAKong, irregularWaitsAndDistance |
| 6.10 | `consecutive_kong_win` | 槓上槓自摸 | Consecutive Kong Win | 10 | Both | Win on a supplement after at least two consecutive kongs. Adds §1.10 and permits a winning flower. | kongSupplementSequences, flowerWinsOnlyReceiveTheListedAdditions |
| 6.11 | `nine_gates` | 九子連環 | Nine Gates | 10 | Both | Undeclared one-suit 1112345678999 plus one. On a claim the actual thirteen tiles must be the seed. Adds Full Flush. | **Image** nineGates, nineGatesActualWait |
| 6.12 | `big_flower_win` | 大花糊 | Big Flower Win | 10 | 144 | Claim with all eight. Same addition whitelist as Small Flower Win. | flowerWinsOnlyReceiveTheListedAdditions |

## Illustrated hands

Tile notation uses `m/p/s` for characters, dots and bamboo. Wind letters are
East/South/West/North. The images establish tile contents. Unless the image
separates a winning tile, the fixtures supply the winning tile, exposure and
context to make the score reproducible.

| Z § | Tiles shown | Fixture |
| --- | --- | --- |
| 1.8 | `999m 111p EEE RR 999s` (R = red dragon) | Full hand. Claim 1p. |
| 2.3 | Three green dragons, two white, three red | Add 123m and 456p. Claim 4p. |
| 6.2 | `EEE SSS WWW NN` | Add 123m. Claim 1m. |
| 6.6 | `111p 999p 111m 999s 99m` | Full hand. Claim 1m. |
| 6.11 | `1112345678999m + 9m` | Claim the separately pictured 9m. Additional tests cover every winning rank on both methods. |

## Score conversion

Z's 分數換算表 (100/底半辣上) gives the following table for final eligible faan.
The self-draw column is **per opponent**. The engine applies payer selection
and the special settlement for robbing a kong (搶槓 §2, 得分授受法 §3).

| Final faan | Discarder alone | Each of three on self-draw |
| ---: | ---: | ---: |
| 3 | 32 | 16 |
| 4 | 64 | 32 |
| 5 | 96 | 48 |
| 6 | 128 | 64 |
| 7 | 192 | 96 |
| 8 | 256 | 128 |
| 9 | 384 | 192 |
| 10 | 512 | 256 |

## Interpretation decisions

* **Ceiling and display.** 基本計分原則 §§2,4 specify the final ceiling and full combination. They leave the display of the uncapped sum open. Each qualifying limit contributes ten to the subtotal alongside its compatible awards. The payable faan is always at most ten. Repeatable awards share an ID with their combined faan. The source explicitly distinguishes the two wind roles in §1.7, so each gets its own ID.
* **Choice of reading.** 食糊的計分 §6 selects the higher-faan reading. Above the ceiling, select the larger uncapped subtotal. Equal subtotals keep the first shape in ascending eye order, with triplets before sequences at the same start. Within a shape assign the winning kind to the eyes when possible, then the first eligible undeclared group. Eye placement preserves concealed triplets. This order resolves ties reproducibly. The caller identifies the actual winning kind, including the last dealt tile for an opening hand.
* **Tile composition.** §1.8 defines the allowed tile kinds, directs addition of All Triplets and gives a mixed example. E explicitly requires All Triplets. Neither text explicitly requires both a terminal and an honor. Apply the allowed-kind test to the entire all-triplet hand. This also credits §1.8 in a pure-terminal or all-honor limit hand, affecting only the subtotal. Thirteen Orphans cannot earn it. §2.1 expressly requires a numbered suit plus honors, so pure suits and all honors fall outside Half Flush.
* **Concealment.** §1.12 excludes a declaration of any kong, including a concealed kong. Winning on a claimed tile is permitted, including on Thirteen Orphans, because the test concerns declarations before the win. §§6.4 and 6.11 test the designated tile in the actual hand. For §6.4 the eye wait refers to its role in the chosen four-triplet reading. For §6.11 a draw may fill a hole in the seed, while a claim must supply the extra tile.
* **Flowers.** Each completed four-tile family earns §1.4 once on an ordinary hand. Both families can remain after a player passes a flower claim. §§3.4 and 6.12 use exactly seven and eight respectively. 花糊牌例 §§1–4 specify the additions and the exceptional deferred opening claim for a non-dealer dealt seven flowers. The engine checks declaration timing, forgoing the first draw, intervening calls and penalties. Scoring assumes the host certified the opportunity.
* **Kong chain.** §1.10's three worked histories distinguish the supplement for a kong from the later supplement for a flower. On K–F, or K–K–F, the next winning draw earns only ordinary draw treatment. K–F–K earns the one-kong supplement. A flower claimed immediately uses the draw that delivered it, as required to allow 花糊牌例 §2. E §6.10 clarifies that the winning tile comes from the consecutive kong's supplement. Any uninterrupted suffix of two or more kongs qualifies once. §1.10 still applies by full combination.
* **Event provenance.** A hand win on a kong supplement must own at least the stated number of declared kongs. A robbed tile must be the winner's only copy since the opponent supplies it from a set of four. A win against a discard-called kong is an ordinary discard claim under 搶槓 §3. Both opening awards require an undeclared hand. Replacing flowers during the deal can preserve the opening opportunity under 配牌 §§5–7. The host supplies chronology, the final-wall fact and East's concealed-kong history. The conversion function takes only final 3–10 faan, since Z gives amounts only for that range.
* **Bot analysis.** HKMA defines winning forms and readiness. For shanten the library uses the minimum shortage to a physically possible target minus one. Fixed kongs reserve their fourth copy. Visibility limits available improving copies independently of this structural distance. Discard analysis starts with fourteen structural tiles and retains the discard among the visible copies when examining the thirteen left.

## Verification coverage

`PublishedExamplesTest` asserts complete award lists and totals for all five
illustrations. `ScoringTest` and `FlowerTest` exercise the ledger rows, minimum,
ceiling and conditions listed above, including the three §1.10 histories and
all eight conversion rows. `HongKongMahjongTest` checks shanten, waits,
discards, fixed groups, visible copies, immutable snapshots, exclusion of a
seven-pairs-only shape and improving draws against seeded direct enumeration.
