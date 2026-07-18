package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuantRepository(private val quantDao: QuantDao) {

    val userProfileFlow: Flow<UserProfile?> = quantDao.getUserProfileFlow()
    val mistakeLogsFlow: Flow<List<MistakeLog>> = quantDao.getMistakeLogsFlow()
    val dailyProgressFlow: Flow<DailyProgress?> = quantDao.getDailyProgressFlow()

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    suspend fun getOrCreateProfile(): UserProfile {
        var profile = quantDao.getUserProfile()
        if (profile == null) {
            profile = UserProfile()
            quantDao.insertUserProfile(profile)
        }
        return profile
    }

    suspend fun getOrCreateDailyProgress(): DailyProgress {
        val today = getTodayDateString()
        var progress = quantDao.getDailyProgress()
        if (progress == null || progress.date != today) {
            progress = DailyProgress(date = today)
            quantDao.insertDailyProgress(progress)
        }
        return progress
    }

    // Helper to calculate titles based on level
    private fun getTitleForLevel(level: Int): String {
        return when {
            level < 3 -> "Intern"
            level < 6 -> "Analyst"
            level < 10 -> "Researcher"
            level < 15 -> "Trader"
            level < 21 -> "Portfolio Manager"
            level < 28 -> "Quant"
            level < 36 -> "Senior Quant"
            level < 45 -> "Jane Street Candidate"
            level < 55 -> "Citadel Candidate"
            else -> "Legend"
        }
    }

    // Add XP and handle leveling up
    suspend fun addXp(amount: Int) {
        val profile = getOrCreateProfile()
        var newXp = profile.xp + amount
        var newLevel = profile.level
        
        while (newXp >= 100) {
            newXp -= 100
            newLevel += 1
        }
        
        val newTitle = getTitleForLevel(newLevel)
        
        val updatedProfile = profile.copy(
            level = newLevel,
            xp = newXp,
            title = newTitle
        )
        quantDao.insertUserProfile(updatedProfile)
    }

    // Record dynamic performance and adjust DNA metrics (Adaptive Difficulty)
    suspend fun recordActivityPerformance(
        topic: String, // "Mental Speed", "Probability", "Statistics", "Coding", "Market Intuition", "Reasoning", "Risk Thinking"
        isCorrect: Boolean,
        xpEarned: Int = if (isCorrect) 15 else 3
    ) {
        val profile = getOrCreateProfile()
        val delta = if (isCorrect) 2.5f else -1.5f
        
        val speed = if (topic == "Mental Speed") (profile.speedScore + delta).coerceIn(10f, 100f) else profile.speedScore
        val prob = if (topic == "Probability") (profile.probabilityScore + delta).coerceIn(10f, 100f) else profile.probabilityScore
        val stats = if (topic == "Statistics") (profile.statisticsScore + delta).coerceIn(10f, 100f) else profile.statisticsScore
        val coding = if (topic == "Coding") (profile.codingScore + delta).coerceIn(10f, 100f) else profile.codingScore
        val market = if (topic == "Market Intuition") (profile.marketIntuitionScore + delta).coerceIn(10f, 100f) else profile.marketIntuitionScore
        val reasoning = if (topic == "Mathematical Reasoning") (profile.mathReasoningScore + delta).coerceIn(10f, 100f) else profile.mathReasoningScore
        val risk = if (topic == "Risk Thinking") (profile.riskThinkingScore + delta).coerceIn(10f, 100f) else profile.riskThinkingScore

        val updatedProfile = profile.copy(
            speedScore = speed,
            probabilityScore = prob,
            statisticsScore = stats,
            codingScore = coding,
            marketIntuitionScore = market,
            mathReasoningScore = reasoning,
            riskThinkingScore = risk
        )
        quantDao.insertUserProfile(updatedProfile)
        
        addXp(xpEarned)
        updateStreakAndProgress(topic, isCorrect)
    }

    // Track streaks and increment daily metrics
    private suspend fun updateStreakAndProgress(topic: String, isCorrect: Boolean) {
        if (!isCorrect) return
        
        val today = getTodayDateString()
        val progress = getOrCreateDailyProgress()
        
        var quant = progress.mathCompleted
        var prob = progress.probCompleted
        var stats = progress.statsCompleted
        var coding = progress.codingCompleted
        var finance = progress.financeCompleted

        when (topic) {
            "Mental Speed" -> quant = (quant + 1).coerceAtMost(5)
            "Probability" -> prob = (prob + 1).coerceAtMost(5)
            "Statistics" -> stats = (stats + 1).coerceAtMost(5)
            "Coding" -> coding = (coding + 1).coerceAtMost(5)
            "Market Intuition", "Risk Thinking", "Mathematical Reasoning" -> finance = (finance + 1).coerceAtMost(5)
        }

        val updatedProgress = progress.copy(
            mathCompleted = quant,
            probCompleted = prob,
            statsCompleted = stats,
            codingCompleted = coding,
            financeCompleted = finance
        )
        quantDao.insertDailyProgress(updatedProgress)

        // Check if daily streak completed (all categories reached 5 correct answers today)
        if (quant >= 5 && prob >= 5 && stats >= 5 && coding >= 5 && finance >= 5) {
            val profile = getOrCreateProfile()
            if (profile.lastActiveDate != today) {
                // Determine streak update
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val yesterdayStr = sdf.format(Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000))
                
                val newStreak = if (profile.lastActiveDate == yesterdayStr || profile.lastActiveDate.isEmpty()) {
                    profile.streak + 1
                } else if (profile.lastActiveDate == today) {
                    profile.streak // already counted
                } else {
                    1 // streak broken, reset to 1
                }

                val updatedProfile = profile.copy(
                    streak = newStreak,
                    lastActiveDate = today
                )
                quantDao.insertUserProfile(updatedProfile)
                addXp(50) // Big bonus for completing the daily challenge streak!
            }
        }
    }

    suspend fun logMistake(
        topic: String,
        subTopic: String,
        question: String,
        userAnswer: String,
        correctAnswer: String,
        explanation: String
    ) {
        val mistake = MistakeLog(
            topic = topic,
            subTopic = subTopic,
            question = question,
            userAnswer = userAnswer,
            correctAnswer = correctAnswer,
            explanation = explanation
        )
        quantDao.insertMistake(mistake)
    }

    suspend fun getRecentMistakes(): List<MistakeLog> {
        return quantDao.getRecentMistakes()
    }

    suspend fun deleteMistake(id: Int) {
        quantDao.deleteMistakeById(id)
    }

    suspend fun clearMistakes() {
        quantDao.clearAllMistakes()
    }
}
