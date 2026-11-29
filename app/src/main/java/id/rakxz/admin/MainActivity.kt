package id.rakxz.admin

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private val adminUrl = "https://rakxzstore.netlify.app/admin"
    private val allowedHost = "rakxzstore.netlify.app"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(8, 11, 20)
        window.navigationBarColor = Color.rgb(8, 11, 20)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(8, 11, 20)) }
        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(8, 11, 20))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.loadsImagesAutomatically = true
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    // Keep navigation inside the store host; route the root back to the admin panel.
                    if (uri.scheme != "https" || uri.host != allowedHost) return true
                    if (uri.path.isNullOrEmpty() || uri.path == "/") {
                        view.loadUrl(adminUrl)
                        return true
                    }
                    return false
                }

                override fun onPageFinished(view: WebView, url: String) {
                    progress.visibility = View.GONE
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    progress.progress = newProgress
                    progress.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
                }
            }
        }

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            max = 100
            progress = 0
            progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(124, 92, 255))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.TRANSPARENT)
        }
        val retry = TextView(this).apply {
            text = "Memuat RAKXZ ADMIN…"
            setTextColor(Color.WHITE)
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(12, 8, 12, 8)
            visibility = View.GONE
            setOnClickListener { webView.loadUrl(adminUrl); visibility = View.GONE }
        }

        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        root.addView(progress, FrameLayout.LayoutParams(-1, 4, Gravity.TOP))
        root.addView(retry, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
        setContentView(root)

        webView.setDownloadListener { _, _, _, _, _ ->
            Toast.makeText(this, "Unduhan tidak tersedia di aplikasi admin.", Toast.LENGTH_SHORT).show()
        }
        if (savedInstanceState == null) webView.loadUrl(adminUrl)
        else webView.restoreState(savedInstanceState)

        onBackPressedDispatcherCompat()
    }

    private fun onBackPressedDispatcherCompat() {
        // Use the platform back callback for WebView navigation.
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) {
                if (this::webView.isInitialized && webView.canGoBack()) webView.goBack()
                else finish()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (this::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (this::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
