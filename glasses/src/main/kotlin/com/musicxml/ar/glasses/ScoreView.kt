package com.musicxml.ar.glasses

import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.util.Log
import android.view.View
import com.musicxml.ar.shared.NoteModel
import com.musicxml.ar.shared.ScoreModel
import kotlin.math.max

/**
 * 五线谱渲染视图
 * 支持自动滚动播放和实时高亮
 */
class ScoreView(context: Context, private val score: ScoreModel) : View(context) {
    
    // 播放状态
    private var isPlaying = false
    private var isPaused = false
    private var startTimeMillis = 0L
    private var pausedTimeMillis = 0L
    private var accumulatedPauseTime = 0L
    
    // 渲染参数 - 参考专业乐谱比例
    private val staffLineSpacing = 18f  // 五线谱线间距
    private val noteHeadWidth = 10f  // 符头宽度
    private val noteHeadHeight = 7f  // 符头高度（椭圆）
    private val stemWidth = 1.5f  // 符干宽度
    private val stemHeight = staffLineSpacing * 3.5f  // 符干高度
    private val scrollSpeed = 120f  // 像素/秒
    
    // 画笔 - 全部使用绿色，适配 Rokid 眼镜
    private val staffPaint = Paint().apply {
        color = 0xFF00FF00.toInt()  // 亮绿色 - 五线谱线条
        strokeWidth = 1.5f  // 标准线宽
        isAntiAlias = true
    }
    
    private val stemPaint = Paint().apply {
        color = 0xFF00FF00.toInt()
        strokeWidth = 1.5f  // 符干线宽
        isAntiAlias = true
    }
    
    private val barLinePaint = Paint().apply {
        color = 0xFF00FF00.toInt()  // 亮绿色 - 小节线
        strokeWidth = 2f
        isAntiAlias = true
    }
    
