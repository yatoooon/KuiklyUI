package com.aipoker.preflop

data class StrategyParameters(
    val gameFormat: GameFormat,
    val stackDepthBb: Int,
    val anteHundredthsBb: Int,
    val rakeBasisPoints: Int,
    val openSizeHundredthsBb: Int,
) {
    init {
        require(stackDepthBb > 0) { "Stack depth must be positive" }
        require(anteHundredthsBb >= 0) { "Ante cannot be negative" }
        require(rakeBasisPoints in 0..10_000) { "Rake must be between 0 and 10000 basis points" }
        require(openSizeHundredthsBb > 0) { "Open size must be positive" }
    }
}

object PreflopStrategyProfiles {
    val CASH_100_BB = StrategyParameters(
        gameFormat = GameFormat.CASH,
        stackDepthBb = 100,
        anteHundredthsBb = 0,
        rakeBasisPoints = 500,
        openSizeHundredthsBb = 250,
    )
}

data class StrategyMetadata(
    val id: String,
    val version: String,
    val displayName: String,
    val source: String,
    val parameters: StrategyParameters,
)

class ActionDistribution private constructor(
    frequenciesBasisPoints: Map<RangeAction, Int>,
) {
    val frequenciesBasisPoints: Map<RangeAction, Int> = frequenciesBasisPoints.toMap()

    init {
        require(this.frequenciesBasisPoints.isNotEmpty()) { "Action distribution cannot be empty" }
        require(this.frequenciesBasisPoints.values.all { it > 0 }) {
            "Action frequencies must be positive"
        }
        require(this.frequenciesBasisPoints.values.sum() == TOTAL_BASIS_POINTS) {
            "Action frequencies must sum to $TOTAL_BASIS_POINTS"
        }
    }

    fun frequencyOf(action: RangeAction): Int = frequenciesBasisPoints[action] ?: 0

    val primaryAction: RangeAction
        get() = RangeAction.values().maxByOrNull(::frequencyOf)
            ?: error("Action distribution cannot be empty")

    override fun equals(other: Any?): Boolean =
        other is ActionDistribution &&
            frequenciesBasisPoints == other.frequenciesBasisPoints

    override fun hashCode(): Int = frequenciesBasisPoints.hashCode()

    override fun toString(): String =
        "ActionDistribution(frequenciesBasisPoints=$frequenciesBasisPoints)"

    companion object {
        const val TOTAL_BASIS_POINTS = 10_000

        fun pure(action: RangeAction): ActionDistribution =
            ActionDistribution(mapOf(action to TOTAL_BASIS_POINTS))

        fun mixed(frequenciesBasisPoints: Map<RangeAction, Int>): ActionDistribution =
            ActionDistribution(frequenciesBasisPoints.filterValues { it != 0 })
    }
}

interface PreflopStrategyRepository {
    val metadata: StrategyMetadata
    val hands: List<StartingHand>

    fun isSupported(scenario: PreflopScenario): Boolean

    fun availablePositions(tableSize: TableSize): List<TablePosition>

    fun availableSpots(
        position: TablePosition,
        tableSize: TableSize = TableSize.SIX_MAX,
    ): List<PreflopSpot>

    fun distributionFor(
        scenario: PreflopScenario,
        hand: StartingHand,
    ): ActionDistribution

    fun actionFor(
        scenario: PreflopScenario,
        hand: StartingHand,
    ): RangeAction = distributionFor(scenario, hand).primaryAction
}

internal class PreflopSelectionNormalizer(
    private val repository: PreflopStrategyRepository,
) {
    fun selectTableSize(
        selection: PreflopSelection,
        tableSize: TableSize,
    ): PreflopSelection {
        val positions = repository.availablePositions(tableSize)
        val position = selection.heroPosition.takeIf { it in positions } ?: positions.first()
        return normalized(tableSize, position, selection.spot)
    }

    fun selectPosition(
        selection: PreflopSelection,
        position: TablePosition,
    ): PreflopSelection {
        require(position in repository.availablePositions(selection.tableSize)) {
            "$position is unavailable at ${selection.tableSize}"
        }
        return normalized(selection.tableSize, position, selection.spot)
    }

    fun selectSpot(
        selection: PreflopSelection,
        spot: PreflopSpot,
    ): PreflopSelection {
        require(spot in repository.availableSpots(selection.heroPosition, selection.tableSize)) {
            "$spot is unavailable for ${selection.heroPosition} at ${selection.tableSize}"
        }
        return selection.copy(spot = spot)
    }

    private fun normalized(
        tableSize: TableSize,
        position: TablePosition,
        preferredSpot: PreflopSpot,
    ): PreflopSelection {
        val spots = repository.availableSpots(position, tableSize)
        val spot = preferredSpot.takeIf { it in spots } ?: spots.first()
        return PreflopSelection(tableSize, position, spot)
    }
}
