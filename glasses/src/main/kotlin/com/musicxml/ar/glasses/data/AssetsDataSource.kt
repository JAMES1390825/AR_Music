package com.musicxml.ar.glasses.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 本地 Assets 数据源
 * 从 app/src/main/assets/scores/ 目录加载 MusicXML 文件
 */
class AssetsDataSource(private val context: Context) : ScoreDataSource {
    
    override suspend fun loadScore(fileName: String): String = withContext(Dispatchers.IO) {
        try {
            context.assets.open("scores/$fileName").bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            throw Exception("无法从 assets 加载乐谱: $fileName", e)
        }
    }
    
    override fun getScoreList(): List<ScoreInfo> {
        // 内置 6 首练习曲
        return listOf(
            ScoreInfo(
                id = "1",
                title = "C大调音阶",
                composer = "练习曲",
                fileName = "c-major-scale.xml",
                bpm = 120,
                difficulty = "入门",
                description = "基础音阶练习"
            ),
            ScoreInfo(
                id = "2",
                title = "小星星",
                composer = "法国民谣",
                fileName = "twinkle.xml",
                bpm = 120,
                difficulty = "初级",
                description = "经典儿歌"
            ),
            ScoreInfo(
                id = "3",
                title = "欢乐颂",
                composer = "贝多芬",
                fileName = "ode-to-joy.xml",
                bpm = 120,
                difficulty = "初级",
                description = "第九交响曲主题"
            ),
            ScoreInfo(
                id = "4",
                title = "玛丽有只小羊羔",
                composer = "美国民谣",
                fileName = "mary-lamb.xml",
                bpm = 120,
                difficulty = "入门",
                description = "简单旋律练习"
            ),
            ScoreInfo(
                id = "5",
                title = "生日快乐",
                composer = "传统歌曲",
                fileName = "happy-birthday.xml",
                bpm = 120,
                difficulty = "初级",
                description = "节日歌曲"
            ),
            ScoreInfo(
                id = "6",
                title = "G大调小步舞曲",
                composer = "Christian Petzold",
                fileName = "minuet-in-g.xml",
                bpm = 126,
                difficulty = "中级",
                description = "巴赫笔记本 BWV Anh. 114"
            )
        )
    }
}
