package com.bigcat.mathmasterkids

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var adView: AdView

    companion object {
        private const val APP_DOMAIN = "https://remix-mathmaster-kids-404769993010.asia-southeast1.run.app"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_main)

        // Initialize AdMob with standard configuration
        val requestConfiguration = MobileAds.getRequestConfiguration()
            .toBuilder()
            .build()
        MobileAds.setRequestConfiguration(requestConfiguration)

        MobileAds.initialize(this) {}
        
        // Spontaneous loading of AdView at the footer
        adView = findViewById(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        // Initialize WebView
        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)

        setupWebView()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                webView.evaluateJavascript("(function() { return typeof handleAndroidBack === 'function' ? handleAndroidBack() : false; })();") { result ->
                    if (result != "true") {
                        if (webView.canGoBack()) {
                            webView.goBack()
                        } else {
                            AlertDialog.Builder(this@MainActivity)
                                .setTitle("Exit Math Master Kids")
                                .setMessage("Are you sure you want to exit?")
                                .setPositiveButton("Yes") { _, _ -> finish() }
                                .setNegativeButton("No", null)
                                .show()
                        }
                    }
                }
            }
        })

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<TextView>(R.id.featuresLink).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.features))
                .setMessage("• Basic Addition\n• Subtraction practice\n• Multiplication tables\n• Division for kids\n• Fun educational games\n• AI Math Tutor\n• Adventure Learning Path")
                .setPositiveButton("OK", null)
                .show()
        }

        findViewById<TextView>(R.id.privacyPolicyLink).setOnClickListener {
            showPrivacyPolicy()
        }

        findViewById<TextView>(R.id.aboutUsLink).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.about_us))
                .setMessage("Math Master Kids\n\n${getString(R.string.contact_email)}\n${getString(R.string.contact_address)}\n\nOfficial Website & Privacy Policy:\nhttps://ais-dev-qyddadtjitxlb75a2oekuj-328951495255.asia-east1.run.app")
                .setPositiveButton("OK", null)
                .setNeutralButton("Privacy Policy") { _, _ -> showPrivacyPolicy() }
                .show()
        }
    }

    override fun onPause() {
        adView.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        adView.resume()
    }

    override fun onDestroy() {
        adView.destroy()
        super.onDestroy()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val webSettings = webView.settings
        webSettings.javaScriptEnabled = true
        webSettings.domStorageEnabled = true
        webSettings.setSupportZoom(false)
        webSettings.builtInZoomControls = false
        webSettings.displayZoomControls = false
        webView.isFocusable = true
        webView.isFocusableInTouchMode = true
        webSettings.allowFileAccess = true
        webSettings.allowContentAccess = false
        webSettings.javaScriptCanOpenWindowsAutomatically = false
        webSettings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progressBar.visibility = View.GONE
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: ""
                return !(url.startsWith(APP_DOMAIN) || url.startsWith("file:///android_asset/"))
            }
        }
        webView.loadUrl(APP_DOMAIN)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun showPrivacyPolicy() {
        val dialogView = View.inflate(this, R.layout.dialog_webview, null)
        val dialogWebView = dialogView.findViewById<WebView>(R.id.dialogWebView)
        val dialogProgressBar = dialogView.findViewById<ProgressBar>(R.id.dialogProgressBar)

        dialogWebView.settings.javaScriptEnabled = true
        dialogWebView.settings.allowFileAccess = true
        dialogWebView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                dialogProgressBar.visibility = View.VISIBLE
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                dialogProgressBar.visibility = View.GONE
            }
        }

        // Load LOCAL file to ensure it's ALWAYS accessible even without internet
        dialogWebView.loadUrl("file:///android_asset/privacy.html")

        AlertDialog.Builder(this)
            .setTitle("Privacy Policy")
            .setView(dialogView)
            .setPositiveButton("Close", null)
            .setNeutralButton("View Online") { _, _ ->
                val intent = Intent(Intent.ACTION_VIEW, "https://ais-dev-qyddadtjitxlb75a2oekuj-328951495255.asia-east1.run.app/privacy.html".toUri())
                startActivity(intent)
            }
            .show()
    }
}
