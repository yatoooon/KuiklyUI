package com.aipoker.preflop

enum class TableSize(val label: String) {
    SIX_MAX("6人桌"),
    NINE_MAX("9人桌"),
}

enum class GameFormat(val label: String) {
    CASH("现金局"),
    TOURNAMENT("锦标赛"),
}

enum class TablePosition(val label: String) {
    UTG("UTG"),
    UTG_1("UTG+1"),
    UTG_2("UTG+2"),
    LJ("LJ"),
    HJ("HJ"),
    CO("CO"),
    BTN("BTN"),
    SB("SB"),
    BB("BB"),
}

enum class PreflopSpot(val label: String) {
    UNOPENED("无人入池"),
    VS_UTG_OPEN("面对 UTG 加注"),
    VS_UTG_1_OPEN("面对 UTG+1 加注"),
    VS_UTG_2_OPEN("面对 UTG+2 加注"),
    VS_LJ_OPEN("面对 LJ 加注"),
    VS_HJ_OPEN("面对 HJ 加注"),
    VS_CO_OPEN("面对 CO 加注"),
    VS_BTN_OPEN("面对 BTN 加注"),
    VS_SB_OPEN("面对 SB 加注"),
}

enum class RangeAction(val label: String) {
    FOLD("弃牌"),
    CALL("跟注"),
    RAISE("加注"),
}

data class StartingHand(
    val row: Int,
    val column: Int,
    val label: String,
)

data class PreflopScenario(
    val heroPosition: TablePosition,
    val spot: PreflopSpot,
    val tableSize: TableSize = TableSize.SIX_MAX,
    val parameters: StrategyParameters = PreflopStrategyProfiles.CASH_100_BB,
)

internal data class PreflopSelection(
    val tableSize: TableSize = TableSize.SIX_MAX,
    val heroPosition: TablePosition = TablePosition.BTN,
    val spot: PreflopSpot = PreflopSpot.UNOPENED,
)

/**
 * Versioned teaching ranges for a single documented baseline.
 *
 * The charts are explicit hand memberships rather than scores inferred at runtime. They remain
 * curated reference data, not solver output. Add a separately versioned chart before enabling a
 * different stack depth, ante, rake model, open size, or game format.
 */
object PreflopRangeCatalog : PreflopStrategyRepository {
    const val DATA_VERSION = "curated-cash-100bb-v2"
    const val DATA_LABEL = "教学参考 v2"

    override val metadata = StrategyMetadata(
        id = "aipoker.preflop.curated.cash.100bb",
        version = DATA_VERSION,
        displayName = DATA_LABEL,
        source = "AIPoker curated teaching baseline",
        parameters = PreflopStrategyProfiles.CASH_100_BB,
    )

    private val ranks = listOf("A", "K", "Q", "J", "T", "9", "8", "7", "6", "5", "4", "3", "2")

    override val hands: List<StartingHand> = buildList {
        ranks.indices.forEach { row ->
            ranks.indices.forEach { column ->
                val label = when {
                    row == column -> ranks[row] + ranks[column]
                    row < column -> ranks[row] + ranks[column] + "s"
                    else -> ranks[column] + ranks[row] + "o"
                }
                add(StartingHand(row, column, label))
            }
        }
    }

    private val handLabels = hands.map { it.label }.toSet()

    private data class ActionChart(
        val raise: Set<String>,
        val call: Set<String> = emptySet(),
        val mixed: Map<String, ActionDistribution> = emptyMap(),
    ) {
        init {
            mixed.forEach { (hand, distribution) ->
                require(hand in raise || hand in call) {
                    "Mixed hand must be part of a non-fold action: $hand"
                }
                require(distribution.primaryAction == actionFor(hand)) {
                    "Mixed hand primary action must match chart action: $hand"
                }
            }
        }

        fun distributionFor(hand: StartingHand): ActionDistribution =
            mixed[hand.label] ?: ActionDistribution.pure(actionFor(hand))

        fun actionFor(hand: StartingHand): RangeAction = when (hand.label) {
            in raise -> RangeAction.RAISE
            in call -> RangeAction.CALL
            else -> RangeAction.FOLD
        }

        private fun actionFor(hand: String): RangeAction = when (hand) {
            in raise -> RangeAction.RAISE
            in call -> RangeAction.CALL
            else -> RangeAction.FOLD
        }
    }

