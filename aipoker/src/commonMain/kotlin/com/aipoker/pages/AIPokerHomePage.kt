package com.aipoker.pages

import com.aipoker.preflop.ActionDistribution
import com.aipoker.preflop.PreflopRangeCatalog
import com.aipoker.preflop.PreflopSpot
import com.aipoker.preflop.PreflopTrainingReducer
import com.aipoker.preflop.QuizState
import com.aipoker.preflop.RangeAction
import com.aipoker.preflop.StartingHand
import com.aipoker.preflop.TablePosition
import com.aipoker.preflop.TableSize
import com.aipoker.preflop.toScenario
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.base.attr.AccessibilityRole
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Scroller
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View

@Page(AIPokerHomePage.PAGE_NAME, supportInLocal = true)
internal class AIPokerHomePage : Pager() {

    private val trainingReducer = PreflopTrainingReducer(PreflopRangeCatalog)
    private var trainingState by observable(trainingReducer.initialState())

    override fun body(): ViewBuilder {
        val ctx = this
        return {
            attr {
                backgroundColor(BACKGROUND)
            }

            Scroller scroller@{
                attr {
                    size(ctx.pageData.pageViewWidth, ctx.pageData.pageViewHeight)
                    showScrollerIndicator(false)
                }
                View content@{
                    attr {
                        width(ctx.contentWidth)
                        alignSelfCenter()
                        paddingTop(ctx.pageData.safeAreaInsets.top + ctx.scaled(18f))
                        paddingBottom(ctx.pageData.safeAreaInsets.bottom + ctx.scaled(24f))
                        paddingLeft(ctx.scaled(16f))
                        paddingRight(ctx.scaled(16f))
                    }
                    Text {
                        attr {
                            text("翻前范围训练")
                            color(Color.WHITE)
                            fontSize(ctx.scaled(26f))
                            fontWeightBold()
                        }
                    }
                    Text {
                        attr {
                            text(
                                "${ctx.selectedTableSize.label} · " +
                                    "${PreflopRangeCatalog.metadata.parameters.gameFormat.label} · " +
                                    "${PreflopRangeCatalog.metadata.parameters.stackDepthBb}BB · " +
                                    PreflopRangeCatalog.metadata.displayName
                            )
                            color(SECONDARY_TEXT)
                            fontSize(ctx.scaled(13f))
                            marginTop(ctx.scaled(5f))
                            marginBottom(ctx.scaled(22f))
                        }
                    }

                    ctx.parameterCard(this@content)

                    ctx.sectionTitle(this@content, "选择 Hero 位置")
                    View positions@{
                        attr {
                            flexDirectionRow()
                            flexWrapWrap()
                            marginTop(ctx.scaled(10f))
                            marginBottom(ctx.scaled(20f))
                        }
                        TablePosition.values().forEach { position ->
                            ctx.selectorChip(
                                parent = this@positions,
                                title = position.label,
                                selected = { ctx.selectedPosition == position },
                                enabled = {
                                    position in PreflopRangeCatalog.availablePositions(ctx.selectedTableSize)
                                },
                            ) {
                                if (position !in PreflopRangeCatalog.availablePositions(ctx.selectedTableSize)) {
                                    return@selectorChip
                                }
                                ctx.trainingState = ctx.trainingReducer.selectPosition(
                                    ctx.trainingState,
                                    position,
                                )
                            }
                        }
                    }

                    ctx.sectionTitle(this@content, "前序动作")
                    View {
                        attr {
                            flexDirectionRow()
                            flexWrapWrap()
                            marginTop(ctx.scaled(10f))
                            marginBottom(ctx.scaled(16f))
                        }
                        PreflopSpot.values().forEach { spot ->
                            View {
                                attr {
                                    val available = spot in PreflopRangeCatalog.availableSpots(
                                        ctx.selectedPosition,
                                        ctx.selectedTableSize,
                                    )
                                    height(ctx.scaled(34f))
                                    paddingLeft(ctx.scaled(12f))
                                    paddingRight(ctx.scaled(12f))
                                    marginRight(ctx.scaled(8f))
                                    marginBottom(ctx.scaled(8f))
                                    borderRadius(ctx.scaled(8f))
                                    allCenter()
                                    backgroundColor(
                                        when {
                                            !available -> DISABLED
                                            ctx.selectedSpot == spot -> ACCENT
                                            else -> SURFACE
                                        }
                                    )
                                    opacity(if (available) 1f else 0.4f)
                                    accessibility(
                                        "${spot.label}，" +
                                            if (available) {
                                                if (ctx.selectedSpot == spot) "已选择" else "可选择"
                                            } else {
                                                "不可选择"
                                            }
                                    )
                                    accessibilityRole(AccessibilityRole.BUTTON)
                                }
                                event {
                                    click {
                                        if (
                                            spot in PreflopRangeCatalog.availableSpots(
                                                ctx.selectedPosition,
                                                ctx.selectedTableSize,
                                            )
                                        ) {
                                            ctx.trainingState = ctx.trainingReducer.selectSpot(
                                                ctx.trainingState,
                                                spot,
                                            )
                                        }
                                    }
                                }
                                Text {
                                    attr {
                                        text(spot.label)
                                        color(if (ctx.selectedSpot == spot) BACKGROUND else Color.WHITE)
                                        fontSize(ctx.scaled(12f))
                                    }
                                }
                            }
                        }
                    }

                    ctx.rangeCard(this@content)
                    ctx.quizCard(this@content)
                }
            }
        }
    }

