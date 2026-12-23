package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AnalyticsCalculator {

    private const val SESSION_GAP_MS = 20 * 60 * 1000L

    fun targetPaceForExam(exam: String): Int = when {
        exam.contains("SSC", ignoreCase = true) -> 36
        exam.contains("IBPS", ignoreCase = true) || exam.contains("SBI", ignoreCase = true) -> 36
        exam.contains("RRB", ignoreCase = true) -> 54
        exam.contains("UPSC", ignoreCase = true) -> 72
        else -> 45
    }

    private fun penaltyRatioForExam(exam: String): Float = when {
        exam.contains("UPSC", ignoreCase = true) -> 0.33f   // +2 / -0.66
        exam.contains("RRB", ignoreCase = true) -> 0.33f    // +1 / -0.33
        exam.contains("IBPS", ignoreCase = true) || exam.contains("SBI", ignoreCase = true) -> 0.25f
        else -> 0.25f                                       // SSC +2 / -0.50
    }

    fun compute(
        attempts: List<QuizAttempt>,
        examFilter: String = "All"
    ): AnalyticsSnapshot {
        val scoped = if (examFilter == "All" || examFilter.isBlank()) {
            attempts
        } else {
            attempts.filter { it.exam.equals(examFilter, ignoreCase = true) }
        }
        if (scoped.isEmpty()) {
            return AnalyticsSnapshot(targetPaceSec = targetPaceForExam(examFilter))
        }

        val total = scoped.size
        val correct = scoped.count { it.correct }
        val sortedTimes = scoped.map { it.timeSpentSec.toInt().coerceAtLeast(1) }.sorted()
        val avgTime = (sortedTimes.sum() / total.coerceAtLeast(1))
        val medianTime = if (sortedTimes.size % 2 == 1) {
            sortedTimes[sortedTimes.size / 2]
        } else {
            (sortedTimes[sortedTimes.size / 2 - 1] + sortedTimes[sortedTimes.size / 2]) / 2
        }
        val fastest = sortedTimes.first()
        val slowest = sortedTimes.last()
        val aiCount = scoped.count { it.source == "AI_NEWS" }
        val targetPace = targetPaceForExam(examFilter)

        val subjectStats = scoped.groupBy { it.subject.ifBlank { "General Studies" } }
            .map { (subj, list) ->
                val subAvg = (list.sumOf { it.timeSpentSec.toInt().coerceAtLeast(1) } / list.size.coerceAtLeast(1))
                SubjectStat(
                    subject = subj,
                    attempts = list.size,
                    correct = list.count { it.correct },
                    avgTimeSec = subAvg
                )
            }
            .sortedByDescending { it.attempts }

        val eraStats = listOf("1995–2004", "2005–2014", "2015–2025", "Live News AI").map { label ->
            val list = scoped.filter { att ->
                when (label) {
                    "1995–2004" -> att.source != "AI_NEWS" && att.year in 1995..2004
                    "2005–2014" -> att.source != "AI_NEWS" && att.year in 2005..2014
                    "2015–2025" -> att.source != "AI_NEWS" && att.year in 2015..2025
                    else -> att.source == "AI_NEWS" || att.year >= 2026
                }
            }
            EraStat(label, list.size, list.count { it.correct })
        }

        val weakTopics = scoped.groupBy { it.subject to it.topic }
            .map { (key, list) ->
                val tAvg = (list.sumOf { it.timeSpentSec.toInt().coerceAtLeast(1) } / list.size.coerceAtLeast(1))
                TopicStat(key.first, key.second, list.size, list.count { it.correct }, tAvg)
            }
            .filter { it.accuracy < 0.75f }
            .sortedWith(compareBy<TopicStat> { it.accuracy }.thenByDescending { it.attempts })
            .take(5)

        val speedBuckets = listOf(
            Triple("<15s", "Lightning", { s: Int -> s < 15 }),
            Triple("15–30s", "Target", { s: Int -> s in 15..30 }),
            Triple("30–60s", "Steady", { s: Int -> s in 31..60 }),
            Triple("60s+", "Slow", { s: Int -> s > 60 })
        ).map { (label, hint, predicate) ->
            val matching = scoped.filter { predicate(it.timeSpentSec.toInt().coerceAtLeast(1)) }
            SpeedBucket(
                label = label,
                rangeHint = hint,
                count = matching.size,
                correct = matching.count { it.correct }
            )
        }

        // Chronological order (oldest -> newest) for historical trend charts
        val chronological = scoped.sortedBy { it.createdAt?.toDate()?.time ?: 0L }
        val dayKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayLabelFmt = SimpleDateFormat("d MMM", Locale.US)
        val fullDateFmt = SimpleDateFormat("d MMM, h:mm a", Locale.US)

        // Group into mock/practice sittings (attempts within 20 minutes of previous)
        val rawSessions = mutableListOf<MutableList<QuizAttempt>>()
        var lastTimeMs: Long? = null
        chronological.forEach { att ->
            val t = att.createdAt?.toDate()?.time
            if (rawSessions.isEmpty() || (t != null && lastTimeMs != null && (t - lastTimeMs!!) > SESSION_GAP_MS)) {
                rawSessions.add(mutableListOf(att))
            } else {
                rawSessions.last().add(att)
            }
            if (t != null) lastTimeMs = t
        }

        // If user only has 1 session with >= 6 questions, split into rolling blocks of 5 so trend is immediately informative
        val normalizedSessions: List<List<QuizAttempt>> = if (rawSessions.size == 1 && rawSessions.first().size >= 6) {
            rawSessions.first().chunked(5)
        } else {
            rawSessions
        }

        val sessionTrends = normalizedSessions.takeLast(12).mapIndexed { index, list ->
            val sTotal = list.size
            val sCorrect = list.count { it.correct }
            val sWrong = sTotal - sCorrect
            val sAvgTime = (list.sumOf { it.timeSpentSec.toInt().coerceAtLeast(1) } / sTotal.coerceAtLeast(1))
            val dominantExam = list.groupingBy { it.exam }.eachCount().maxByOrNull { it.value }?.key ?: "Mixed"
            val penaltyRatio = penaltyRatioForExam(dominantExam)
            val rawPct = sCorrect.toFloat() / sTotal.toFloat()
            val netPct = ((sCorrect - (sWrong * penaltyRatio)) / sTotal.toFloat()).coerceIn(0f, 1f)
            val dt = list.lastOrNull()?.createdAt?.toDate()
            ScoreTrendPoint(
                id = "sess_$index",
                label = "S${index + 1}",
                fullDateLabel = dt?.let { fullDateFmt.format(it) } ?: "Session ${index + 1}",
                scorePercent = rawPct,
                netScorePercent = netPct,
                attempts = sTotal,
                correct = sCorrect,
                wrong = sWrong,
                avgTimeSec = sAvgTime,
                examTag = dominantExam
            )
        }

        val dailyTrends = chronological
            .groupBy { att -> att.createdAt?.toDate()?.let { dayKeyFmt.format(it) } ?: "Recent" }
            .entries
            .toList()
            .takeLast(10)
            .mapIndexed { idx, (_, list) ->
                val dTotal = list.size
                val dCorrect = list.count { it.correct }
                val dWrong = dTotal - dCorrect
                val dAvgTime = (list.sumOf { it.timeSpentSec.toInt().coerceAtLeast(1) } / dTotal.coerceAtLeast(1))
                val dominantExam = list.groupingBy { it.exam }.eachCount().maxByOrNull { it.value }?.key ?: "Mixed"
                val penaltyRatio = penaltyRatioForExam(dominantExam)
                val rawPct = dCorrect.toFloat() / dTotal.toFloat()
                val netPct = ((dCorrect - (dWrong * penaltyRatio)) / dTotal.toFloat()).coerceIn(0f, 1f)
                val dt = list.lastOrNull()?.createdAt?.toDate()
                val shortLbl = dt?.let { dayLabelFmt.format(it) } ?: "D${idx + 1}"
                ScoreTrendPoint(
                    id = "day_$idx",
                    label = shortLbl,
                    fullDateLabel = dt?.let { dayLabelFmt.format(it) } ?: "Recent",
                    scorePercent = rawPct,
                    netScorePercent = netPct,
                    attempts = dTotal,
                    correct = dCorrect,
                    wrong = dWrong,
                    avgTimeSec = dAvgTime,
                    examTag = dominantExam
                )
            }

        val bestSessionPct = sessionTrends.maxOfOrNull { (it.scorePercent * 100).toInt() }
            ?: (correct * 100 / total.coerceAtLeast(1))

        val scoreDeltaPct = if (sessionTrends.size >= 2) {
            val mid = sessionTrends.size / 2
            val earlyAvg = sessionTrends.take(mid).map { it.scorePercent }.average().toFloat()
            val lateAvg = sessionTrends.drop(mid).map { it.scorePercent }.average().toFloat()
            ((lateAvg - earlyAvg) * 100).toInt()
        } else {
            0
        }

        return AnalyticsSnapshot(
            totalAttempts = total,
            totalCorrect = correct,
            accuracy = correct.toFloat() / total.toFloat(),
            avgTimeSec = avgTime,
            medianTimeSec = medianTime,
            fastestTimeSec = fastest,
            slowestTimeSec = slowest,
            targetPaceSec = targetPace,
            aiNewsAttempts = aiCount,
            bestSessionPct = bestSessionPct,
            scoreDeltaPct = scoreDeltaPct,
            subjectStats = subjectStats,
            eraStats = eraStats,
            weakTopics = weakTopics,
            speedBuckets = speedBuckets,
            sessionTrends = sessionTrends,
            dailyTrends = dailyTrends
        )
    }
}
