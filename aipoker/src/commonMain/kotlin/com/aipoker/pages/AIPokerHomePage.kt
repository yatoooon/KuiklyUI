package com.aipoker.pages

import com.aipoker.preflop.GameFormat
import com.aipoker.preflop.PreflopRangeCatalog
import com.aipoker.preflop.PreflopScenario
import com.aipoker.preflop.PreflopSpot
import com.aipoker.preflop.RangeAction
import com.aipoker.preflop.StartingHand
import com.aipoker.preflop.TablePosition
import com.aipoker.preflop.TableSize
import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Scroller
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import kotlin.random.Random

@Page(AIPokerHomePage.PAGE_NAME, supportInLocal = true)
internal class AIPokerHomePage : Pager() {

    private var selectedPosition by observable(TablePosition.BTN)
    private var selectedSpot by observable(PreflopSpot.UNOPENED)
    private var selectedTableSize by observable(TableSize.SIX_MAX)
    private var selectedGameFormat by observable(GameFormat.CASH)
    private var selectedStackDepth by observable(100)
    private var selectedAnteBb by observable(0f)
    private var selectedRakePercent by observable(5)
    private var selectedOpenSizeBb by observable(2.5f)
    private var quizHandIndex by observable(Random.nextInt(PreflopRangeCatalog.hands.size))
    private var quizResult by observable("")
    private var answeredQuestions by observable(0)
    private var correctAnswers by observable(0)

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
                                "${ctx.selectedTableSize.label} · ${ctx.selectedGameFormat.label} · " +
                                    "${ctx.selectedStackDepth}BB · 示例范围"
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
                                ctx.selectedPosition = position
                                if (
                                    ctx.selectedSpot !in PreflopRangeCatalog.availableSpots(
                                        position,
                                        ctx.selectedTableSize,
                                    )
                                ) {
                                    ctx.selectedSpot = PreflopSpot.UNOPENED
                                }
                                ctx.resetQuiz()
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
                                }
                                event {
                                    click {
                                        if (
                                            spot in PreflopRangeCatalog.availableSpots(
                                                ctx.selectedPosition,
                                                ctx.selectedTableSize,
                                            )
                                        ) {
                                            ctx.selectedSpot = spot
                                            ctx.resetQuiz()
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

    private fun resetQuiz() {
        quizHandIndex = Random.nextInt(PreflopRangeCatalog.hands.size)
        quizResult = ""
    }

    private fun submitAnswer(answer: RangeAction) {
        if (quizResult.isNotEmpty()) return
        val hand = PreflopRangeCatalog.hands[quizHandIndex]
        val expected = PreflopRangeCatalog.actionFor(currentScenario(), hand)
        answeredQuestions += 1
        if (answer == expected) {
            correctAnswers += 1
            quizResult = "正确"
        } else {
            quizResult = "正确答案：${expected.label}"
        }
    }

    private fun currentScenario() = PreflopScenario(
        heroPosition = selectedPosition,
        spot = selectedSpot,
        tableSize = selectedTableSize,
        gameFormat = selectedGameFormat,
        stackDepthBb = selectedStackDepth,
        anteBb = selectedAnteBb,
        rakePercent = selectedRakePercent,
        openSizeBb = selectedOpenSizeBb,
    )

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
                ctx.selectedTableSize = TableSize.values()[index]
                val positions = PreflopRangeCatalog.availablePositions(ctx.selectedTableSize)
                if (ctx.selectedPosition !in positions) ctx.selectedPosition = positions.first()
                ctx.selectedSpot = PreflopSpot.UNOPENED
                ctx.resetQuiz()
            }
            ctx.parameterRow(
                this,
                "局型",
                GameFormat.values().map { it.label },
                selectedIndex = { ctx.selectedGameFormat.ordinal },
            ) { index ->
                ctx.selectedGameFormat = GameFormat.values()[index]
                if (ctx.selectedGameFormat == GameFormat.TOURNAMENT) {
                    ctx.selectedRakePercent = 0
                    if (ctx.selectedAnteBb == 0f) ctx.selectedAnteBb = 0.1f
                }
                ctx.resetQuiz()
            }
            ctx.parameterRow(
                this,
                "有效筹码",
                STACK_DEPTHS.map { "${it}BB" },
                selectedIndex = { STACK_DEPTHS.indexOf(ctx.selectedStackDepth) },
            ) { index ->
                ctx.selectedStackDepth = STACK_DEPTHS[index]
                ctx.resetQuiz()
            }
            ctx.parameterRow(
                this,
                "Ante",
                ANTE_VALUES.map { if (it == 0f) "无" else "${it}BB" },
                selectedIndex = { ANTE_VALUES.indexOf(ctx.selectedAnteBb) },
            ) { index ->
                ctx.selectedAnteBb = ANTE_VALUES[index]
                ctx.resetQuiz()
            }
            ctx.parameterRow(
                this,
                "抽水",
                RAKE_VALUES.map { if (it == 0) "无" else "$it%" },
                selectedIndex = { RAKE_VALUES.indexOf(ctx.selectedRakePercent) },
            ) { index ->
                ctx.selectedRakePercent = RAKE_VALUES[index]
                ctx.resetQuiz()
            }
            ctx.parameterRow(
                this,
                "Open 尺度",
                OPEN_SIZES.map { "${it}BB" },
                selectedIndex = { OPEN_SIZES.indexOf(ctx.selectedOpenSizeBb) },
            ) { index ->
                ctx.selectedOpenSizeBb = OPEN_SIZES[index]
                ctx.resetQuiz()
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
                val action = PreflopRangeCatalog.actionFor(ctx.currentScenario(), hand)
                size(size - ctx.scaled(1f), size - ctx.scaled(1f))
                marginRight(ctx.scaled(1f))
                marginBottom(ctx.scaled(1f))
                borderRadius(ctx.scaled(3f))
                allCenter()
                backgroundColor(ctx.colorFor(action))
            }
            event {
                click {
                    ctx.quizHandIndex = hand.row * 13 + hand.column
                    ctx.quizResult = PreflopRangeCatalog.actionFor(ctx.currentScenario(), hand).label
                }
            }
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
                        text("${ctx.correctAnswers} / ${ctx.answeredQuestions}")
                        color(ACCENT)
                        fontSize(ctx.scaled(13f))
                    }
                }
            }
            Text {
                attr {
                    text(PreflopRangeCatalog.hands[ctx.quizHandIndex].label)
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
                    text(ctx.quizResult.ifEmpty { "选择这个场景下的动作" })
                    color(if (ctx.quizResult == "正确") ACCENT else SECONDARY_TEXT)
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
                }
                event {
                    click {
                        ctx.quizHandIndex = Random.nextInt(PreflopRangeCatalog.hands.size)
                        ctx.quizResult = ""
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
        private val STACK_DEPTHS = listOf(20, 40, 60, 100, 150)
        private val ANTE_VALUES = listOf(0f, 0.1f, 0.125f)
        private val RAKE_VALUES = listOf(0, 3, 5)
        private val OPEN_SIZES = listOf(2f, 2.2f, 2.5f, 3f)
    }
}