    private fun submitAnswer(answer: RangeAction) {
        trainingState = trainingReducer.submitAnswer(trainingState, answer)
    }

    private fun currentScenario() = trainingState.selection.toScenario()

    private val selectedPosition: TablePosition
        get() = trainingState.selection.heroPosition

    private val selectedSpot: PreflopSpot
        get() = trainingState.selection.spot

    private val selectedTableSize: TableSize
        get() = trainingState.selection.tableSize

    private fun sectionTitle(
        parent: com.tencent.kuikly.core.base.ViewContainer<*, *>,
        title: String,
    ) {
        val ctx = this
        parent.Text {
            attr {
                text(title)
                color(SECONDARY_TEXT)
                fontSize(ctx.scaled(12f))
                fontWeightMedium()
            }
        }
    }

    private fun selectorChip(
        parent: com.tencent.kuikly.core.base.ViewContainer<*, *>,
        title: String,
        selected: () -> Boolean,
        enabled: () -> Boolean = { true },
        onClick: () -> Unit,
    ) {
        val ctx = this
        parent.View {
            attr {
                width(ctx.scaled(52f))
                height(ctx.scaled(38f))
                marginRight(ctx.scaled(6f))
                marginBottom(ctx.scaled(6f))
                borderRadius(ctx.scaled(9f))
                allCenter()
                backgroundColor(
                    when {
                        !enabled() -> DISABLED
                        selected() -> ACCENT
                        else -> SURFACE
                    }
                )
                opacity(if (enabled()) 1f else 0.35f)
                accessibility(
                    "$title，" +
                        if (!enabled()) {
                            "不可选择"
                        } else if (selected()) {
                            "已选择"
                        } else {
                            "可选择"
                        }
                )
                accessibilityRole(AccessibilityRole.BUTTON)
            }
            event { click { onClick() } }
            Text {
                attr {
                    text(title)
                    color(if (selected()) BACKGROUND else Color.WHITE)
                    fontSize(ctx.scaled(12f))
                    fontWeightMedium()
                }
            }
        }
    }

    private fun parameterCard(parent: com.tencent.kuikly.core.base.ViewContainer<*, *>) {
        val ctx = this
        parent.View {
            attr {
                padding(ctx.scaled(12f))
                marginBottom(ctx.scaled(20f))
                borderRadius(ctx.scaled(14f))
                backgroundColor(SURFACE)
            }
            Text {
                attr {
                    text("牌局参数")
                    color(Color.WHITE)
                    fontSize(ctx.scaled(15f))
                    fontWeightBold()
                    marginBottom(ctx.scaled(12f))
                }
            }
            ctx.parameterRow(this, "人数", TableSize.values().map { it.label }) { index ->
                ctx.trainingState = ctx.trainingReducer.selectTableSize(
                    ctx.trainingState,
                    TableSize.values()[index],
                )
            }
            Text {
                attr {
                    text(ctx.baselineDescription())
                    color(SECONDARY_TEXT)
                    fontSize(ctx.scaled(11f))
                    marginTop(ctx.scaled(4f))
                }
            }
        }
    }

