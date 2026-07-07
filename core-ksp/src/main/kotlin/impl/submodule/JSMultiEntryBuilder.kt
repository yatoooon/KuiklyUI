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

package impl.submodule

import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import impl.JSTargetEntryBuilder
import impl.PageInfo
import impl.createJsExportAnnotations

class JSMultiEntryBuilder(
    catchException: Boolean,
    private val isMainModule: Boolean,
    private val subModules: String,
    private val moduleId: String,
) : JSTargetEntryBuilder(catchException) {

    override fun build(
        builder: FileSpec.Builder,
        pagesAnnotations: List<PageInfo>,
    ) {
        if (isMainModule) {
            builder.addFunction(
                createCallKotlinMethod(pagesAnnotations) {
                    addSubModuleRegistrationStatements()
                }
            )
        } else {
            builder.addFunction(createSubModuleRegistrationFunction(pagesAnnotations))
        }
    }

    private fun createSubModuleRegistrationFunction(
        pagesAnnotations: List<PageInfo>,
    ): FunSpec {
        val functionName = "$SUB_MODULE_FUNCTION_PREFIX$moduleId"
        return FunSpec.builder(functionName)
            .addAnnotations(createJsExportAnnotations(functionName))
            .addRegisterPageRouteStatement(pagesAnnotations)
            .addSubModuleRegistrationStatements()
            .build()
    }

    private fun FunSpec.Builder.addSubModuleRegistrationStatements(): FunSpec.Builder {
        subModules.split("&").forEach { moduleName ->
            val name = moduleName.trim()
            if (name.isNotEmpty()) {
                addStatement("$SUB_MODULE_FUNCTION_PREFIX$name()")
            }
        }
        return this
    }

    companion object {
        private const val SUB_MODULE_FUNCTION_PREFIX = "callKotlinMethod_"
    }
}
