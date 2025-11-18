package com.musicxml.ar.mobile

import com.musicxml.ar.shared.NoteModel
import com.musicxml.ar.shared.ScoreModel
import com.musicxml.ar.shared.TimeSignature
import org.audiveris.proxymusic.*
import java.io.InputStream
import javax.xml.bind.JAXBContext

/**
 * MusicXML 解析器
 * 将 MusicXML 文件解析为 ScoreModel
 */
object MusicXMLParser {
    
    fun parse(inputStream: InputStream?): ScoreModel {
        if (inputStream == null) {
            throw IllegalArgumentException("Input stream is null")
        }
        
        val context = JAXBContext.newInstance(ScorePartwise::class.java)
        val unmarshaller = context.createUnmarshaller()
        val scorePartwise = unmarshaller.unmarshal(inputStream) as ScorePartwise
        
        // 提取基本信息
        val title = scorePartwise.movementTitle ?: "Untitled"
        val composer = extractComposer(scorePartwise)
        
        // 提取第一个 part 的信息
        val firstPart = scorePartwise.part.firstOrNull()
            ?: throw IllegalArgumentException("No parts found in MusicXML")
        
        var divisions = 1
        var tempo = 120
        var timeSignature = TimeSignature(4, 4)
        var currentClef = "treble" // Default to treble clef

        val notes = mutableListOf<NoteModel>()
        var currentTimeSec = 0.0
        var measureNumber = 1
        
        // 遍历所有 measure
        for (measure in firstPart.measure) {
            measureNumber = measure.number?.toIntOrNull() ?: measureNumber
            
            // 遍历 measure 中的所有元素
            for (element in measure.noteOrBackupOrForward) {
                when (element) {
                    is Note -> {
                        val note = parseNote(
                            element,
                            divisions,
                            tempo,
                            currentTimeSec,
                            measureNumber,
                            currentClef
                        )
                        notes.add(note)

                        // Only advance time for notes that are not part of a chord
                        if (element.chord == null) {
                            currentTimeSec = note.startSec + note.durationSec
                        }
                    }
                    is Backup -> {
                        val backupDuration = element.duration.toInt()
                        val backupSec = (backupDuration.toDouble() / divisions) * (60.0 / tempo)
                        currentTimeSec -= backupSec
                    }
                    is Forward -> {
                        val forwardDuration = element.duration.toInt()
                        val forwardSec = (forwardDuration.toDouble() / divisions) * (60.0 / tempo)
                        currentTimeSec += forwardSec
                    }
                    is Attributes -> {
                        // 更新 divisions
                        element.divisions?.let {
                            divisions = it.toInt()
                        }
                        
                        // 更新拍号
                        element.time?.firstOrNull()?.let { time ->
                            val beats = time.timeSignature.firstOrNull()?.value?.toIntOrNull() ?: 4
                            val beatType = time.timeSignature.getOrNull(1)?.value?.toIntOrNull() ?: 4
                            timeSignature = TimeSignature(beats, beatType)
                        }

                        // 更新谱号
                        element.clef?.firstOrNull()?.let { clef ->
                            currentClef = when (clef.sign) {
                                ClefSign.G -> "treble"
                                ClefSign.F -> "bass"
                                ClefSign.C -> "alto"
                                else -> "treble"
                            }
                        }
                    }
                    is Direction -> {
                        // 提取速度标记
                        element.directionType?.forEach { dirType ->
                            dirType.metronome?.let { metronome ->
                                metronome.perMinute?.value?.let { bpm ->
                                    tempo = bpm.toInt()
                                }
                            }
                        }
                    }
                }
            }
        }
        
        return ScoreModel(
            title = title,
            composer = composer,
            tempo = tempo,
            divisions = divisions,
            timeSignature = timeSignature,
            notes = notes
        )
    }
    
    private fun parseNote(
        note: Note,
        divisions: Int,
        tempo: Int,
        startTimeSec: Double,
        measureNumber: Int,
        clef: String
    ): NoteModel {
        val isRest = note.rest != null
        
        val duration = note.duration?.toInt() ?: 0
        val durationSec = (duration.toDouble() / divisions) * (60.0 / tempo)
        
        val step = note.pitch?.step?.name ?: "C"
        val alter = note.pitch?.alter?.toInt() ?: 0
        val octave = note.pitch?.octave ?: 4
        
        return NoteModel(
            step = step,
            alter = alter,
            octave = octave,
            duration = duration,
            startSec = startTimeSec,
            durationSec = durationSec,
            isRest = isRest,
            measure = measureNumber,
            voice = note.voice?.toIntOrNull() ?: 1,
            clef = clef
        )
    }
    
    private fun extractComposer(score: ScorePartwise): String {
        return score.identification?.creator?.firstOrNull { it.type == "composer" }?.value ?: "Unknown"
    }
}
