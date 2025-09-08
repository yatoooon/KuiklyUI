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
import com.tencent.kuikly.core.views.TextConst
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject

object TextViewSerializer {
    
    fun serialize(textView: TextView): String {
        val jsonObject = JSONObject()
        
        jsonObject.put("type", "TextView")
        
        val attr = textView.getTextAttr()
        
        // 基本文本属性
        attr.getProp(TextConst.VALUE)?.let {
            jsonObject.put("text", it)
        }
        
        attr.getProp(TextConst.FONT_SIZE)?.let {
            jsonObject.put("fontSize", it)
        }
        
        attr.getProp(TextConst.TEXT_COLOR)?.let {
            jsonObject.put("color", it)
        }
        
        attr.getProp(TextConst.FONT_WEIGHT)?.let {
            jsonObject.put("fontWeight", it)
        }
        
        attr.getProp(TextConst.TEXT_ALIGN)?.let {
            jsonObject.put("textAlign", it)
        }
        
        attr.getProp(TextConst.LINES)?.let {
            jsonObject.put("lines", it)
        }
        
        return jsonObject.toString()
    }
}