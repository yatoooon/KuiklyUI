package com.aipoker.pages

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.views.Text

@Page(AIPokerHomePage.PAGE_NAME, supportInLocal = true)
internal class AIPokerHomePage : Pager() {

    override fun body(): ViewBuilder {
        return {
            attr {
                allCenter()
                backgroundColor(Color(0xFF101820.toInt()))
            }

            Text {
                attr {
                    text("AIPoker")
                    color(Color.WHITE)
                    fontSize(32f)
                    fontWeightBold()
                }
            }
        }
    }

    companion object {
        const val PAGE_NAME = "AIPokerHome"
    }
}