    private val sixMaxUnopened = mapOf(
        TablePosition.UTG to opening(
            "44+ A5s+ ATo+ K9s+ KQo Q9s+ J9s+ T9s 98s 87s",
            mixedRaise = "44 A5s ATo K9s Q9s J9s 87s",
        ),
        TablePosition.HJ to opening(
            "33+ A2s+ A9o+ K8s+ KTo+ Q9s+ QTo+ J9s+ JTo T8s+ 98s 87s 76s",
            mixedRaise = "33 A2s A9o K8s KTo Q9s QTo J9s JTo T8s 76s",
        ),
        TablePosition.CO to opening(
            "22+ A2s+ A8o+ K5s+ KTo+ Q8s+ QTo+ J8s+ JTo T8s+ T9o 97s 87s 76s 65s",
            mixedRaise = "22 A2s A8o K5s KTo Q8s QTo J8s JTo T8s T9o 65s",
        ),
        TablePosition.BTN to opening(
            "22+ A2s+ A2o+ K2s+ K7o+ Q5s+ Q8o+ J7s+ J8o+ T7s+ T8o+ " +
                "98s 97s 96s 98o 87s 86s 87o 76s 75s 65s 64s 54s",
            mixedRaise = "K7o Q8o J8o T8o 98o 87o 64s",
        ),
        TablePosition.SB to opening(
            "22+ A2s+ A2o+ K4s+ K8o+ Q6s+ Q9o+ J7s+ J9o+ T7s+ T9o " +
                "98s 97s 87s 86s 76s 65s 54s",
            mixedRaise = "K8o Q9o J9o T9o 54s",
        ),
    )

    private val nineMaxUnopened = mapOf(
        TablePosition.UTG to opening(
            "77+ ATs+ AJo+ KQs KQo A5s A4s",
        ),
        TablePosition.UTG_1 to opening(
            "66+ A9s+ ATo+ KJs+ KQo QJs A5s",
        ),
        TablePosition.UTG_2 to opening(
            "55+ A8s+ ATo+ KTs+ KQo QTs+ JTs T9s A5s A4s",
        ),
        TablePosition.LJ to sixMaxUnopened.getValue(TablePosition.UTG),
        TablePosition.HJ to sixMaxUnopened.getValue(TablePosition.HJ),
        TablePosition.CO to sixMaxUnopened.getValue(TablePosition.CO),
        TablePosition.BTN to sixMaxUnopened.getValue(TablePosition.BTN),
        TablePosition.SB to sixMaxUnopened.getValue(TablePosition.SB),
    )

    private val earlyOpenResponse = response(
        raise = "QQ+ AKs AKo",
        call = "22+ AJs+ AQo+ KQs KJs QJs JTs T9s",
        mixedRaise = "QQ AKo",
        mixedCall = "22 33 AJs KJs QJs JTs T9s",
    )
    private val middleOpenResponse = response(
        raise = "JJ+ AQs+ AKo A5s",
        call = "22+ ATs+ AJo+ KTs+ KQo QTs+ JTs T9s 98s",
        mixedRaise = "JJ A5s",
        mixedCall = "22 33 ATs AJo KTs QTs 98s",
    )
    private val hijackOpenResponse = response(
        raise = "JJ+ AQs+ AKo A5s A4s",
        call = "22+ A9s+ AJo+ KTs+ KQo QTs+ JTs T9s 98s 87s",
        mixedRaise = "JJ A5s A4s",
        mixedCall = "22 A9s AJo KTs QTs 87s",
    )
    private val cutoffOpenResponse = response(
        raise = "TT+ AQs+ AKo A5s A4s",
        call = "22+ A9s+ ATo+ KTs+ KQo QTs+ JTs T9s 98s 87s",
        mixedRaise = "TT A5s A4s",
        mixedCall = "22 A9s ATo KTs QTs 87s",
    )
    private val buttonOpenResponse = response(
        raise = "99+ AJs+ AQo+ KQs A5s A4s",
        call = "22+ A8s+ ATo+ K9s+ KJo+ Q9s+ QJo J9s+ JTo T8s+ T9o 98s 87s 76s",
        mixedRaise = "99 AJs A5s A4s",
        mixedCall = "22 A8s ATo K9s Q9s J9s JTo T8s T9o 76s",
    )
    private val smallBlindOpenResponse = response(
        raise = "88+ ATs+ AJo+ KQs A5s A4s",
        call = "22+ A2s+ A8o+ K8s+ KTo+ Q8s+ QTo+ J8s+ JTo T8s+ T9o " +
            "98s 97s 87s 76s 65s",
        mixedRaise = "88 ATs AJo A5s A4s",
        mixedCall = "22 A2s A8o K8s KTo Q8s QTo J8s JTo 65s",
    )