    private fun parameterRow(
        parent: com.tencent.kuikly.core.base.ViewContainer<*, *>,
        label: String,
        options: List<String>,
        selectedIndex: () -> Int = { selectedTableSize.ordinal },
        onSelect: (Int) -> Unit,
    ) {
        val ctx = this
        parent.Text {
            attr {
                text(label)
                color(SECONDARY_TEXT)
                fontSize(ctx.scaled(11f))
                marginTop(ctx.scaled(4f))
                marginBottom(ctx.scaled(7f))
            }
        }
        parent.View {
            attr {
                flexDirectionRow()
                flexWrapWrap()
                marginBottom(ctx.scaled(8f))
            }
            options.forEachIndexed { index, option ->
                View {
                    attr {
                        height(ctx.scaled(30f))
                        minWidth(ctx.scaled(58f))
                        paddingLeft(ctx.scaled(10f))
                        paddingRight(ctx.scaled(10f))
                        marginRight(ctx.scaled(7f))
                        marginBottom(ctx.scaled(6f))
                        borderRadius(ctx.scaled(7f))
                        allCenter()
                        backgroundColor(if (selectedIndex() == index) ACCENT else DISABLED)
                        accessibility("$option，${if (selectedIndex() == index) "已选择" else "可选择"}")
                        accessibilityRole(AccessibilityRole.BUTTON)
                    }
                    event { click { onSelect(index) } }
                    Text {
                        attr {
                            text(option)
                            color(if (selectedIndex() == index) BACKGROUND else Color.WHITE)
                            fontSize(ctx.scaled(11f))
                        }
                    }
                }
            }
        }
    }

    private fun rangeCard(parent: com.tencent.kuikly.core.base.ViewContainer<*, *>) {
        val ctx = this
        parent.View {
            attr {
                padding(ctx.scaled(12f))
                borderRadius(ctx.scaled(14f))
                backgroundColor(SURFACE)
            }
            View {
                attr {
                    flexDirectionRow()
                    justifyContentSpaceBetween()
                    marginBottom(ctx.scaled(10f))
                }
                Text {
                    attr {
                        text("${ctx.selectedPosition.label} · ${ctx.selectedSpot.label}")
                        color(Color.WHITE)
                        fontSize(ctx.scaled(15f))
                        fontWeightBold()
                    }
                }
                Text {
                    attr {
                        text("点击格子查看动作")
                        color(SECONDARY_TEXT)
                        fontSize(ctx.scaled(10f))
                    }
                }
            }
            val gridWidth = ctx.contentWidth - ctx.scaled(56f)
            val cellSize = gridWidth / 13f
            View grid@{
                attr {
                    width(gridWidth)
                    flexDirectionRow()
                    flexWrapWrap()
                }
                PreflopRangeCatalog.hands.forEach { hand ->
                    ctx.rangeCell(this@grid, hand, cellSize)
                }
            }
            View legend@{
                attr {
                    flexDirectionRow()
                    marginTop(ctx.scaled(12f))
                }
                ctx.legendDot(this@legend, RAISE_COLOR, "加注")
                ctx.legendDot(this@legend, CALL_COLOR, "跟注")
                ctx.legendDot(this@legend, FOLD_COLOR, "弃牌")
            }
            Text {
                attr {
                    text(ctx.inspectedHandDescription())
                    color(SECONDARY_TEXT)
                    fontSize(ctx.scaled(11f))
                    marginTop(ctx.scaled(10f))
                }
            }
        }
    }

    private fun rangeCell(
        parent: com.tencent.kuikly.core.base.ViewContainer<*, *>,
        hand: StartingHand,
        size: Float,
    ) {
        val ctx = this
        parent.View {
            attr {
                val distribution = PreflopRangeCatalog.distributionFor(ctx.currentScenario(), hand)
                val action = distribution.primaryAction
                val cellSize = size - ctx.scaled(1f)
                size(cellSize, cellSize)
                marginRight(ctx.scaled(1f))
                marginBottom(ctx.scaled(1f))
                borderRadius(ctx.scaled(3f))
                allCenter()
                positionRelative()
                overflow(true)
                backgroundColor(
                    if (ctx.isMixed(distribution)) {
                        FOLD_COLOR
                    } else {
                        ctx.colorFor(action)
                    }
                )
                accessibility("${hand.label}，${ctx.distributionDescription(distribution)}")
                accessibilityRole(AccessibilityRole.BUTTON)
            }
            event {
                click {
                    ctx.trainingState = ctx.trainingReducer.inspectHand(
                        ctx.trainingState,
                        hand.row * 13 + hand.column,
                    )
                }
            }
            ctx.actionSegments(this, hand, size - ctx.scaled(1f))
            Text {
                attr {
                    text(hand.label)
                    color(Color.WHITE)
                    fontSize(ctx.scaled(if (size >= ctx.scaled(26f)) 8f else 7f))
                    fontWeightMedium()
                }
            }
        }
    }

