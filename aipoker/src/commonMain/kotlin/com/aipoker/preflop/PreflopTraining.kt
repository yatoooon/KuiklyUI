package com.aipoker.preflop

import kotlin.random.Random

internal interface QuestionSource {
    fun nextHandIndex(handCount: Int, previousIndex: Int?): Int
}

internal object RandomQuestionSource : QuestionSource {
    override fun nextHandIndex(handCount: Int, previousIndex: Int?): Int {
        require(handCount > 0) { "At least one hand is required" }
        if (handCount == 1) return 0
        if (previousIndex == null) return Random.nextInt(handCount)

        val candidate = Random.nextInt(handCount - 1)
        return if (candidate >= previousIndex) candidate + 1 else candidate
    }
}

internal sealed class QuizState {
    object AwaitingAnswer : QuizState()

    data class Answered(
        val selected: RangeAction,
        val expected: RangeAction,
    ) : QuizState()
}

internal data class TrainingScore(
    val answered: Int = 0,
    val correct: Int = 0,
)

internal data class PreflopTrainingState(
    val selection: PreflopSelection,
    val quizHandIndex: Int,
    val quizState: QuizState = QuizState.AwaitingAnswer,
    val score: TrainingScore = TrainingScore(),
    val inspectedHandIndex: Int? = null,
)

internal class PreflopTrainingReducer(
    private val repository: PreflopStrategyRepository,
    private val questionSource: QuestionSource = RandomQuestionSource,
) {
    private val selectionNormalizer = PreflopSelectionNormalizer(repository)

    fun initialState(
        selection: PreflopSelection = PreflopSelection(),
    ): PreflopTrainingState {
        require(repository.isSupported(selection.toScenario())) {
            "Unsupported initial preflop selection: $selection"
        }
        return PreflopTrainingState(
            selection = selection,
            quizHandIndex = nextHandIndex(previousIndex = null),
        )
    }

    fun selectTableSize(
        state: PreflopTrainingState,
        tableSize: TableSize,
    ): PreflopTrainingState = changeSelection(
        state,
        selectionNormalizer.selectTableSize(state.selection, tableSize),
    )

    fun selectPosition(
        state: PreflopTrainingState,
        position: TablePosition,
    ): PreflopTrainingState = changeSelection(
        state,
        selectionNormalizer.selectPosition(state.selection, position),
    )

    fun selectSpot(
        state: PreflopTrainingState,
        spot: PreflopSpot,
    ): PreflopTrainingState = changeSelection(
        state,
        selectionNormalizer.selectSpot(state.selection, spot),
    )

    fun inspectHand(
        state: PreflopTrainingState,
        handIndex: Int,
    ): PreflopTrainingState {
        require(handIndex in repository.hands.indices) { "Unknown hand index: $handIndex" }
        return state.copy(inspectedHandIndex = handIndex)
    }

    fun submitAnswer(
        state: PreflopTrainingState,
        answer: RangeAction,
    ): PreflopTrainingState {
        if (state.quizState !is QuizState.AwaitingAnswer) return state

        val hand = repository.hands[state.quizHandIndex]
        val expected = repository.actionFor(state.selection.toScenario(), hand)
        return state.copy(
            quizState = QuizState.Answered(answer, expected),
            score = state.score.copy(
                answered = state.score.answered + 1,
                correct = state.score.correct + if (answer == expected) 1 else 0,
            ),
        )
    }

    fun nextQuestion(state: PreflopTrainingState): PreflopTrainingState = state.copy(
        quizHandIndex = nextHandIndex(state.quizHandIndex),
        quizState = QuizState.AwaitingAnswer,
    )

    private fun changeSelection(
        state: PreflopTrainingState,
        selection: PreflopSelection,
    ): PreflopTrainingState = state.copy(
        selection = selection,
        quizHandIndex = nextHandIndex(state.quizHandIndex),
        quizState = QuizState.AwaitingAnswer,
        inspectedHandIndex = null,
    )

    private fun nextHandIndex(previousIndex: Int?): Int {
        val index = questionSource.nextHandIndex(repository.hands.size, previousIndex)
        require(index in repository.hands.indices) {
            "Question source returned invalid hand index: $index"
        }
        return index
    }
}

internal fun PreflopSelection.toScenario(): PreflopScenario = PreflopScenario(
    heroPosition = heroPosition,
    spot = spot,
    tableSize = tableSize,
)