    private val positionsByTableSize = mapOf(
        TableSize.SIX_MAX to listOf(
            TablePosition.UTG,
            TablePosition.HJ,
            TablePosition.CO,
            TablePosition.BTN,
            TablePosition.SB,
            TablePosition.BB,
        ),
        TableSize.NINE_MAX to TablePosition.values().toList(),
    )

    private val openSpotByPosition = mapOf(
        TablePosition.UTG to PreflopSpot.VS_UTG_OPEN,
        TablePosition.UTG_1 to PreflopSpot.VS_UTG_1_OPEN,
        TablePosition.UTG_2 to PreflopSpot.VS_UTG_2_OPEN,
        TablePosition.LJ to PreflopSpot.VS_LJ_OPEN,
        TablePosition.HJ to PreflopSpot.VS_HJ_OPEN,
        TablePosition.CO to PreflopSpot.VS_CO_OPEN,
        TablePosition.BTN to PreflopSpot.VS_BTN_OPEN,
        TablePosition.SB to PreflopSpot.VS_SB_OPEN,
    )

    private val spotsByPosition = buildMap {
        positionsByTableSize.forEach { (tableSize, positionOrder) ->
            positionOrder.forEachIndexed { heroIndex, position ->
                val facingEarlierOpen = positionOrder.take(heroIndex).mapNotNull(openSpotByPosition::get)
                val spots = if (position == TablePosition.BB) {
                    facingEarlierOpen
                } else {
                    listOf(PreflopSpot.UNOPENED) + facingEarlierOpen
                }
                put(ChartPosition(tableSize, position), spots)
            }
        }
    }

    private val chartsByScenario by lazy {
        buildMap {
            positionsByTableSize.forEach { (tableSize, positions) ->
                positions.forEach { position ->
                    availableSpots(position, tableSize).forEach { spot ->
                        val key = ChartKey(tableSize, position, spot)
                        put(key, createChart(key))
                    }
                }
            }
        }
    }

    override fun isSupported(scenario: PreflopScenario): Boolean =
        scenario.parameters == metadata.parameters &&
            ChartKey(scenario.tableSize, scenario.heroPosition, scenario.spot) in chartsByScenario

    override fun availablePositions(tableSize: TableSize): List<TablePosition> =
        positionsByTableSize.getValue(tableSize)

    override fun availableSpots(
        position: TablePosition,
        tableSize: TableSize,
    ): List<PreflopSpot> = spotsByPosition[ChartPosition(tableSize, position)].orEmpty()

    override fun distributionFor(
        scenario: PreflopScenario,
        hand: StartingHand,
    ): ActionDistribution {
        require(hand.label in handLabels) { "Unknown starting hand: ${hand.label}" }
        require(scenario.parameters == metadata.parameters) {
            "Unsupported preflop parameters for $DATA_VERSION: ${scenario.parameters}"
        }
        val chart = chartsByScenario[
            ChartKey(scenario.tableSize, scenario.heroPosition, scenario.spot)
        ] ?: throw IllegalArgumentException(
            "Unsupported preflop scenario for $DATA_VERSION: $scenario"
        )
        return chart.distributionFor(hand)
    }

    override fun actionFor(
        scenario: PreflopScenario,
        hand: StartingHand,
    ): RangeAction {
        require(hand.label in handLabels) { "Unknown starting hand: ${hand.label}" }
        require(scenario.parameters == metadata.parameters) {
            "Unsupported preflop parameters for $DATA_VERSION: ${scenario.parameters}"
        }
        val chart = chartsByScenario[
            ChartKey(scenario.tableSize, scenario.heroPosition, scenario.spot)
        ] ?: throw IllegalArgumentException(
            "Unsupported preflop scenario for $DATA_VERSION: $scenario"
        )
        return chart.actionFor(hand)
    }

    private fun createChart(key: ChartKey): ActionChart {
        val scenario = PreflopScenario(
            heroPosition = key.heroPosition,
            spot = key.spot,
            tableSize = key.tableSize,
        )
        return if (scenario.spot == PreflopSpot.UNOPENED) {
            val charts = when (scenario.tableSize) {
                TableSize.SIX_MAX -> sixMaxUnopened
                TableSize.NINE_MAX -> nineMaxUnopened
            }
            charts.getValue(scenario.heroPosition)
        } else {
            responseChart(scenario)
        }
    }

