package com.musicxml.ar.glasses

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

/**
 * 乐谱播放界面 - 使用 WebView + VexFlow 专业渲染
 */
class ScoreActivityWebView : Activity() {
    
    private lateinit var webView: WebView
    private var musicXmlContent: String = ""
    private var scoreTitle: String = ""
    private var isPlaying = false
    
    companion object {
        private const val TAG = "ScoreActivityWebView"
    }
    
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 从 Intent 获取数据
        musicXmlContent = intent.getStringExtra("musicxml_content") ?: ""
        scoreTitle = intent.getStringExtra("score_title") ?: "未命名"
        
        if (musicXmlContent.isEmpty()) {
            Toast.makeText(this, "乐谱数据错误", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // 设置 WebView
        webView = WebView(this)
        webView.setBackgroundColor(0xFF000000.toInt())
        
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            loadWithOverviewMode = true
            useWideViewPort = true
        }
        
        // 添加 JavaScript 接口
        webView.addJavascriptInterface(WebAppInterface(), "Android")
        
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                // 页面加载完成后，传入 MusicXML 数据
                loadMusicXML()
            }
        }
        
        setContentView(webView)
        
        // 加载 HTML
        webView.loadUrl("file:///android_asset/score_viewer.html")
        
        Log.d(TAG, "Loading score: $scoreTitle")
    }
    
    private fun loadMusicXML() {
        // 转义 XML 中的特殊字符
        val escapedXml = musicXmlContent
            .replace("\\", "\\\\")
            .replace("'", "\\'")
            .replace("\n", "\\n")
            .replace("\r", "")
            .replace("\"", "\\\"")
        
        webView.evaluateJavascript("window.loadMusicXML('$escapedXml');") { result ->
            Log.d(TAG, "MusicXML loaded, result: $result")
            // 自动开始播放
            webView.postDelayed({
                startPlayback()
            }, 500)
        }
    }
    
    private fun startPlayback() {
        isPlaying = true
        webView.evaluateJavascript("window.startPlayback();", null)
        Toast.makeText(this, "播放: $scoreTitle", Toast.LENGTH_SHORT).show()
    }
    
    private fun pausePlayback() {
        isPlaying = false
        webView.evaluateJavascript("window.pausePlayback();", null)
        Toast.makeText(this, "暂停", Toast.LENGTH_SHORT).show()
    }
    
    private fun stopPlayback() {
        isPlaying = false
        webView.evaluateJavascript("window.stopPlayback();", null)
    }
    
    override fun onBackPressed() {
        stopPlayback()
        // 返回列表页面
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopPlayback()
        webView.destroy()
    }
    
    /**
     * JavaScript 接口
     */
    inner class WebAppInterface {
        @JavascriptInterface
        fun log(message: String) {
            Log.d(TAG, "JS: $message")
        }
        
        @JavascriptInterface
        fun onPlaybackComplete() {
            runOnUiThread {
                Toast.makeText(this@ScoreActivityWebView, "播放完成", Toast.LENGTH_SHORT).show()
            }
        }
        
        @JavascriptInterface
        fun togglePlayback() {
            runOnUiThread {
                if (isPlaying) {
                    pausePlayback()
                } else {
                    startPlayback()
                }
            }
        }
    }
}
