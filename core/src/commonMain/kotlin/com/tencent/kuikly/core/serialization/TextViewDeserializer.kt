/*
 * Tencent is pleased to support the open source community by making KuiklyUI
 * available.
 * Copyright (C) 2025 Tencent. All rights reserved.
 * Licensed under the License of KuiklyUI;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * https://github.com/Tencent-TDS/KuiklyUI/blob/main/LICENSE
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.tencent.kuikly.core.serialization

import com.tencent.kuikly.core.views.TextView
import com.tencent.kuikly.core.views.TextAlign
import com.tencent.kuikly.core.views.FontWeight
import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject

object TextViewDeserializer {
    
    fun deserialize(jsonString: String,pagerId: String): TextView {
        println("1111111111111")
        val jsonObject = JSONObject(jsonString)
        val textView = TextView()
        textView.pagerId = pagerId

        // 确保TextView有基本的生命周期设置
        // 注意：pagerId 和 nativeRef 需要由 addChild 时设置
        
        // 基本文本属性
        val text = jsonObject.optString("text")
        if (text.isNotEmpty()) {
            textView.getTextAttr().text(text)
        } else {
            // 确保有默认文本
            textView.getTextAttr().text("反序列化的TextView")
        }
        
        val fontSize = jsonObject.optDouble("fontSize")
        if (fontSize > 0) {
            textView.getTextAttr().fontSize(fontSize.toFloat())
        } else {
            // 设置默认字体大小
            textView.getTextAttr().fontSize(16f)
        }
        
        val color = jsonObject.optString("color")
        if (color.isNotEmpty()) {
            try {
                // 处理数字形式的颜色值
                val colorValue = color.toLong()
                textView.getTextAttr().color(colorValue)
            } catch (e: Exception) {
                // 如果不是数字，尝试作为Color对象处理
                try {
                    textView.getTextAttr().color(Color(color))
                } catch (e2: Exception) {
                    // 设置默认颜色
                    textView.getTextAttr().color(0xFF000000)
                }
            }
        } else {
            // 设置默认颜色
            textView.getTextAttr().color(0xFF000000)
        }
        
        val fontWeight = jsonObject.optString("fontWeight")
        if (fontWeight.isNotEmpty()) {
            when (fontWeight) {
                "400", FontWeight.NORMAL.value -> textView.getTextAttr().fontWeightNormal()
                "500", FontWeight.MEDIUM.value -> textView.getTextAttr().fontWeightMedium()
                "600", FontWeight.SEMISOLID.value -> textView.getTextAttr().fontWeightSemiBold()
                "700", FontWeight.BOLD.value -> textView.getTextAttr().fontWeightBold()
            }
        }
        
        val textAlign = jsonObject.optString("textAlign")
        if (textAlign.isNotEmpty()) {
            when (textAlign) {
                TextAlign.LEFT.value -> textView.getTextAttr().textAlignLeft()
                TextAlign.CENTER.value -> textView.getTextAttr().textAlignCenter()
                TextAlign.RIGHT.value -> textView.getTextAttr().textAlignRight()
            }
        }
        
        val lines = jsonObject.optInt("lines")
        if (lines > 0) {
            textView.getTextAttr().lines(lines)
        }
        println("222222222222")
        return textView
    }
}