    private fun responseChart(scenario: PreflopScenario): ActionChart {
        val base = when (scenario.spot) {
            PreflopSpot.VS_UTG_OPEN,
            PreflopSpot.VS_UTG_1_OPEN,
            PreflopSpot.VS_UTG_2_OPEN,
            -> earlyOpenResponse
            PreflopSpot.VS_LJ_OPEN -> middleOpenResponse
            PreflopSpot.VS_HJ_OPEN -> hijackOpenResponse
            PreflopSpot.VS_CO_OPEN -> cutoffOpenResponse
            PreflopSpot.VS_BTN_OPEN -> buttonOpenResponse
            PreflopSpot.VS_SB_OPEN -> smallBlindOpenResponse
            PreflopSpot.UNOPENED -> error("Unopened pots use position charts")
        }

        val extraCalls = when (scenario.heroPosition) {
            TablePosition.BB -> when (scenario.spot) {
                PreflopSpot.VS_UTG_OPEN,
                PreflopSpot.VS_UTG_1_OPEN,
                PreflopSpot.VS_UTG_2_OPEN,
                -> range("A9s+ K9s+ Q9s+ J9s+ T8s+ 98s 87s 76s ATo+ KJo+ QJo")
                PreflopSpot.VS_LJ_OPEN,
                PreflopSpot.VS_HJ_OPEN,
                -> range("A2s+ A9o+ K8s+ KTo+ Q8s+ QTo+ J8s+ JTo T8s+ 98s 87s 76s 65s")
                PreflopSpot.VS_CO_OPEN,
                PreflopSpot.VS_BTN_OPEN,
                -> range(
                    "A2s+ A7o+ K5s+ K9o+ Q7s+ Q9o+ J7s+ J9o+ T7s+ T9o " +
                        "98s 97s 87s 86s 76s 65s 54s",
                )
                PreflopSpot.VS_SB_OPEN -> range(
                    "A2s+ A2o+ K2s+ K7o+ Q5s+ Q8o+ J7s+ J8o+ T7s+ T8o+ " +
                        "98s 97s 98o 87s 86s 87o 76s 75s 65s 64s 54s",
                )
                PreflopSpot.UNOPENED -> emptySet()
            }
            TablePosition.BTN -> range("A8s+ K9s+ Q9s+ J9s+ T9s 98s 87s ATo+ KJo+ QJo")
            TablePosition.CO -> range("ATs+ KTs+ QTs+ JTs T9s AJo+ KQo")
            else -> emptySet()
        }

        val extraRaiseSpec = when {
            scenario.heroPosition == TablePosition.BB &&
                scenario.spot == PreflopSpot.VS_SB_OPEN ->
                "77+ A9s+ ATo+ KJs+ KQo QJs A5s A4s"
            scenario.heroPosition == TablePosition.BB &&
                scenario.spot == PreflopSpot.VS_BTN_OPEN ->
                "88+ ATs+ AJo+ KQs A5s A4s"
            scenario.heroPosition == TablePosition.SB &&
                scenario.spot == PreflopSpot.VS_BTN_OPEN ->
                "88+ ATs+ AJo+ KQs A5s A4s"
            else -> ""
        }
        val extraRaises = range(extraRaiseSpec)
        val mixedExtraCalls = mixedActionFold(extraCallMixSpec(scenario), RangeAction.CALL)
        val mixedExtraRaises = mixedActionFold(extraRaiseMixSpec(scenario, extraRaiseSpec), RangeAction.RAISE)

        val raises = base.raise + extraRaises
        return ActionChart(
            raise = raises,
            call = (base.call + extraCalls) - raises,
            mixed = base.mixed + mixedExtraCalls + mixedExtraRaises,
        )
    }

    private fun opening(
        spec: String,
        mixedRaise: String = "",
    ): ActionChart {
        val raiseHands = range(spec)
        val mixed = mixedRaiseFold(mixedRaise)
        require(mixed.keys.all { it in raiseHands }) {
            "Mixed raise hands must be included in opening range: ${mixed.keys - raiseHands}"
        }
        return ActionChart(raise = raiseHands, mixed = mixed)
    }

