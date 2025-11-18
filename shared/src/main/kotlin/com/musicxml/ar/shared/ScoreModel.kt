package com.musicxml.ar.shared

import com.google.gson.Gson

/**
 * 乐谱数据模型 - 手机端和眼镜端共享
 */
data class ScoreModel(
    val title: String = "",
    val composer: String = "",
    val tempo: Int = 120,  // BPM
    val divisions: Int = 1,  // 每四分音符的 ticks
    val timeSignature: TimeSignature = TimeSignature(4, 4),
    val notes: List<NoteModel> = emptyList()
) {
    fun toJson(): String = Gson().toJson(this)
    
    companion object {
        fun fromJson(json: String): ScoreModel = Gson().fromJson(json, ScoreModel::class.java)
    }
}

data class TimeSignature(
    val beats: Int = 4,
    val beatType: Int = 4
)

data class NoteModel(
    val step: String,  // C, D, E, F, G, A, B
    val alter: Int = 0,  // -1=flat, 0=natural, 1=sharp
    val octave: Int,
    val duration: Int,  // ticks
    val startSec: Double,  // 开始时间（秒）
    val durationSec: Double,  // 持续时间（秒）
    val isRest: Boolean = false,
    val measure: Int = 1,
    val voice: Int = 1,
    val clef: String = "treble"  // treble, bass
) {
    /**
     * 获取完整音符名称（用于 VexFlow）
     */
    fun getVexFlowNoteName(): String {
        if (isRest) return "b/4"  // VexFlow rest notation
        
        val alterStr = when (alter) {
            -1 -> "b"
            1 -> "#"
            else -> ""
        }
        return "$step$alterStr/$octave"
    }
    
    /**
     * 获取音符时值（用于 VexFlow）
     */
    fun getVexFlowDuration(): String {
        // 简化映射：基于 duration 和 divisions
        // 实际应用中需要更精确的计算
        return when {
            duration >= 4 -> "w"  // whole
            duration >= 2 -> "h"  // half
            duration >= 1 -> "q"  // quarter
            else -> "8"  // eighth
        }
    }
}

/**
 * 控制消息
 */
data class ControlMessage(
    val type: String,  // "control"
    val cmd: String,  // "pause", "resume", "stop"
    val value: String = ""  // 可选参数值
) {
    fun toJson(): String = Gson().toJson(this)
    
    companion object {
        fun fromJson(json: String): ControlMessage = Gson().fromJson(json, ControlMessage::class.java)
    }
}