    private fun actionSegments(
        parent: com.tencent.kuikly.core.base.ViewContainer<*, *>,
        hand: StartingHand,
        cellSize: Float,
    ) {
        val ctx = this
        DISPLAY_ACTIONS.forEach { action ->
            parent.View {
                attr {
                    val distribution = PreflopRangeCatalog.distributionFor(ctx.currentScenario(), hand)
                    val segmentLeft = DISPLAY_ACTIONS
                        .takeWhile { it != action }
                        .sumOf { distribution.frequencyOf(it) }
                        .toFloat() * cellSize / ActionDistribution.TOTAL_BASIS_POINTS
                    val width = cellSize *
                        distribution.frequencyOf(action) /
                        ActionDistribution.TOTAL_BASIS_POINTS
                    absolutePosition(top = 0f, left = segmentLeft)
                    size(width, cellSize)
                    backgroundColor(ctx.colorFor(action))
                    touchEnable(false)
                }
            }
        }
    }

    private fun legendDot(
        parent: com.tencent.kuikly.core.base.ViewContainer<*, *>,
        color: Color,
        label: String,
    ) {
        val ctx = this
        parent.View {
            attr {
                flexDirectionRow()
                alignItemsCenter()
                marginRight(ctx.scaled(16f))
            }
            View {
                attr {
                    size(ctx.scaled(8f), ctx.scaled(8f))
                    borderRadius(ctx.scaled(4f))
                    backgroundColor(color)
                    marginRight(ctx.scaled(5f))
                }
            }
            Text { attr { text(label); color(SECONDARY_TEXT); fontSize(ctx.scaled(11f)) } }
        }
    }

    private fun quizCard(parent: com.tencent.kuikly.core.base.ViewContainer<*, *>) {
        val ctx = this
        parent.View {
            attr {
                marginTop(ctx.scaled(16f))
                padding(ctx.scaled(16f))
                borderRadius(ctx.scaled(14f))
                backgroundColor(SURFACE)
            }
            View {
                attr {
                    flexDirectionRow()
                    justifyContentSpaceBetween()
                }
                Text {
                    attr {
                        text("快速训练")
                        color(Color.WHITE)
                        fontSize(ctx.scaled(17f))
                        fontWeightBold()
                    }
                }
                Text {
                    attr {
                        text("${ctx.trainingState.score.correct} / ${ctx.trainingState.score.answered}")
                        color(ACCENT)
                        fontSize(ctx.scaled(13f))
                    }
                }
            }
            Text {
                attr {
                    text(PreflopRangeCatalog.hands[ctx.trainingState.quizHandIndex].label)
                    color(Color.WHITE)
                    fontSize(ctx.scaled(36f))
                    fontWeightBold()
                    textAlignCenter()
                    marginTop(ctx.scaled(20f))
                    marginBottom(ctx.scaled(18f))
                }
            }
            View {
                attr { flexDirectionRow() }
                RangeAction.values().forEach { action ->
                    View {
                        attr {
                            flex(1f)
                            height(ctx.scaled(42f))
                            marginRight(ctx.scaled(8f))
                            borderRadius(ctx.scaled(9f))
                            allCenter()
                            backgroundColor(ctx.colorFor(action))
                            accessibility("选择${action.label}")
                            accessibilityRole(AccessibilityRole.BUTTON)
                        }
                        event { click { ctx.submitAnswer(action) } }
                        Text {
                            attr {
                                text(action.label)
                                color(Color.WHITE)
                                fontSize(ctx.scaled(13f))
                                fontWeightMedium()
                            }
                        }
                    }
                }
            }
            Text {
                attr {
                    text(ctx.quizFeedback())
                    color(if (ctx.isQuizAnswerCorrect()) ACCENT else SECONDARY_TEXT)
                    fontSize(ctx.scaled(12f))
                    textAlignCenter()
                    marginTop(ctx.scaled(14f))
                }
            }
            View {
                attr {
                    height(ctx.scaled(36f))
                    marginTop(ctx.scaled(12f))
                    borderRadius(ctx.scaled(9f))
                    allCenter()
                    backgroundColor(DISABLED)
                    accessibility("下一题")
                    accessibilityRole(AccessibilityRole.BUTTON)
                }
                event {
                    click {
                        ctx.trainingState = ctx.trainingReducer.nextQuestion(ctx.trainingState)
                    }
                }
                Text { attr { text("下一题"); color(Color.WHITE); fontSize(ctx.scaled(12f)) } }
            }
        }
    }

