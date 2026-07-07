package com.aipoker.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import com.tencent.kuikly.core.render.android.adapter.HRImageLoadOption
import com.tencent.kuikly.core.render.android.adapter.IKRImageAdapter
import com.tencent.kuikly.core.render.android.adapter.IKRLogAdapter
import com.tencent.kuikly.core.render.android.adapter.IKRRouterAdapter
import com.tencent.kuikly.core.render.android.adapter.IKRThreadAdapter
import com.tencent.kuikly.core.render.android.adapter.KuiklyRenderAdapterManager
import com.tencent.kuikly.core.render.android.css.ktx.toMap
import com.tencent.kuikly.core.render.android.expand.KuiklyBaseView
import org.json.JSONObject
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var kuiklyView: KuiklyBaseView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installAdapters()

        kuiklyView = KuiklyBaseView(this)
        kuiklyView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
        setContentView(kuiklyView)
        kuiklyView.onAttach(
            "",
            intent.getStringExtra(PAGE_NAME) ?: HOME_PAGE,
            pageDataFromIntent(),
        )
    }

    override fun onResume() {
        super.onResume()
        kuiklyView.onResume()
    }

    override fun onPause() {
        kuiklyView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        kuiklyView.onDetach()
        super.onDestroy()
    }

    private fun pageDataFromIntent(): Map<String, Any> {
        val pageData = intent.getStringExtra(PAGE_DATA) ?: return emptyMap()
        return runCatching { JSONObject(pageData).toMap() }
            .onFailure { Log.e("AIPoker", "Invalid page data", it) }
            .getOrDefault(emptyMap())
    }

    private fun installAdapters() {
        KuiklyRenderAdapterManager.krLogAdapter = AppLogAdapter
        KuiklyRenderAdapterManager.krThreadAdapter = AppThreadAdapter
        KuiklyRenderAdapterManager.krRouterAdapter = AppRouterAdapter
        KuiklyRenderAdapterManager.krImageAdapter = EmptyImageAdapter
    }
}

private object AppLogAdapter : IKRLogAdapter {
    override val asyncLogEnable: Boolean = true
    override fun i(tag: String, msg: String) = Log.i(tag, msg).let {}
    override fun d(tag: String, msg: String) = Log.d(tag, msg).let {}
    override fun e(tag: String, msg: String) = Log.e(tag, msg).let {}
}

private object AppThreadAdapter : IKRThreadAdapter {
    private val executor = Executors.newFixedThreadPool(2)
    override fun executeOnSubThread(task: () -> Unit) = executor.execute(task)
}

private object AppRouterAdapter : IKRRouterAdapter {
    override fun openPage(context: Context, pageName: String, pageData: JSONObject) {
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .putExtra(PAGE_NAME, pageName)
                .putExtra(PAGE_DATA, pageData.toString())
                .apply {
                    if (context !is Activity) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                },
        )
    }

    override fun closePage(context: Context) {
        (context as? Activity)?.finish()
    }
}

private object EmptyImageAdapter : IKRImageAdapter {
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun fetchDrawable(
        imageLoadOption: HRImageLoadOption,
        callback: (Drawable?) -> Unit,
    ) {
        callback(null)
    }
}

private const val PAGE_NAME = "pageName"
private const val PAGE_DATA = "pageData"
private const val HOME_PAGE = "AIPokerHome"
