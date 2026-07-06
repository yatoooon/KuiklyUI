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
    val gameFormat: GameFormat = GameFormat.CASH,
    val stackDepthBb: Int = 100,
    val anteBb: Float = 0f,
    val rakePercent: Int = 5,
    val openSizeBb: Float = 2.5f,
)

/**
 * UI integration data only. These thresholds are deliberately not presented as solved GTO data.
 * Replace [actionFor] with imported solver frequencies before using this for strategy decisions.
 */
object PreflopRangeCatalog {
    private val ranks = listOf("A", "K", "Q", "J", "T", "9", "8", "7", "6", "5", "4", "3", "2")

    val hands: List<StartingHand> = buildList {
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

    fun availablePositions(tableSize: TableSize): List<TablePosition> = when (tableSize) {
        TableSize.SIX_MAX -> listOf(
            TablePosition.UTG,
            TablePosition.HJ,
            TablePosition.CO,
            TablePosition.BTN,
            TablePosition.SB,
            TablePosition.BB,
        )
        TableSize.NINE_MAX -> TablePosition.values().toList()
    }

    fun availableSpots(
        position: TablePosition,
        tableSize: TableSize = TableSize.SIX_MAX,
    ): List<PreflopSpot> {
        val positionOrder = availablePositions(tableSize)
        val openSpotByPosition = mapOf(
            TablePosition.UTG to PreflopSpot.VS_UTG_OPEN,
            TablePosition.UTG_1 to PreflopSpot.VS_UTG_1_OPEN,
            TablePosition.UTG_2 to PreflopSpot.VS_UTG_2_OPEN,
            TablePosition.LJ to PreflopSpot.VS_LJ_OPEN,
            TablePosition.HJ to PreflopSpot.VS_HJ_OPEN,
            TablePosition.CO to PreflopSpot.VS_CO_OPEN,
            TablePosition.BTN to PreflopSpot.VS_BTN_OPEN,
            TablePosition.SB to PreflopSpot.VS_SB_OPEN,
        )
        val heroIndex = positionOrder.indexOf(position)
        if (heroIndex < 0) return listOf(PreflopSpot.UNOPENED)
        return listOf(PreflopSpot.UNOPENED) +
            positionOrder.take(heroIndex).mapNotNull { openSpotByPosition[it] }
    }

    @Deprecated("Use availableSpots(position, tableSize)")
    private fun legacyAvailableSpots(position: TablePosition): List<PreflopSpot> {
        val earlierOpens = when (position) {
            TablePosition.UTG -> emptyList()
            TablePosition.UTG_1 -> listOf(PreflopSpot.VS_UTG_OPEN)
            TablePosition.UTG_2 -> listOf(
                PreflopSpot.VS_UTG_OPEN,
                PreflopSpot.VS_UTG_1_OPEN,
            )
            TablePosition.LJ -> listOf(
                PreflopSpot.VS_UTG_OPEN,
                PreflopSpot.VS_UTG_1_OPEN,
                PreflopSpot.VS_UTG_2_OPEN,
            )
            TablePosition.HJ -> listOf(PreflopSpot.VS_UTG_OPEN)
            TablePosition.CO -> listOf(PreflopSpot.VS_UTG_OPEN, PreflopSpot.VS_HJ_OPEN)
            TablePosition.BTN -> listOf(
                PreflopSpot.VS_UTG_OPEN,
                PreflopSpot.VS_HJ_OPEN,
                PreflopSpot.VS_CO_OPEN,
            )
            TablePosition.SB -> listOf(
                PreflopSpot.VS_UTG_OPEN,
                PreflopSpot.VS_HJ_OPEN,
                PreflopSpot.VS_CO_OPEN,
                PreflopSpot.VS_BTN_OPEN,
            )
            TablePosition.BB -> listOf(
                PreflopSpot.VS_UTG_OPEN,
                PreflopSpot.VS_HJ_OPEN,
                PreflopSpot.VS_CO_OPEN,
                PreflopSpot.VS_BTN_OPEN,
                PreflopSpot.VS_SB_OPEN,
            )
        }
        return listOf(PreflopSpot.UNOPENED) + earlierOpens
    }

    fun actionFor(scenario: PreflopScenario, hand: StartingHand): RangeAction {
        val strength = handStrength(hand)
        if (scenario.spot == PreflopSpot.UNOPENED) {
            val openThreshold = when (scenario.heroPosition) {
                TablePosition.UTG -> 70
                TablePosition.UTG_1 -> 68
                TablePosition.UTG_2 -> 66
                TablePosition.LJ -> 64
                TablePosition.HJ -> 62
                TablePosition.CO -> 51
                TablePosition.BTN -> 37
                TablePosition.SB -> 43
                TablePosition.BB -> 101
            }
            val configAdjustment =
                stackAdjustment(scenario) + anteAdjustment(scenario) + rakeAdjustment(scenario)
            return if (strength >= openThreshold + configAdjustment) {
                RangeAction.RAISE
            } else {
                RangeAction.FOLD
            }
        }

        val openerPenalty = when (scenario.spot) {
            PreflopSpot.VS_UTG_OPEN -> 8
            PreflopSpot.VS_UTG_1_OPEN -> 7
            PreflopSpot.VS_UTG_2_OPEN -> 6
            PreflopSpot.VS_LJ_OPEN -> 5
            PreflopSpot.VS_HJ_OPEN -> 5
            PreflopSpot.VS_CO_OPEN -> 2
            PreflopSpot.VS_BTN_OPEN -> 0
            PreflopSpot.VS_SB_OPEN -> -4
            PreflopSpot.UNOPENED -> 0
        }
        val positionBonus = when (scenario.heroPosition) {
            TablePosition.BTN -> 4
            TablePosition.BB -> 7
            TablePosition.CO -> 2
            else -> 0
        }
        val sizePenalty = ((scenario.openSizeBb - 2f) * 5f).toInt()
        val adjusted = strength + positionBonus - openerPenalty - sizePenalty -
            stackAdjustment(scenario) - rakeAdjustment(scenario)
        return when {
            adjusted >= 86 -> RangeAction.RAISE
            adjusted >= 58 -> RangeAction.CALL
            else -> RangeAction.FOLD
        }
    }

    private fun stackAdjustment(scenario: PreflopScenario): Int = when {
        scenario.stackDepthBb <= 20 -> -5
        scenario.stackDepthBb <= 40 -> -2
        scenario.stackDepthBb >= 150 -> 2
        else -> 0
    }

    private fun anteAdjustment(scenario: PreflopScenario): Int =
        if (scenario.anteBb > 0f || scenario.gameFormat == GameFormat.TOURNAMENT) -3 else 0

    private fun rakeAdjustment(scenario: PreflopScenario): Int =
        if (scenario.gameFormat == GameFormat.CASH) scenario.rakePercent / 2 else 0

    private fun handStrength(hand: StartingHand): Int {
        if (hand.row == hand.column) {
            return 100 - hand.row * 4
        }
        val highRankIndex = minOf(hand.row, hand.column)
        val lowRankIndex = maxOf(hand.row, hand.column)
        val suitedBonus = if (hand.row < hand.column) 7 else 0
        val connectedBonus = when (lowRankIndex - highRankIndex) {
            1 -> 8
            2 -> 4
            else -> 0
        }
        return 88 - highRankIndex * 4 - lowRankIndex * 2 + suitedBonus + connectedBonus
    }
}
