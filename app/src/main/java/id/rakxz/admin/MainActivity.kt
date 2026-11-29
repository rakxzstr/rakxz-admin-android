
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
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar

    private val adminUrl = "https://rakxzstore.netlify.app/admin"
    private val allowedHost = "rakxzstore.netlify.app"

    private fun updateProgress(value: Int) {
        progressBar.setProgress(value)
        progressBar.visibility =
            if (value >= 100) View.GONE else View.VISIBLE
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(8, 11, 20)
        window.navigationBarColor = Color.rgb(8, 11, 20)

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.rgb(8, 11, 20))

        progressBar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        )

        progressBar.max = 100
        progressBar.setProgress(0)
        progressBar.progressTintList =
            android.content.res.ColorStateList.valueOf(
                Color.rgb(124, 92, 255)
            )

        webView = WebView(this)

        webView.setBackgroundColor(Color.rgb(8, 11, 20))

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.databaseEnabled = true
        webView.settings.allowFileAccess = false
        webView.settings.allowContentAccess = false
        webView.settings.javaScriptCanOpenWindowsAutomatically = false
        webView.settings.setSupportMultipleWindows(false)
        webView.settings.loadsImagesAutomatically = true

        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {

                val uri = request.url

                if (uri.scheme != "https" || uri.host != allowedHost) {
                    return true
                }

                if (uri.path.isNullOrEmpty() || uri.path == "/") {
                    view.loadUrl(adminUrl)
                    return true
                }

                return false
            }

            override fun onPageFinished(view: WebView, url: String) {
                updateProgress(100)
            }
        }

        webView.webChromeClient = object : WebChromeClient() {

            override fun onProgressChanged(
                view: WebView,
                newProgress: Int
            ) {
                updateProgress(newProgress)
            }
        }

        root.addView(
            webView,
            FrameLayout.LayoutParams(-1, -1)
        )

        root.addView(
            progressBar,
            FrameLayout.LayoutParams(-1, 4, Gravity.TOP)
        )

        setContentView(root)

        webView.setDownloadListener { _, _, _, _, _ ->
            Toast.makeText(
                this,
                "Unduhan tidak tersedia di aplikasi admin.",
                Toast.LENGTH_SHORT
            ).show()
        }

        if (savedInstanceState == null) {
            webView.loadUrl(adminUrl)
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) {
            webView.saveState(outState)
        }
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
