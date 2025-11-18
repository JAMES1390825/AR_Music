package com.musicxml.ar.glasses.data

/**
 * 乐谱数据源接口
 * 支持多种实现：本地 assets、云端下载等
 */
interface ScoreDataSource {
    /**
     * 加载 MusicXML 文件内容
     * @param fileName 文件名（如 "twinkle.xml"）
     * @return XML 文件内容
     * @throws Exception 加载失败时抛出异常
     */
    suspend fun loadScore(fileName: String): String
    
    /**
     * 获取所有可用乐谱列表
     */
    fun getScoreList(): List<ScoreInfo>
}
