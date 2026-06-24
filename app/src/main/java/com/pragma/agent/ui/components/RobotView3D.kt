package com.pragma.agent.ui.components

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RobotView3D(
    modifier: Modifier = Modifier,
    autoRotate: Boolean = true,
    onLoadError: () -> Unit = {}
) {
    val holder = remember { mutableListOf<WebView>() }

    LaunchedEffect(autoRotate) {
        holder.firstOrNull()?.evaluateJavascript(
            "setAutoRotate($autoRotate)", null
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            holder.firstOrNull()?.let {
                it.stopLoading()
                it.destroy()
            }
            holder.clear()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = false
                settings.allowContentAccess = false
                settings.allowFileAccess = false
                settings.cacheMode = android.webkit.WebSettings.LOAD_CACHE_ELSE_NETWORK
                settings.mediaPlaybackRequiresUserGesture = false
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)

                webViewClient = object : WebViewClient() {
                    override fun onReceivedError(
                        view: WebView?,
                        request: android.webkit.WebResourceRequest?,
                        error: android.webkit.WebResourceError?
                    ) {
                        onLoadError()
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        view?.alpha = 0f
                        view?.animate()?.alpha(1f)?.setDuration(600)?.start()
                        view?.evaluateJavascript("setAutoRotate($autoRotate)", null)
                    }
                }
                webChromeClient = WebChromeClient()

                loadUrl("file:///android_asset/robot_viewer.html")
                holder.add(this)
            }
        }
    )
}