    private val notePaint = Paint().apply {
        color = 0xFF00FF00.toInt()  // 亮绿色 - 普通音符
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    
    private val highlightPaint = Paint().apply {
        color = 0xFF00FFFF.toInt()  // 青色 - 高亮当前音符（更醒目）
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    
    private val textPaint = Paint().apply {
        color = 0xFF00FF00.toInt()  // 亮绿色 - 文字
        textSize = 18f  // 进一步缩小文字
        isAntiAlias = true
    }
    
    // 当前播放位置
    private var currentNoteIndex = 0
    
    companion object {
        private const val TAG = "ScoreView"
        private const val STAFF_TOP_MARGIN = 200f  // 大幅增加上边距
        private const val LEFT_MARGIN = 50f
    }
    
    init {
        // 黑色背景，绿色五线谱在黑色背景上更清晰
        setBackgroundColor(0xFF000000.toInt())
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (score.notes.isEmpty()) {
            canvas.drawText("无乐谱数据", width / 2f, height / 2f, textPaint)
            return
        }
        
        // 绘制标题
        canvas.drawText(score.title, LEFT_MARGIN, 50f, textPaint)
        
        // 计算当前播放时间
        val currentTimeSec = if (isPlaying && !isPaused) {
            (SystemClock.elapsedRealtime() - startTimeMillis - accumulatedPauseTime) / 1000.0
        } else if (isPaused) {
            (pausedTimeMillis - startTimeMillis - accumulatedPauseTime) / 1000.0
        } else {
            0.0
        }
        
        // 更新当前音符索引
        updateCurrentNoteIndex(currentTimeSec)
        
        // 计算滚动偏移
        val scrollOffset = (currentTimeSec * scrollSpeed).toFloat()
        
        // 绘制五线谱
        drawStaff(canvas)
        
        // 绘制小节线
        drawBarLines(canvas, scrollOffset)
        
        // 绘制音符
        drawNotes(canvas, scrollOffset, currentTimeSec)
        
        // 继续刷新
        if (isPlaying && !isPaused) {
            postInvalidateDelayed(16)  // ~60 FPS
        }
    }
    
    private fun drawStaff(canvas: Canvas) {
        val staffTop = STAFF_TOP_MARGIN
        
        // 绘制五条线
        for (i in 0..4) {
            val y = staffTop + i * staffLineSpacing
            canvas.drawLine(0f, y, width.toFloat(), y, staffPaint)
        }
    }
    
    private fun drawBarLines(canvas: Canvas, scrollOffset: Float) {
        if (score.notes.isEmpty()) return
        
        val staffTop = STAFF_TOP_MARGIN
        val staffBottom = staffTop + 4 * staffLineSpacing
        
        // 计算每小节的时长（秒）
        val beatsPerMeasure = score.timeSignature.beats.toDouble()
        val secondsPerBeat = 60.0 / score.tempo
        val secondsPerMeasure = beatsPerMeasure * secondsPerBeat
        
        // 绘制起始小节线
        val startX = LEFT_MARGIN - scrollOffset
        if (startX > -50 && startX < width + 50) {
            canvas.drawLine(startX, staffTop, startX, staffBottom, barLinePaint)
        }
        
        // 绘制后续小节线
        var measureTime = secondsPerMeasure
        val totalDuration = score.notes.lastOrNull()?.let { it.startSec + it.durationSec } ?: 0.0
        
        while (measureTime <= totalDuration + secondsPerMeasure) {
            val x = LEFT_MARGIN + (measureTime * scrollSpeed).toFloat() - scrollOffset
            
            // 只绘制可见范围内的小节线
            if (x > -50 && x < width + 50) {
                canvas.drawLine(x, staffTop, x, staffBottom, barLinePaint)
            }
            
            measureTime += secondsPerMeasure
        }
    }
    
    private fun drawNotes(canvas: Canvas, scrollOffset: Float, currentTimeSec: Double) {
        val staffTop = STAFF_TOP_MARGIN
        val staffCenter = staffTop + 2 * staffLineSpacing  // 中央线（B4）
        
        for ((index, note) in score.notes.withIndex()) {
            // 计算音符的 X 位置（基于时间）
            val noteX = LEFT_MARGIN + (note.startSec * scrollSpeed).toFloat() - scrollOffset
            
            // 只绘制可见范围内的音符
            if (noteX < -100 || noteX > width + 100) continue
            
            // 计算音符的 Y 位置（基于音高）
            val noteY = calculateNoteY(note, staffCenter)
            
            // 选择画笔（高亮当前音符）
            val paint = if (index == currentNoteIndex && isPlaying) {
                highlightPaint
            } else {
                notePaint
            }
            
            if (note.isRest) {
                // 绘制休止符
                drawRest(canvas, noteX, staffCenter, paint)
            } else {
                // 绘制音符
                drawNote(canvas, noteX, noteY, note, paint)
            }
        }
    }
    
    private fun calculateNoteY(note: NoteModel, staffCenter: Float): Float {
        // 以 B4 为中心线（staffCenter）
        // 每个半音对应 staffLineSpacing / 2
        
        val pitchValue = getPitchValue(note.step, note.octave)
        val centerPitch = getPitchValue("B", 4)
        
        val halfSteps = centerPitch - pitchValue
        return staffCenter + halfSteps * (staffLineSpacing / 2f)
    }
    
    private fun getPitchValue(step: String, octave: Int): Int {
        val stepValue = when (step) {
            "C" -> 0
            "D" -> 2
            "E" -> 4
            "F" -> 5
            "G" -> 7
            "A" -> 9
            "B" -> 11
            else -> 0
        }
        return octave * 12 + stepValue
    }
    
    private fun drawNote(canvas: Canvas, x: Float, y: Float, note: NoteModel, paint: Paint) {
        // 先绘制加线（在音符下方）
        drawLedgerLines(canvas, x, y, paint)
        
        // 绘制符头（椭圆形，倾斜）
        canvas.save()
        canvas.rotate(-20f, x, y)  // 倾斜 20 度
        canvas.drawOval(
            x - noteHeadWidth / 2,
            y - noteHeadHeight / 2,
            x + noteHeadWidth / 2,
            y + noteHeadHeight / 2,
            paint
        )
        canvas.restore()
        
        // 绘制符干
        val staffMiddle = STAFF_TOP_MARGIN + 2 * staffLineSpacing
        if (y <= staffMiddle) {
            // 音符在上方，符干向下（在左侧）
            canvas.drawLine(
                x - noteHeadWidth / 2 + 1,
                y,
                x - noteHeadWidth / 2 + 1,
                y + stemHeight,
                stemPaint
            )
        } else {
            // 音符在下方，符干向上（在右侧）
            canvas.drawLine(
                x + noteHeadWidth / 2 - 1,
                y,
                x + noteHeadWidth / 2 - 1,
                y - stemHeight,
                stemPaint
            )
        }
        
        // 绘制升降号
        if (note.alter != 0) {
            val alterText = if (note.alter > 0) "♯" else "♭"
            val alterPaint = Paint(textPaint).apply { textSize = 16f }
            canvas.drawText(alterText, x - 18f, y + 5f, alterPaint)
        }
    }
    
    private fun drawLedgerLines(canvas: Canvas, x: Float, y: Float, paint: Paint) {
        val staffTop = STAFF_TOP_MARGIN
        val staffBottom = staffTop + 4 * staffLineSpacing
        val lineLength = noteHeadWidth * 1.3f  // 加线长度略大于符头
        
        val ledgerPaint = Paint(paint).apply {
            strokeWidth = 1.5f
        }
        
        // 上加线
        if (y < staffTop - staffLineSpacing / 2) {
            var lineY = staffTop - staffLineSpacing
            while (lineY >= y - staffLineSpacing / 2) {
                canvas.drawLine(x - lineLength, lineY, x + lineLength, lineY, ledgerPaint)
                lineY -= staffLineSpacing
            }
        }
        
        // 下加线
        if (y > staffBottom + staffLineSpacing / 2) {
            var lineY = staffBottom + staffLineSpacing
            while (lineY <= y + staffLineSpacing / 2) {
                canvas.drawLine(x - lineLength, lineY, x + lineLength, lineY, ledgerPaint)
                lineY += staffLineSpacing
            }
        }
    }
    
    private fun drawRest(canvas: Canvas, x: Float, y: Float, paint: Paint) {
        // 简化的四分休止符
        val restPaint = Paint(paint).apply {
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }
        val path = Path().apply {
            moveTo(x - 4f, y - 8f)
            lineTo(x + 4f, y - 4f)
            lineTo(x - 4f, y)
            lineTo(x + 4f, y + 4f)
        }
        canvas.drawPath(path, restPaint)
    }
    
    private fun updateCurrentNoteIndex(currentTimeSec: Double) {
        for (i in score.notes.indices) {
            val note = score.notes[i]
            if (currentTimeSec >= note.startSec && currentTimeSec < note.startSec + note.durationSec) {
                currentNoteIndex = i
                return
            }
        }
        
        // 播放结束
        if (currentTimeSec >= score.notes.lastOrNull()?.let { it.startSec + it.durationSec } ?: 0.0) {
            stop()
        }
    }
    
    fun play() {
        if (!isPlaying) {
            isPlaying = true
            isPaused = false
            startTimeMillis = SystemClock.elapsedRealtime()
            accumulatedPauseTime = 0L
            currentNoteIndex = 0
            Log.d(TAG, "Started playing")
        } else if (isPaused) {
            isPaused = false
            accumulatedPauseTime += SystemClock.elapsedRealtime() - pausedTimeMillis
            Log.d(TAG, "Resumed playing")
        }
        invalidate()
    }
    
    fun pause() {
        if (isPlaying && !isPaused) {
            isPaused = true
            pausedTimeMillis = SystemClock.elapsedRealtime()
            Log.d(TAG, "Paused")
        }
    }
    
    fun stop() {
        isPlaying = false
        isPaused = false
        currentNoteIndex = 0
        Log.d(TAG, "Stopped")
        invalidate()
    }
    
    fun isPlaying(): Boolean {
        return isPlaying && !isPaused
    }
}
