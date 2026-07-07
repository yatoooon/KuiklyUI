package com.aipoker.preflop

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class PreflopTrainingReducerTest {

    @Test
    fun inspectingRangeDoesNotAnswerQuiz() {
        val reducer = reducer(10, 11)
        val initial = reducer.initialState()

        val inspected = reducer.inspectHand(initial, handIndex("AA"))

        assertEquals(handIndex("AA"), inspected.inspectedHandIndex)
        assertIs<QuizState.AwaitingAnswer>(inspected.quizState)
        assertEquals(TrainingScore(), inspected.score)
        assertEquals(initial.quizHandIndex, inspected.quizHandIndex)
    }

    @Test
    fun answerIsCountedOnlyOnce() {
        val reducer = reducer(handIndex("AA"))
        val initial = reducer.initialState()

        val answered = reducer.submitAnswer(initial, RangeAction.RAISE)
        val duplicate = reducer.submitAnswer(answered, RangeAction.FOLD)

        assertEquals(TrainingScore(answered = 1, correct = 1), answered.score)
        assertIs<QuizState.Answered>(answered.quizState)
        assertSame(answered, duplicate)
    }

    @Test
    fun changingScenarioStartsFreshQuestionAndKeepsSessionScore() {
        val reducer = reducer(handIndex("AA"), handIndex("72o"))
        val initial = reducer.initialState()
        val answered = reducer.submitAnswer(initial, RangeAction.RAISE)

        val changed = reducer.selectPosition(answered, TablePosition.BB)

        assertEquals(TablePosition.BB, changed.selection.heroPosition)
        assertFalse(changed.selection.spot == PreflopSpot.UNOPENED)
        assertIs<QuizState.AwaitingAnswer>(changed.quizState)
        assertEquals(answered.score, changed.score)
        assertNotEquals(answered.quizHandIndex, changed.quizHandIndex)
    }

    @Test
    fun mixedDistributionRequiresExactlyOneHundredPercent() {
        val mixed = ActionDistribution.mixed(
            mapOf(
                RangeAction.CALL to 7_500,
                RangeAction.RAISE to 2_500,
            ),
        )

        assertEquals(7_500, mixed.frequencyOf(RangeAction.CALL))
        assertEquals(RangeAction.CALL, mixed.primaryAction)
        assertFailsWith<IllegalArgumentException> {
            ActionDistribution.mixed(
                mapOf(
                    RangeAction.CALL to 5_000,
                    RangeAction.RAISE to 4_999,
                ),
            )
        }
    }

    @Test
    fun randomSourceNeverRepeatsPreviousQuestion() {
        repeat(200) {
            assertTrue(RandomQuestionSource.nextHandIndex(169, 42) != 42)
        }
    }

    private fun reducer(vararg handIndexes: Int): PreflopTrainingReducer =
        PreflopTrainingReducer(
            repository = PreflopRangeCatalog,
            questionSource = SequenceQuestionSource(handIndexes.toList()),
        )

    private fun handIndex(label: String): Int =
        PreflopRangeCatalog.hands.indexOfFirst { it.label == label }

    private class SequenceQuestionSource(
        private val indexes: List<Int>,
    ) : QuestionSource {
        private var next = 0

        override fun nextHandIndex(handCount: Int, previousIndex: Int?): Int =
            indexes[next++]
    }
}