    private fun response(
        raise: String,
        call: String,
        mixedRaise: String = "",
        mixedCall: String = "",
    ): ActionChart {
        val raiseHands = range(raise)
        val callHands = range(call) - raiseHands
        val mixedRaises = mixedActionFold(mixedRaise, RangeAction.RAISE)
        val mixedCalls = mixedActionFold(mixedCall, RangeAction.CALL)
        require(mixedRaises.keys.all { it in raiseHands }) {
            "Mixed raise hands must be included in raise range: ${mixedRaises.keys - raiseHands}"
        }
        require(mixedCalls.keys.all { it in callHands }) {
            "Mixed call hands must be included in call range: ${mixedCalls.keys - callHands}"
        }
        return ActionChart(
            raise = raiseHands,
            call = callHands,
            mixed = mixedRaises + mixedCalls,
        )
    }

    private fun mixedRaiseFold(spec: String): Map<String, ActionDistribution> =
        mixedActionFold(spec, RangeAction.RAISE)

    private fun mixedActionFold(
        spec: String,
        action: RangeAction,
    ): Map<String, ActionDistribution> =
        range(spec).associateWith {
            ActionDistribution.mixed(
                mapOf(
                    action to 6_000,
                    RangeAction.FOLD to 4_000,
                ),
            )
        }

    private fun extraCallMixSpec(scenario: PreflopScenario): String =
        when (scenario.heroPosition) {
            TablePosition.BB -> when (scenario.spot) {
                PreflopSpot.VS_UTG_OPEN,
                PreflopSpot.VS_UTG_1_OPEN,
                PreflopSpot.VS_UTG_2_OPEN,
                -> "A9s K9s Q9s J9s T8s 76s ATo KJo QJo"
                PreflopSpot.VS_LJ_OPEN,
                PreflopSpot.VS_HJ_OPEN,
                -> "A2s A9o K8s KTo Q8s QTo J8s JTo 65s"
                PreflopSpot.VS_CO_OPEN,
                PreflopSpot.VS_BTN_OPEN,
                -> "A2s A7o K5s K9o Q7s Q9o J7s J9o T7s T9o 54s"
                PreflopSpot.VS_SB_OPEN -> "A2o K2s K7o Q5s Q8o J7s J8o T7s T8o 54s"
                PreflopSpot.UNOPENED -> ""
            }
            TablePosition.BTN -> "A8s K9s Q9s J9s 87s ATo KJo QJo"
            TablePosition.CO -> "ATs KTs QTs JTs T9s"
            else -> ""
        }

    private fun extraRaiseMixSpec(
        scenario: PreflopScenario,
        extraRaiseSpec: String,
    ): String {
        if (extraRaiseSpec.isBlank()) return ""
        return when {
            scenario.heroPosition == TablePosition.BB &&
                scenario.spot == PreflopSpot.VS_SB_OPEN -> "77 A9s A5s A4s"
            scenario.heroPosition == TablePosition.BB &&
                scenario.spot == PreflopSpot.VS_BTN_OPEN -> "88 ATs AJo A5s A4s"
            scenario.heroPosition == TablePosition.SB &&
                scenario.spot == PreflopSpot.VS_BTN_OPEN -> "88 ATs AJo A5s A4s"
            else -> ""
        }
    }

    /**
     * Parses the limited range notation used by this file: exact hands and `+` expansions such as
     * `77+`, `ATs+`, and `AJo+`. Keeping the accepted grammar small makes chart review mechanical.
     */
    private fun range(spec: String): Set<String> = buildSet {
        spec.split(" ").filter { it.isNotBlank() }.forEach { token ->
            if (!token.endsWith("+")) {
                require(token in handLabels) { "Unknown starting hand: $token" }
                add(token)
                return@forEach
            }

            val hand = token.dropLast(1)
            if (hand.length == 2 && hand[0] == hand[1]) {
                val start = ranks.indexOf(hand[0].toString())
                require(start >= 0) { "Unknown pair range: $token" }
                for (index in 0..start) {
                    add(ranks[index] + ranks[index])
                }
                return@forEach
            }

            require(hand.length == 3 && hand[2] in listOf('s', 'o')) {
                "Unsupported range token: $token"
            }
            val highIndex = ranks.indexOf(hand[0].toString())
            val lowIndex = ranks.indexOf(hand[1].toString())
            require(highIndex >= 0 && lowIndex > highIndex) { "Invalid range token: $token" }
            for (index in (highIndex + 1)..lowIndex) {
                add(ranks[highIndex] + ranks[index] + hand[2])
            }
        }
    }

    private data class ChartPosition(
        val tableSize: TableSize,
        val heroPosition: TablePosition,
    )

    private data class ChartKey(
        val tableSize: TableSize,
        val heroPosition: TablePosition,
        val spot: PreflopSpot,
    )
}
