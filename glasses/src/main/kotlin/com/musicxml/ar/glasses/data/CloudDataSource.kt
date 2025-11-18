package com.musicxml.ar.glasses.data

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.musicxml.ar.glasses.ScoreConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * 云端曲目列表配置
 */
data class ScoreListConfig(
    @SerializedName("version") val version: Int,
    @SerializedName("scores") val scores: List<ScoreInfo>
)

/**
 * 云端数据源
 * 从云端 URL 下载 MusicXML 文件（支持 OSS/COS/GitHub 等）
 * 支持动态加载曲目列表（从 scores.json）
 */
class CloudDataSource(
    private val baseUrl: String = ScoreConfig.CLOUD_BASE_URL
) : ScoreDataSource {
    
    companion object {
        private const val TAG = "CloudDataSource"
        private const val CONFIG_FILE = "scores.json"
    }
    
    // 缓存的曲目列表
    private var cachedScoreList: List<ScoreInfo>? = null
    
    override suspend fun loadScore(fileName: String): String = withContext(Dispatchers.IO) {
        val url = "$baseUrl/$fileName"
        Log.d(TAG, "Downloading score from: $url")
        
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = ScoreConfig.NETWORK_TIMEOUT_MS.toInt()
            connection.readTimeout = ScoreConfig.NETWORK_TIMEOUT_MS.toInt()
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val content = connection.inputStream.bufferedReader().use { it.readText() }
                Log.d(TAG, "Successfully downloaded: $fileName (${content.length} bytes)")
                content
            } else {
                throw Exception("HTTP error: $responseCode")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download score: $fileName", e)
            throw Exception("无法从云端下载乐谱: $fileName - ${e.message}", e)
        }
    }
    
    override fun getScoreList(): List<ScoreInfo> {
        // 云端曲目列表（与 assets 保持一致）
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
