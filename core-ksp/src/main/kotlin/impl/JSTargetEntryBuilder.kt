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

package impl

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec

open class JSTargetEntryBuilder(
    private val catchException: Boolean,
) : KuiklyCoreAbsEntryBuilder() {

    override fun build(
        builder: FileSpec.Builder,
        pagesAnnotations: List<PageInfo>,
    ) {
        builder.addFunction(createCallKotlinMethod(pagesAnnotations))
    }

    protected fun createCallKotlinMethod(
        pagesAnnotations: List<PageInfo>,
        registerSubModules: FunSpec.Builder.() -> Unit = {},
    ): FunSpec = FunSpec.builder(FUNC_NAME_CALL_KT_METHOD)
        .addAnnotations(createJsExportAnnotations(FUNC_NAME_CALL_KT_METHOD))
        .addParameters(createKtMethodParameters())
        .addStatement(
            "if (!BridgeManager.isDidInit()) {\n" +
                "BridgeManager.init($catchException)\n" +
                "BridgeManager.registerNativeBridge(arg0 as String, NativeBridge())\n"
        )
        .addRegisterPageRouteStatement(pagesAnnotations)
        .apply(registerSubModules)
        .addStatement("}\n")
        .addStatement(
            "BridgeManager.callKotlinMethod(methodId, arg0, arg1, arg2, arg3, arg4, arg5)"
        )
        .build()

    override fun entryFileName(): String = ""

    override fun packageName(): String = ""
}

internal fun createJsExportAnnotations(name: String): List<AnnotationSpec> = listOf(
    AnnotationSpec.builder(ClassName("kotlin.js", "JsName"))
        .addMember("name = %S", name)
        .build(),
    AnnotationSpec.builder(ClassName("kotlin.js", "JsExport")).build(),
    AnnotationSpec.builder(ClassName("kotlin.js", "ExperimentalJsExport")).build(),
)
