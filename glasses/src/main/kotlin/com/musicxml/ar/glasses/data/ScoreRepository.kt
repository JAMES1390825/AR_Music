package com.musicxml.ar.glasses.data

import android.content.Context
import android.util.Log
import com.musicxml.ar.glasses.ScoreConfig
import com.musicxml.ar.shared.ScoreModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

/**
 * 乐谱仓库 - 统一数据访问入口
 * 自动选择数据源（assets 或 cloud）并支持智能降级
 */
class ScoreRepository(context: Context) {
    
    private val assetsDataSource = AssetsDataSource(context)
    private val cloudDataSource = CloudDataSource()
    
    private val primaryDataSource: ScoreDataSource = if (ScoreConfig.USE_CLOUD) {
        cloudDataSource
    } else {
        assetsDataSource
    }
    
    companion object {
        private const val TAG = "ScoreRepository"
    }
    
    /**
     * 获取乐谱列表
     */
    fun getScoreList(): List<ScoreInfo> {
        return primaryDataSource.getScoreList()
    }
    
    /**
     * 加载 MusicXML 原始内容（用于 WebView 渲染）
     */
    suspend fun loadScoreXml(fileName: String): String = withContext(Dispatchers.IO) {
        try {
            // 尝试从主数据源加载
            primaryDataSource.loadScore(fileName)
        } catch (e: Exception) {
            Log.w(TAG, "Primary data source failed: ${e.message}")
            
            // 如果启用降级且主数据源是云端，则尝试 assets
            if (ScoreConfig.ENABLE_FALLBACK && ScoreConfig.USE_CLOUD) {
                Log.i(TAG, "Falling back to assets...")
                assetsDataSource.loadScore(fileName)
            } else {
                throw e
            }
        }
    }
    
    /**
     * 加载并解析乐谱
     * 支持智能降级：云端失败时自动使用 assets
     */
    suspend fun loadScore(fileName: String): ScoreModel = withContext(Dispatchers.IO) {
        val xmlContent = try {
            // 尝试从主数据源加载
            primaryDataSource.loadScore(fileName)
        } catch (e: Exception) {
            Log.w(TAG, "Primary data source failed: ${e.message}")
            
            // 如果启用降级且主数据源是云端，则尝试 assets
            if (ScoreConfig.ENABLE_FALLBACK && ScoreConfig.USE_CLOUD) {
                Log.i(TAG, "Falling back to assets...")
                assetsDataSource.loadScore(fileName)
            } else {
                throw e
            }
        }
        
        // 解析 MusicXML
        parseMusicXML(xmlContent)
    }
    
    /**
     * 解析 MusicXML 文件
     * 简化版解析器，提取基本信息
     */
    private fun parseMusicXML(xmlContent: String): ScoreModel {
        try {
            val factory = DocumentBuilderFactory.newInstance()
            val builder = factory.newDocumentBuilder()
            val doc = builder.parse(xmlContent.byteInputStream())
            
            // 提取基本信息
            val title = doc.getElementsByTagName("work-title").item(0)?.textContent ?: "未命名"
            val composer = doc.getElementsByTagName("creator").item(0)?.textContent ?: "未知"
            
            // 提取节拍信息
            val tempo = try {
                doc.getElementsByTagName("per-minute").item(0)?.textContent?.toInt() ?: 120
            } catch (e: Exception) {
                120
            }
            
            val divisions = try {
                doc.getElementsByTagName("divisions").item(0)?.textContent?.toInt() ?: 1
            } catch (e: Exception) {
                1
            }
            
            // 提取拍号
            val beats = try {
                doc.getElementsByTagName("beats").item(0)?.textContent?.toInt() ?: 4
            } catch (e: Exception) {
                4
            }
            
            val beatType = try {
                doc.getElementsByTagName("beat-type").item(0)?.textContent?.toInt() ?: 4
            } catch (e: Exception) {
                4
            }
            
            // 提取音符
            val notes = mutableListOf<com.musicxml.ar.shared.NoteModel>()
            val noteElements = doc.getElementsByTagName("note")
            var currentTime = 0.0
            val secondsPerBeat = 60.0 / tempo
            
            for (i in 0 until noteElements.length) {
                val noteElement = noteElements.item(i) as Element
                
                // 检查是否是休止符
                val isRest = noteElement.getElementsByTagName("rest").length > 0
                
                // 获取时值
                val duration = try {
                    noteElement.getElementsByTagName("duration").item(0)?.textContent?.toInt() ?: 1
                } catch (e: Exception) {
                    1
                }
                
                val durationSec = (duration.toDouble() / divisions) * secondsPerBeat
                
                if (isRest) {
                    // 休止符
                    notes.add(
                        com.musicxml.ar.shared.NoteModel(
                            step = "B",
                            octave = 4,
                            duration = duration,
                            startSec = currentTime,
                            durationSec = durationSec,
                            isRest = true
                        )
                    )
                } else {
                    // 音符
                    val pitch = noteElement.getElementsByTagName("pitch").item(0) as? Element
                    if (pitch != null) {
                        val step = pitch.getElementsByTagName("step").item(0)?.textContent ?: "C"
                        val octave = try {
                            pitch.getElementsByTagName("octave").item(0)?.textContent?.toInt() ?: 4
                        } catch (e: Exception) {
                            4
                        }
                        val alter = try {
                            pitch.getElementsByTagName("alter").item(0)?.textContent?.toInt() ?: 0
                        } catch (e: Exception) {
                            0
                        }
                        
                        notes.add(
                            com.musicxml.ar.shared.NoteModel(
                                step = step,
                                alter = alter,
                                octave = octave,
                                duration = duration,
                                startSec = currentTime,
                                durationSec = durationSec,
                                isRest = false
                            )
                        )
                    }
                }
                
                currentTime += durationSec
            }
            
            Log.d(TAG, "Parsed score: $title by $composer, ${notes.size} notes, tempo=$tempo")
            
            return ScoreModel(
                title = title,
                composer = composer,
                tempo = tempo,
                divisions = divisions,
                timeSignature = com.musicxml.ar.shared.TimeSignature(beats, beatType),
                notes = notes
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse MusicXML", e)
            throw Exception("解析 MusicXML 失败: ${e.message}", e)
        }
    }
}
