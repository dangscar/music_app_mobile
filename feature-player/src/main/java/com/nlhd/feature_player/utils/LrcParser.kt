package com.nlhd.feature_player.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.util.regex.Pattern

data class LyricLine(
    val timeMs: Long,
    val text: String
)

object LrcParser {

    private val LRC_TIMESTAMP_PATTERN = Pattern.compile("\\[(\\d{2}):(\\d{2})(?:[.:](\\d{2,3}))?\\]")
    private val SRT_TIMESTAMP_PATTERN = Pattern.compile("(?:(\\d{1,2}):)?(\\d{2}):(\\d{2})[,.](\\d{1,3})\\s*-->")

    suspend fun fetchAndParse(subtitleUrl: String?, fallbackLyrics: String?): List<LyricLine> {
        if (!subtitleUrl.isNullOrEmpty()) {
            try {
                val content = withContext(Dispatchers.IO) {
                    URL(subtitleUrl).readText()
                }

                if (content.contains("-->") || subtitleUrl.endsWith(".srt", ignoreCase = true)) {
                    val parsedSrt = parseSrt(content)
                    if (parsedSrt.isNotEmpty()) {
                        return parsedSrt
                    }
                }

                val parsedLrc = parseLrc(content)
                if (parsedLrc.isNotEmpty()) {
                    return parsedLrc
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return parsePlainLyrics(fallbackLyrics)
    }

    fun parseSrt(srtContent: String): List<LyricLine> {
        val result = mutableListOf<LyricLine>()
        val lines = srtContent.lines()

        var currentStartMs: Long? = null
        val currentText = StringBuilder()

        for (line in lines) {
            val trimmed = line.trim()
            val matcher = SRT_TIMESTAMP_PATTERN.matcher(trimmed)
            if (matcher.find()) {
                if (currentStartMs != null && currentText.isNotBlank()) {
                    result.add(LyricLine(currentStartMs, currentText.toString().trim()))
                    currentText.clear()
                }

                val hours = matcher.group(1)?.toLongOrNull() ?: 0L
                val minutes = matcher.group(2)?.toLongOrNull() ?: 0L
                val seconds = matcher.group(3)?.toLongOrNull() ?: 0L
                val msStr = matcher.group(4) ?: "0"
                val millis = when (msStr.length) {
                    1 -> msStr.toLongOrNull()?.times(100) ?: 0L
                    2 -> msStr.toLongOrNull()?.times(10) ?: 0L
                    else -> msStr.toLongOrNull() ?: 0L
                }

                currentStartMs = ((hours * 3600) + (minutes * 60) + seconds) * 1000 + millis
            } else if (trimmed.matches(Regex("^\\d+$"))) {
                // Ignore index number line
            } else if (trimmed.isEmpty()) {
                if (currentStartMs != null && currentText.isNotBlank()) {
                    result.add(LyricLine(currentStartMs, currentText.toString().trim()))
                    currentText.clear()
                    currentStartMs = null
                }
            } else if (currentStartMs != null) {
                if (currentText.isNotEmpty()) currentText.append("\n")
                currentText.append(trimmed)
            }
        }

        if (currentStartMs != null && currentText.isNotBlank()) {
            result.add(LyricLine(currentStartMs, currentText.toString().trim()))
        }

        return result.sortedBy { it.timeMs }
    }

    fun parseLrc(lrcContent: String): List<LyricLine> {
        val lines = lrcContent.lines()
        val result = mutableListOf<LyricLine>()

        for (line in lines) {
            val matcher = LRC_TIMESTAMP_PATTERN.matcher(line)
            val timestamps = mutableListOf<Long>()
            var lastIndex = 0

            while (matcher.find()) {
                val minutes = matcher.group(1)?.toLongOrNull() ?: 0L
                val seconds = matcher.group(2)?.toLongOrNull() ?: 0L
                val msStr = matcher.group(3) ?: "0"
                val millis = when (msStr.length) {
                    1 -> msStr.toLongOrNull()?.times(100) ?: 0L
                    2 -> msStr.toLongOrNull()?.times(10) ?: 0L
                    else -> msStr.toLongOrNull() ?: 0L
                }

                val timeMs = (minutes * 60 + seconds) * 1000 + millis
                timestamps.add(timeMs)
                lastIndex = matcher.end()
            }

            val lyricText = line.substring(lastIndex).trim()
            if (timestamps.isNotEmpty() && lyricText.isNotEmpty()) {
                for (timeMs in timestamps) {
                    result.add(LyricLine(timeMs, lyricText))
                }
            }
        }

        return result.sortedBy { it.timeMs }
    }

    private fun parsePlainLyrics(plainLyrics: String?): List<LyricLine> {
        if (plainLyrics.isNullOrBlank()) return emptyList()
        return plainLyrics.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexed { index, text ->
                LyricLine(timeMs = index * 4000L, text = text)
            }
    }
}
