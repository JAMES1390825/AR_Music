package com.musicxml.ar.glasses

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import com.musicxml.ar.glasses.data.ScoreInfo
import com.musicxml.ar.glasses.data.ScoreRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 主界面 - 乐谱列表
 */
class MainActivity : Activity() {
    
    private lateinit var listView: ListView
    private lateinit var repository: ScoreRepository
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    
    companion object {
        private const val TAG = "MainActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化仓库
        repository = ScoreRepository(this)
        
        // 创建简单的列表界面
        listView = ListView(this)
        listView.setBackgroundColor(0xFF000000.toInt())  // 黑色背景（正常界面）
        setContentView(listView)
        
        // 加载曲目列表
        loadScoreList()
    }
    
    private fun loadScoreList() {
        val scores = repository.getScoreList()
        
        val adapter = object : ArrayAdapter<ScoreInfo>(
            this,
            android.R.layout.simple_list_item_2,
            android.R.id.text1,
            scores
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val score = getItem(position)!!
                
                // 设置绿色文字（适配 Rokid 眼镜）
                val text1 = view.findViewById<TextView>(android.R.id.text1)
                val text2 = view.findViewById<TextView>(android.R.id.text2)
                
                text1.text = score.title
                text1.textSize = 24f  // 加大字体
                text1.setTextColor(0xFF00FF00.toInt())  // 亮绿色
                
                text2.text = "${score.composer} - ${score.difficulty}"
                text2.textSize = 16f  // 加大字体
                text2.setTextColor(0xFF00DD00.toInt())  // 稍暗的绿色
                
                view.setBackgroundColor(Color.TRANSPARENT)  // 透明背景
                
                return view
            }
        }
        
        listView.adapter = adapter
        
        // 点击事件
        listView.setOnItemClickListener { _, _, position, _ ->
            val score = scores[position]
            loadAndPlayScore(score)
        }
    }
    
    private fun loadAndPlayScore(scoreInfo: ScoreInfo) {
        Toast.makeText(this, "加载中: ${scoreInfo.title}", Toast.LENGTH_SHORT).show()
        
        scope.launch {
            try {
                // 在后台线程加载 MusicXML 原始内容
                val musicXmlContent = withContext(Dispatchers.IO) {
                    repository.loadScoreXml(scoreInfo.fileName)
                }
                
                // 启动 WebView 播放界面
                val intent = Intent(this@MainActivity, ScoreActivityWebView::class.java)
                intent.putExtra("musicxml_content", musicXmlContent)
                intent.putExtra("score_title", scoreInfo.title)
                startActivity(intent)
                
                // 关闭列表页面，避免叠加
                finish()
                
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load score", e)
                Toast.makeText(
                    this@MainActivity,
                    "加载失败: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // 取消所有协程
        scope.coroutineContext[Job]?.cancel()
    }
}
