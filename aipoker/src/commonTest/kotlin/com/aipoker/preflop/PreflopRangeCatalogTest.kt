package com.aipoker.preflop

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PreflopRangeCatalogTest {

    @Test
    fun canonicalGridContains169UniqueHands() {
        assertEquals(169, PreflopRangeCatalog.hands.size)
        assertEquals(169, PreflopRangeCatalog.hands.map { it.label }.toSet().size)
    }

    @Test
    fun onlyDocumentedBaselineIsSupported() {
        val baseline = scenario(TablePosition.BTN, PreflopSpot.UNOPENED)
        assertTrue(PreflopRangeCatalog.isSupported(baseline))

        val unsupported = baseline.copy(
            parameters = baseline.parameters.copy(stackDepthBb = 20),
        )
        assertFalse(PreflopRangeCatalog.isSupported(unsupported))
        assertFailsWith<IllegalArgumentException> {
            PreflopRangeCatalog.actionFor(unsupported, hand("AA"))
        }
    }

    @Test
    fun bigBlindDoesNotOfferAnUnopenedDecision() {
        val spots = PreflopRangeCatalog.availableSpots(TablePosition.BB, TableSize.SIX_MAX)
        assertFalse(PreflopSpot.UNOPENED in spots)
        assertTrue(PreflopSpot.VS_SB_OPEN in spots)
    }

    @Test
    fun selectingBigBlindAtomicallyReplacesUnopenedSpot() {
        val selection = PreflopSelection(
            tableSize = TableSize.NINE_MAX,
            heroPosition = TablePosition.BTN,
            spot = PreflopSpot.UNOPENED,
        )

        val bigBlind = PreflopSelectionNormalizer(PreflopRangeCatalog)
            .selectPosition(selection, TablePosition.BB)

        assertEquals(TablePosition.BB, bigBlind.heroPosition)
        assertFalse(bigBlind.spot == PreflopSpot.UNOPENED)
        assertTrue(
            PreflopRangeCatalog.isSupported(
                scenario(bigBlind.heroPosition, bigBlind.spot, bigBlind.tableSize),
            )
        )
    }

    @Test
    fun sixMaxOpeningRangesWidenTowardsTheButton() {
        val positions = listOf(
            TablePosition.UTG,
            TablePosition.HJ,
            TablePosition.CO,
            TablePosition.BTN,
        )
        val counts = positions.map { position ->
            PreflopRangeCatalog.hands.count {
                PreflopRangeCatalog.actionFor(
                    scenario(position, PreflopSpot.UNOPENED),
                    it,
                ) == RangeAction.RAISE
            }
        }

        assertEquals(counts.sorted(), counts)
        assertTrue(counts.zipWithNext().all { (earlier, later) -> earlier < later })
    }

    @Test
    fun sixMaxOpeningCoverageStaysWithinTeachingBaselineBounds() {
        val expectedBounds = mapOf(
            TablePosition.UTG to 12.0..20.0,
            TablePosition.HJ to 18.0..28.0,
            TablePosition.CO to 24.0..35.0,
            TablePosition.BTN to 38.0..55.0,
            TablePosition.SB to 32.0..50.0,
        )

        expectedBounds.forEach { (position, bounds) ->
            val scenario = scenario(position, PreflopSpot.UNOPENED)
            val combinations = PreflopRangeCatalog.hands
                .filter { action(scenario, it.label) == RangeAction.RAISE }
                .sumOf(::combinationCount)
            val percentage = combinations * 100.0 / 1326.0
            assertTrue(
                percentage in bounds,
                "$position opening coverage $percentage% is outside $bounds",
            )
        }
    }

    @Test
    fun openingChartsKeepPremiumAndTrashHandsSane() {
        val utg = scenario(TablePosition.UTG, PreflopSpot.UNOPENED)
        val button = scenario(TablePosition.BTN, PreflopSpot.UNOPENED)

        assertEquals(RangeAction.RAISE, action(utg, "AA"))
        assertEquals(RangeAction.RAISE, action(utg, "AKs"))
        assertEquals(RangeAction.FOLD, action(utg, "K7o"))
        assertEquals(RangeAction.RAISE, action(button, "K7o"))
        assertEquals(RangeAction.FOLD, action(button, "72o"))
    }

    @Test
    fun facingEarlyOpenDoesNotRankSuitedBroadwayAbovePremiumPairs() {
        val buttonVsUtg = scenario(TablePosition.BTN, PreflopSpot.VS_UTG_OPEN)

        assertEquals(RangeAction.RAISE, action(buttonVsUtg, "AA"))
        assertEquals(RangeAction.RAISE, action(buttonVsUtg, "QQ"))
        assertEquals(RangeAction.CALL, action(buttonVsUtg, "KQs"))
        assertEquals(RangeAction.FOLD, action(buttonVsUtg, "72o"))
    }

    @Test
    fun everyAvailableScenarioResolvesEveryCanonicalHand() {
        TableSize.values().forEach { tableSize ->
            PreflopRangeCatalog.availablePositions(tableSize).forEach { position ->
                PreflopRangeCatalog.availableSpots(position, tableSize).forEach { spot ->
                    val scenario = scenario(position, spot, tableSize)
                    PreflopRangeCatalog.hands.forEach {
                        PreflopRangeCatalog.actionFor(scenario, it)
                    }
                }
            }
        }
    }

    @Test
    fun pureCatalogActionsExposeFutureProofDistributions() {
        val distribution = PreflopRangeCatalog.distributionFor(
            scenario(TablePosition.BTN, PreflopSpot.UNOPENED),
            hand("AA"),
        )

        assertEquals(RangeAction.RAISE, distribution.primaryAction)
        assertEquals(
            ActionDistribution.TOTAL_BASIS_POINTS,
            distribution.frequencyOf(RangeAction.RAISE),
        )
        assertEquals(0, distribution.frequencyOf(RangeAction.CALL))
    }

    @Test
    fun curatedEdgeHandsExposeMixedFrequenciesWithoutChangingPrimaryAction() {
        val distribution = PreflopRangeCatalog.distributionFor(
            scenario(TablePosition.UTG, PreflopSpot.UNOPENED),
            hand("A5s"),
        )

        assertEquals(RangeAction.RAISE, distribution.primaryAction)
        assertEquals(6_000, distribution.frequencyOf(RangeAction.RAISE))
        assertEquals(4_000, distribution.frequencyOf(RangeAction.FOLD))
        assertEquals(RangeAction.RAISE, action(scenario(TablePosition.UTG, PreflopSpot.UNOPENED), "A5s"))
    }

    @Test
    fun facingOpenEdgeCallsExposeMixedFrequencies() {
        val distribution = PreflopRangeCatalog.distributionFor(
            scenario(TablePosition.BB, PreflopSpot.VS_BTN_OPEN),
            hand("A7o"),
        )

        assertEquals(RangeAction.CALL, distribution.primaryAction)
        assertEquals(6_000, distribution.frequencyOf(RangeAction.CALL))
        assertEquals(4_000, distribution.frequencyOf(RangeAction.FOLD))
        assertEquals(RangeAction.CALL, action(scenario(TablePosition.BB, PreflopSpot.VS_BTN_OPEN), "A7o"))
    }

    @Test
    fun facingOpenEdgeRaisesExposeMixedFrequencies() {
        val distribution = PreflopRangeCatalog.distributionFor(
            scenario(TablePosition.SB, PreflopSpot.VS_BTN_OPEN),
            hand("A5s"),
        )

        assertEquals(RangeAction.RAISE, distribution.primaryAction)
        assertEquals(6_000, distribution.frequencyOf(RangeAction.RAISE))
        assertEquals(4_000, distribution.frequencyOf(RangeAction.FOLD))
        assertEquals(RangeAction.RAISE, action(scenario(TablePosition.SB, PreflopSpot.VS_BTN_OPEN), "A5s"))
    }

    private fun scenario(
        position: TablePosition,
        spot: PreflopSpot,
        tableSize: TableSize = TableSize.SIX_MAX,
    ) = PreflopScenario(
        heroPosition = position,
        spot = spot,
        tableSize = tableSize,
    )

    private fun hand(label: String): StartingHand =
        PreflopRangeCatalog.hands.first { it.label == label }

    private fun action(scenario: PreflopScenario, label: String): RangeAction =
        PreflopRangeCatalog.actionFor(scenario, hand(label))

    private fun combinationCount(hand: StartingHand): Int = when {
        hand.row == hand.column -> 6
        hand.label.endsWith("s") -> 4
        else -> 12
    }
}
