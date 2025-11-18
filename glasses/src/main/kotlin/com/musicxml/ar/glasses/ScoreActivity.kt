package com.musicxml.ar.glasses

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import com.musicxml.ar.shared.ScoreModel

/**
 * 乐谱播放界面 - 纯眼镜端版本
 * 自动播放，支持触摸板控制（点击暂停/继续）
 */
class ScoreActivity : Activity() {
    
    private lateinit var scoreView: ScoreView
    
    companion object {
        private const val TAG = "ScoreActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 保持屏幕常亮
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        // 解析乐谱数据
        val scoreJson = intent.getStringExtra("score_json")
        val scoreTitle = intent.getStringExtra("score_title") ?: "未命名"
        
        if (scoreJson == null) {
            Log.e(TAG, "No score data provided")
            Toast.makeText(this, "乐谱数据错误", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        val score = try {
            ScoreModel.fromJson(scoreJson)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse score", e)
            Toast.makeText(this, "解析乐谱失败", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        Log.d(TAG, "Loading score: $scoreTitle (${score.notes.size} notes)")
        
        // 创建乐谱视图
        scoreView = ScoreView(this, score)
        
        val layout = FrameLayout(this)
        // 黑色背景（不透明，正常跳转）
        layout.setBackgroundColor(0xFF000000.toInt())
        layout.addView(scoreView)
        setContentView(layout)
        
        // 点击屏幕暂停/继续
        layout.setOnClickListener {
            if (scoreView.isPlaying()) {
                scoreView.pause()
                Toast.makeText(this, "暂停", Toast.LENGTH_SHORT).show()
            } else {
                scoreView.play()
                Toast.makeText(this, "继续", Toast.LENGTH_SHORT).show()
            }
        }
        
        // 自动开始播放
        scoreView.postDelayed({
            scoreView.play()
            Toast.makeText(this, "开始播放: $scoreTitle", Toast.LENGTH_SHORT).show()
        }, 500)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        scoreView.stop()
    }
    
    override fun onBackPressed() {
        // 返回时重新打开列表页面
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
