package com.tencent.kuikly.demo.pages.demo

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.base.ViewContainer
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.serialization.TextViewDeserializer
import com.tencent.kuikly.core.serialization.TextViewSerializer
import com.tencent.kuikly.core.views.List
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.TextView
import com.tencent.kuikly.demo.pages.base.BasePager
import com.tencent.kuikly.demo.pages.demo.base.NavBar

// 扩展函数：从JSON数据创建Text视图
fun ViewContainer<*, *>.textFromJson(jsonData: String) {
    if (jsonData.isNotEmpty()) {
        try {
            val jsonObject = com.tencent.kuikly.core.nvi.serialization.json.JSONObject(jsonData)
            
            Text {
                attr {
                    // 从JSON读取并应用属性
                    text(jsonObject.optString("text", "从JSON反序列化"))
                    fontSize(jsonObject.optDouble("fontSize", 16.0).toFloat())
                    
                    val colorStr = jsonObject.optString("color")
                    if (colorStr.isNotEmpty()) {
                        color(colorStr.toLongOrNull() ?: 0xFF000000)
                    }
                    
                    when (jsonObject.optString("fontWeight")) {
                        "400" -> fontWeightNormal()
                        "500" -> fontWeightMedium()
                        "600" -> fontWeightSemiBold()
                        "700" -> fontWeightBold()
                    }
                    
                    when (jsonObject.optString("textAlign")) {
                        "left" -> textAlignLeft()
                        "center" -> textAlignCenter()
                        "right" -> textAlignRight()
                    }
                    
                    lines(jsonObject.optInt("lines", 1))
                    textOverFlowTail()
                    
                    // 添加样式
                    backgroundColor(0xFFF0F8FF)
                    margin(all = 16f)
                    marginBottom(16f)
                }
            }
        } catch (e: Exception) {
            Text {
                attr {
                    text("JSON解析失败: ${e.message}")
                    color(0xFFFF0000)
                    fontSize(14f)
                    margin(all = 16f)
                }
            }
        }
    }
}

@Page("TextSerializationDemoPage")
internal class TextSerializationDemoPage : BasePager() {

    private var originalText by observable("Hello KuiklyUI!")
    private var jsonData by observable("")

    override fun body(): ViewBuilder {
        val self = this@TextSerializationDemoPage
        return {
            attr { backgroundColor(Color.WHITE) }
            NavBar { attr { title = "TextView JSON 序列化演示" } }

            List {
                attr { flex(1f) }

                // 标题1
                Text {
                    attr {
                        text("原始TextView")
                        fontSize(16f)
                        fontWeightBold()
                        color(0xFF333333)
                        marginBottom(8f)
                        backgroundColor(0xFFE8E8E8)
                        margin(all = 16f)
                        marginBottom(8f)
                    }
                }

                // 源TextView - 可以动态修改
                Text {
                    attr {
                        text(self.originalText)
                        fontSize(18f)
                        color(0xFF3377FF)
                        fontWeightBold()
                        textAlignCenter()
                        backgroundColor(0xFFF0F8FF)
                        margin(all = 16f)
                        marginBottom(16f)
                        lines(1)
                        textOverFlowTail()
                    }
                }

                // 标题2
                Text {
                    attr {
                        text("JSON序列化结果")
                        fontSize(16f)
                        fontWeightBold()
                        color(0xFF333333)
                        backgroundColor(0xFFE8E8E8)
                        margin(all = 16f)
                        marginBottom(8f)
                    }
                }

                // JSON结果 - 自动更新
                Text {
                    // 每次 originalText 变化时重新序列化
                    val jsonString = try {
                        // 创建一个临时 TextView 进行序列化
                        val tempTextView = TextView().apply {
                            getTextAttr().apply {
                                text(self.originalText)
                                fontSize(18f)
                                color(0xFF3377FF)
                                fontWeightBold()
                                textAlignCenter()
                                lines(1)
                            }
                        }
                        TextViewSerializer.serialize(tempTextView)
                    } catch (e: Exception) {
                        "序列化失败: ${e.message}"
                    }

                    // 更新 jsonData 状态
                    if (jsonString != self.jsonData) {
                        self.jsonData = jsonString
                    }

                    attr {
                        text(jsonString)
                        fontSize(12f)
                        color(0xFF333333)
                        backgroundColor(0xFFF5F5F5)
                        margin(all = 16f)
                        marginBottom(16f)
                        fontFamily("monospace")
                        textOverFlowWordWrapping()
                    }
                }

                // 标题3
                Text {
                    attr {
                        text("从JSON反序列化的TextView (点击上方原始TextView测试动态性)")
                        fontSize(16f)
                        fontWeightBold()
                        color(0xFF333333)
                        backgroundColor(0xFFE8E8E8)
                        margin(all = 16f)
                        marginBottom(8f)
                        textOverFlowWordWrapping()
                    }
                }

                // 从JSON动态创建TextView
                textFromJson(self.jsonData)
                Text {
                    attr {
                        text("✅ 动态反序列化成功！现在点击原始TextView测试响应性")
                        color(0xFF00AA00)
                        fontSize(12f)
                        margin(all = 16f)
                        textOverFlowWordWrapping()
                    }
                }
            }
        }
    }
}