    private val contentWidth: Float
        get() = minOf(pageData.pageViewWidth, MAX_CONTENT_WIDTH)

    private fun scaled(value: Float): Float = value * contentWidth / DESIGN_WIDTH

    private fun colorFor(action: RangeAction): Color = when (action) {
        RangeAction.RAISE -> RAISE_COLOR
        RangeAction.CALL -> CALL_COLOR
        RangeAction.FOLD -> FOLD_COLOR
    }

    private fun isMixed(distribution: ActionDistribution): Boolean =
        distribution.frequenciesBasisPoints.size > 1

    private fun baselineDescription(): String {
        val parameters = PreflopRangeCatalog.metadata.parameters
        val ante = if (parameters.anteHundredthsBb == 0) {
            "无 Ante"
        } else {
            "${formatHundredths(parameters.anteHundredthsBb)}BB Ante"
        }
        return "基准：${parameters.stackDepthBb}BB · " +
            "$ante · " +
            "${formatBasisPoints(parameters.rakeBasisPoints)}% 抽水 · " +
            "${formatHundredths(parameters.openSizeHundredthsBb)}BB Open"
    }

    private fun inspectedHandDescription(): String {
        val handIndex = trainingState.inspectedHandIndex ?: return "点击格子查看动作"
        val hand = PreflopRangeCatalog.hands[handIndex]
        val distribution = PreflopRangeCatalog.distributionFor(currentScenario(), hand)
        return "${hand.label}：${distributionDescription(distribution)}"
    }

    private fun distributionDescription(distribution: ActionDistribution): String =
        DISPLAY_ACTIONS
            .mapNotNull { action ->
                distribution.frequencyOf(action)
                    .takeIf { it > 0 }
                    ?.let { "${action.label} ${formatBasisPoints(it)}%" }
            }
            .joinToString(" / ")

    private fun quizFeedback(): String = when (val quizState = trainingState.quizState) {
        QuizState.AwaitingAnswer -> "选择这个场景下的动作"
        is QuizState.Answered -> if (quizState.selected == quizState.expected) {
            "正确"
        } else {
            "正确答案：${quizState.expected.label}"
        }
    }

    private fun isQuizAnswerCorrect(): Boolean =
        (trainingState.quizState as? QuizState.Answered)?.let {
            it.selected == it.expected
        } == true

    private fun formatHundredths(value: Int): String =
        if (value % 100 == 0) {
            (value / 100).toString()
        } else {
            "${value / 100}.${(value % 100).toString().padStart(2, '0').trimEnd('0')}"
        }

    private fun formatBasisPoints(value: Int): String =
        if (value % 100 == 0) {
            (value / 100).toString()
        } else {
            "${value / 100}.${(value % 100).toString().padStart(2, '0').trimEnd('0')}"
        }

    companion object {
        const val PAGE_NAME = "AIPokerHome"

        private const val DESIGN_WIDTH = 375f
        private const val MAX_CONTENT_WIDTH = 600f
        private val BACKGROUND = Color(0xFF0B1118.toInt())
        private val SURFACE = Color(0xFF17212B.toInt())
        private val DISABLED = Color(0xFF263341.toInt())
        private val SECONDARY_TEXT = Color(0xFF91A0AE.toInt())
        private val ACCENT = Color(0xFF55E6A5.toInt())
        private val RAISE_COLOR = Color(0xFFE05A67.toInt())
        private val CALL_COLOR = Color(0xFF3E8DDE.toInt())
        private val FOLD_COLOR = Color(0xFF344250.toInt())
        private val DISPLAY_ACTIONS = listOf(
            RangeAction.RAISE,
            RangeAction.CALL,
            RangeAction.FOLD,
        )
    }
}
