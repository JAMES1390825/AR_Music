package com.musicxml.ar.glasses.data

/**
 * 乐谱信息
 */
data class ScoreInfo(
    val id: String,
    val title: String,
    val composer: String,
    val fileName: String,
    val bpm: Int = 120,
    val difficulty: String = "初级",
    val description: String = ""
)
