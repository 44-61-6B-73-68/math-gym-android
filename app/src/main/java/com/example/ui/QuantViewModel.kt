package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiApiClient
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

sealed interface QuantScreen {
    object Dashboard : QuantScreen
    object SkillTree : QuantScreen
    object MentalMathGym : QuantScreen
    object SpeedRound : QuantScreen
    object MarketPattern : QuantScreen
    object OptionIntuition : QuantScreen
    object ProbDungeon : QuantScreen
    object CustomDrillSetup : QuantScreen
    object CustomDrill : QuantScreen
    object AICoach : QuantScreen
    object Achievements : QuantScreen
    object Techniques : QuantScreen
    object MistakesLedger : QuantScreen
}

class QuantViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: QuantRepository

    var dailyMathHack = MutableStateFlow(Pair("Loading...", "Fetching daily math hack..."))

    init {
        val database = AppDatabase.getDatabase(application)
        repository = QuantRepository(database.quantDao())
        
        viewModelScope.launch {
            val dailySeed = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
            val hack = com.example.api.GeminiApiClient.getDailyMathHack(dailySeed)
            dailyMathHack.value = hack
        }
        // Initialize default profiles
        viewModelScope.launch {
            repository.getOrCreateProfile()
            repository.getOrCreateDailyProgress()
        }
    }

    // Reactive State
    val userProfile: StateFlow<UserProfile> = repository.userProfileFlow
        .map { it ?: UserProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val dailyProgress: StateFlow<DailyProgress> = repository.dailyProgressFlow
        .map { it ?: DailyProgress() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyProgress())

    val mistakeLogs: StateFlow<List<MistakeLog>> = repository.mistakeLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Navigation State
    private val _currentScreen = MutableStateFlow<QuantScreen>(QuantScreen.Dashboard)
    val currentScreen: StateFlow<QuantScreen> = _currentScreen.asStateFlow()

    // AI Coach Text
    private val _coachFeedback = MutableStateFlow<String>("Generating coaching advice based on your profile...")
    val coachFeedback: StateFlow<String> = _coachFeedback.asStateFlow()

    private val _isCoachLoading = MutableStateFlow(false)
    val isCoachLoading: StateFlow<Boolean> = _isCoachLoading.asStateFlow()

    // Achievements list
    val achievements = listOf(
        Achievement("Intern Ascent", "Reach Level 3 to unlock Analyst duties", "🏆"),
        Achievement("Mental Speedster", "Achieve 80+ in Mental Speed DNA", "⚡"),
        Achievement("Bayesian Master", "Defeat 3 Dungeon Monsters", "🎲"),
        Achievement("Option Architect", "Correctly identify 5 Payoff diagrams", "📈"),
        Achievement("Math Legend", "Reach Level 10 and obtain PM Title", "👑")
    )

    fun navigateTo(screen: QuantScreen) {
        _currentScreen.value = screen
        if (screen is QuantScreen.AICoach) {
            fetchAI_CoachFeedback()
        }
    }

    // --- GAME MODULES STATE ---

    // Detailed Solutions / Explanations for each game
    var mathDetailedSolution = MutableStateFlow("")
    var speedDetailedSolution = MutableStateFlow("")
    var marketDetailedSolution = MutableStateFlow("")
    var optionDetailedSolution = MutableStateFlow("")
    var dungeonDetailedSolution = MutableStateFlow("")

    // 1. Mental Math Gym State
    var mathQuestion = MutableStateFlow("")
    var mathCorrectAnswer = ""
    var mathUserAnswer = MutableStateFlow("")
    var mathFeedback = MutableStateFlow("")
    var mathTimeLeft = MutableStateFlow(8) // dynamically updated
    var isMathActive = MutableStateFlow(false)
    var mathStreak = MutableStateFlow(0)
    var mathDrillCount = MutableStateFlow(0) // target 5

    // 2. Math Speed Round State
    var speedRoundScore = MutableStateFlow(0)
    var speedRoundTimer = MutableStateFlow(60) // 1 minute round
    var isSpeedRoundActive = MutableStateFlow(false)
    var speedQuestion = MutableStateFlow("")
    var speedCorrectAnswer = ""
    var speedOptions = MutableStateFlow<List<String>>(emptyList())
    var speedFeedback = MutableStateFlow("")

    // 3. Market Pattern Game State
    var marketChartPoints = MutableStateFlow<List<Float>>(emptyList())
    var marketPatternType = "" // "Trend", "Volatility", "Mean Reverting", "Random Walk", "Jump"
    var marketChartVisible = MutableStateFlow(false)
    var marketSelectedOption = MutableStateFlow<String?>(null)
    var marketFeedback = MutableStateFlow("")
    var isMarketActive = MutableStateFlow(false)
    val marketOptionsList = listOf("Trend Upward", "Mean Reverting", "Random Walk", "Volatility Spike", "Jump Diffusion")

    // 4. Option Intuition Game State
    var optionPayoffPoints = MutableStateFlow<List<Pair<Float, Float>>>(emptyList()) // x to y
    var optionCorrectStrategy = "" // "Call", "Put", "Butterfly", "Iron Condor", "Straddle", "Strangle"
    var optionSelectedOption = MutableStateFlow<String?>(null)
    var optionFeedback = MutableStateFlow("")
    var isOptionActive = MutableStateFlow(false)
    val optionStrategiesList = listOf("Call Payoff", "Put Payoff", "Straddle Payoff", "Butterfly Spread", "Iron Condor", "Covered Call")

    // Custom Arithmetic Drill State (Zetamac Style)
    var customAddMin = MutableStateFlow(2)
    var customAddMax = MutableStateFlow(100)
    var customSubMin = MutableStateFlow(2)
    var customSubMax = MutableStateFlow(100)
    var customMulMin = MutableStateFlow(2)
    var customMulMax = MutableStateFlow(12)
    var customMulMin2 = MutableStateFlow(2)
    var customMulMax2 = MutableStateFlow(100)
    var customDivMin = MutableStateFlow(2)
    var customDivMax = MutableStateFlow(12)
    var customDivMin2 = MutableStateFlow(2)
    var customDivMax2 = MutableStateFlow(100)
    
    var customAddEnabled = MutableStateFlow(true)
    var customSubEnabled = MutableStateFlow(true)
    var customMulEnabled = MutableStateFlow(true)
    var customDivEnabled = MutableStateFlow(true)
    
    var customDuration = MutableStateFlow(120) // in seconds
    
    var customDrillScore = MutableStateFlow(0)
    var customDrillTimer = MutableStateFlow(120)
    var isCustomDrillActive = MutableStateFlow(false)
    var customDrillQuestion = MutableStateFlow("")
    var customDrillAnswer = ""

    // 5. Probability Dungeon RPG State
    var dungeonMonsterName = MutableStateFlow("Bayesian Dragon")
    var dungeonMonsterHp = MutableStateFlow(100)
    var dungeonPlayerHp = MutableStateFlow(100)
    var dungeonQuestion = MutableStateFlow("")
    var dungeonCorrectAnswer = ""
    var dungeonOptions = MutableStateFlow<List<String>>(emptyList())
    var dungeonFeedback = MutableStateFlow("")
    var isDungeonActive = MutableStateFlow(false)
    var dungeonLevel = MutableStateFlow(1)

    // 6. Mistakes Ledger & Re-evaluation Timed Gym
    var currentReattemptMistake = MutableStateFlow<MistakeLog?>(null)
    var reattemptUserAnswer = MutableStateFlow("")
    var reattemptFeedback = MutableStateFlow("")
    var reattemptTimeLeft = MutableStateFlow(15)
    var isReattemptActive = MutableStateFlow(false)

    // Get dynamic time limit based on User Profile Level and active module Streak
    fun getDynamicTimeLimit(): Int {
        val level = userProfile.value.level
        val activeStreak = maxOf(mathStreak.value, speedRoundScore.value, dungeonLevel.value)
        val streak = maxOf(userProfile.value.streak, activeStreak)
        // Base time limit starts at 15 seconds, reducing VERY gradually based on level & streak
        val calculated = 15f - (level * 0.2f) - (streak * 0.1f)
        return calculated.roundToInt().coerceIn(4, 15)
    }

    // --- MENTAL MATH GYM IMPLEMENTATION ---
    fun startMentalMathGym() {
        mathStreak.value = 0
        mathDrillCount.value = 0
        isMathActive.value = true
        generateMathQuestion()
    }

    private fun generateMathQuestion() {
        mathUserAnswer.value = ""
        mathFeedback.value = ""
        mathTimeLeft.value = getDynamicTimeLimit()
        
        val level = userProfile.value.level
        val type = Random.nextInt(7)
        when (type) {
            0 -> { // percentage changes (Difficulty Scales with Level)
                val original = if (level > 8) Random.nextInt(5, 30) * 10 else Random.nextInt(4, 20) * 10
                val percent = if (level > 6) listOf(12, 15, 18, 25, 35, 50).random() else listOf(10, 15, 20, 25, 50).random()
                val isIncrease = Random.nextBoolean()
                if (isIncrease) {
                    mathQuestion.value = "Increase $original by $percent%"
                    mathCorrectAnswer = (original * (1 + percent / 100f)).roundToInt().toString()
                    mathDetailedSolution.value = "To increase $original by $percent%:\n" +
                            "1. Find $percent% of $original: $original * ($percent/100) = ${original * percent / 100}.\n" +
                            "2. Add to original: $original + ${original * percent / 100} = $mathCorrectAnswer.\n" +
                            "💡 Multiplier Trick: $original * ${1 + percent / 100f} = $mathCorrectAnswer."
                } else {
                    mathQuestion.value = "Decrease $original by $percent%"
                    mathCorrectAnswer = (original * (1 - percent / 100f)).roundToInt().toString()
                    mathDetailedSolution.value = "To decrease $original by $percent%:\n" +
                            "1. Find $percent% of $original: $original * ($percent/100) = ${original * percent / 100}.\n" +
                            "2. Subtract from original: $original - ${original * percent / 100} = $mathCorrectAnswer.\n" +
                            "💡 Multiplier Trick: $original * ${1 - percent / 100f} = $mathCorrectAnswer."
                }
            }
            1 -> { // logarithms
                val base = listOf(2, 10).random()
                if (base == 2) {
                    val expMax = if (level > 10) 9 else if (level > 5) 8 else 7
                    val exp = Random.nextInt(3, expMax) // 8 to 256
                    val value = 2.0.pow(exp).toInt()
                    mathQuestion.value = "log2($value)"
                    mathCorrectAnswer = exp.toString()
                    mathDetailedSolution.value = "log2($value) asks: 'To what power do we raise 2 to get $value?'\n" +
                            "2^x = $value => x = $exp.\n" +
                            "💡 Powers of 2 are essential to memorize: 2^3=8, 2^4=16, 2^5=32, 2^6=64, 2^7=128, 2^8=256."
                } else {
                    val exp = Random.nextInt(1, 4) // 10 to 1000
                    val value = 10.0.pow(exp).toInt()
                    mathQuestion.value = "log10($value)"
                    mathCorrectAnswer = exp.toString()
                    mathDetailedSolution.value = "log10($value) asks: 'To what power do we raise 10 to get $value?'\n" +
                            "Count the zeros in $value: it has $exp zero(s).\n" +
                            "10^$exp = $value."
                }
            }
            2 -> { // square roots nearest integer
                val base = if (level > 8) Random.nextInt(15, 35) else Random.nextInt(10, 30)
                val noise = Random.nextInt(-20, 20)
                val value = (base * base + noise).coerceAtLeast(1)
                mathQuestion.value = "sqrt($value) nearest integer"
                mathCorrectAnswer = base.toString()
                mathDetailedSolution.value = "To find sqrt($value) to nearest integer:\n" +
                        "1. Note surrounding perfect squares:\n" +
                        "   - ${base}^2 = ${base * base}\n" +
                        "   - ${base-1}^2 = ${(base-1)*(base-1)}\n" +
                        "   - ${base+1}^2 = ${(base+1)*(base+1)}\n" +
                        "2. $value is closest to ${base * base}, so sqrt($value) is approx $base."
            }
            3 -> { // expected values
                val headsReward = if (level > 8) Random.nextInt(3, 15) * 2 else Random.nextInt(2, 10) * 2
                val tailsPenalty = if (level > 8) Random.nextInt(2, 8) * 2 else Random.nextInt(1, 5) * 2
                mathQuestion.value = "EV: Flip coin. Head = +$headsReward, Tail = -$tailsPenalty"
                mathCorrectAnswer = ((headsReward - tailsPenalty) / 2f).roundToInt().toString()
                mathDetailedSolution.value = "Expected Value (EV) = Sum of (Probability * Outcome)\n" +
                        "- P(Head) = 0.5, Outcome = +$headsReward\n" +
                        "- P(Tail) = 0.5, Outcome = -$tailsPenalty\n" +
                        "EV = (0.5 * $headsReward) + (0.5 * -$tailsPenalty) = ${headsReward/2f} - ${tailsPenalty/2f} = ${(headsReward - tailsPenalty)/2f}.\n" +
                        "Nearest integer is $mathCorrectAnswer."
            }
            4 -> { // powers of 2 & 3
                val base = if (level > 8) 3 else 2
                val exp = if (base == 3) Random.nextInt(3, 5) else Random.nextInt(4, 9)
                mathQuestion.value = "$base^$exp"
                mathCorrectAnswer = base.toDouble().pow(exp).toInt().toString()
                mathDetailedSolution.value = "$base^$exp means multiplying $base by itself $exp times.\n" +
                        "Calculation: " + (1..exp).map { base.toString() }.joinToString(" * ") + " = $mathCorrectAnswer."
            }
            5 -> { // products / mental speed (Scales with Level)
                val limit = if (level > 10) 25 else if (level > 5) 20 else 16
                val a = Random.nextInt(11, limit)
                val b = Random.nextInt(11, limit)
                mathQuestion.value = "$a × $b"
                mathCorrectAnswer = (a * b).toString()
                mathDetailedSolution.value = "To mentally multiply $a × $b:\n" +
                        "💡 Algebraic FOIL method: Split into tens and ones:\n" +
                        "$a * $b = (10 + ${a - 10})(10 + ${b - 10})\n" +
                        "= 100 + 10 * (${a - 10} + ${b - 10}) + (${a - 10} * ${b - 10})\n" +
                        "= 100 + 10 * ${a + b - 20} + ${(a-10)*(b-10)} = $mathCorrectAnswer."
            }
            else -> { // approximations
                val rate = if (level > 8) 0.04f else 0.05f
                val power = if (level > 8) 5 else 4
                val pctStr = (rate * 100).roundToInt()
                mathQuestion.value = "Approx 1.0${pctStr}^$power"
                mathCorrectAnswer = (1f + power * rate).toString() // binomial approx
                mathDetailedSolution.value = "To approximate (1 + x)^n for small x:\n" +
                        "Use Binomial Approximation: (1 + x)^n ≈ 1 + n*x\n" +
                        "Here x = 0.0${pctStr} and n = $power.\n" +
                        "1.0${pctStr}^$power ≈ 1 + $power * 0.0${pctStr} = 1 + ${power * rate} = $mathCorrectAnswer."
            }
        }
        
        // Start countdown timer for math
        viewModelScope.launch {
            while (mathTimeLeft.value > 0 && isMathActive.value && mathFeedback.value.isEmpty()) {
                delay(1000)
                if (mathFeedback.value.isEmpty()) {
                    mathTimeLeft.value -= 1
                }
            }
            if (mathTimeLeft.value == 0 && mathFeedback.value.isEmpty()) {
                submitMathAnswer("") // Auto-submit empty if time runs out
            }
        }
    }

    fun submitMathAnswer(answer: String) {
        if (mathFeedback.value.isNotEmpty()) return
        
        val isCorrect = answer.trim() == mathCorrectAnswer
        if (isCorrect) {
            mathStreak.value += 1
            mathDrillCount.value += 1
            mathFeedback.value = "Correct! +15 XP"
            viewModelScope.launch {
                repository.recordActivityPerformance("Mental Speed", true)
            }
        } else {
            mathFeedback.value = "Incorrect. Answer was $mathCorrectAnswer."
            mathStreak.value = 0
            viewModelScope.launch {
                repository.recordActivityPerformance("Mental Speed", false)
                repository.logMistake(
                    "Mental Speed", 
                    "Arithmetic", 
                    mathQuestion.value, 
                    answer.ifEmpty { "TIMEOUT" }, 
                    mathCorrectAnswer, 
                    mathDetailedSolution.value
                )
            }
        }
    }

    fun nextMathDrill() {
        if (mathDrillCount.value >= 5) {
            isMathActive.value = false
            navigateTo(QuantScreen.Dashboard)
        } else {
            generateMathQuestion()
        }
    }

    // --- QUANT SPEED ROUND IMPLEMENTATION ---
    fun startSpeedRound() {
        speedRoundScore.value = 0
        speedRoundTimer.value = 60
        isSpeedRoundActive.value = true
        speedFeedback.value = ""
        generateSpeedQuestion()
        
        // Timer countdown
        viewModelScope.launch {
            while (speedRoundTimer.value > 0 && isSpeedRoundActive.value) {
                delay(1000)
                speedRoundTimer.value -= 1
            }
            if (speedRoundTimer.value == 0) {
                isSpeedRoundActive.value = false
                repository.addXp(speedRoundScore.value * 20) // Bonus XP for speed round
            }
        }
    }

    private fun generateSpeedQuestion() {
        speedFeedback.value = ""
        val category = Random.nextInt(6)
        when (category) {
            0 -> { // Expected value
                speedQuestion.value = "Expected value of rolling a fair 6-sided die?"
                speedCorrectAnswer = "3.5"
                speedOptions.value = listOf("3.0", "3.5", "4.0", "4.5").shuffled()
                speedDetailedSolution.value = "A fair 6-sided die has outcomes 1, 2, 3, 4, 5, 6 with equal probability 1/6.\n" +
                        "EV = (1+2+3+4+5+6)/6 = 21/6 = 3.5."
            }
            1 -> { // Option payoffs
                speedQuestion.value = "Payoff of a Call option with Strike = 100 when Stock Spot = 108?"
                speedCorrectAnswer = "8"
                speedOptions.value = listOf("0", "8", "-8", "108").shuffled()
                speedDetailedSolution.value = "Payoff of a long Call option is Max(Spot - Strike, 0).\n" +
                        "Here Spot = 108, Strike = 100.\n" +
                        "Payoff = Max(108 - 100, 0) = 8."
            }
            2 -> { // Probability
                speedQuestion.value = "Probability of getting at least one Head in 3 fair coin tosses?"
                speedCorrectAnswer = "7/8"
                speedOptions.value = listOf("1/8", "1/2", "3/4", "7/8").shuffled()
                speedDetailedSolution.value = "Probability of at least 1 Head in 3 coin tosses is 1 minus the probability of getting all Tails (no Heads).\n" +
                        "- P(All Tails) = (1/2)^3 = 1/8.\n" +
                        "- P(At least 1 Head) = 1 - 1/8 = 7/8."
            }
            3 -> { // Variance
                speedQuestion.value = "What is the variance of a constant value C?"
                speedCorrectAnswer = "0"
                speedOptions.value = listOf("0", "1", "C", "C^2").shuffled()
                speedDetailedSolution.value = "The variance measures deviation from the mean. Since a constant C never deviates from its mean, its variance is exactly 0."
            }
            4 -> { // Correlation
                speedQuestion.value = "What is the correlation of a variable X with -2X?"
                speedCorrectAnswer = "-1.0"
                speedOptions.value = listOf("-1.0", "0.0", "1.0", "-2.0").shuffled()
                speedDetailedSolution.value = "Correlation measures linear relationship. Since -2X is a perfect negative linear function of X, the correlation is exactly -1.0."
            }
            else -> { // Bayes
                speedQuestion.value = "P(A)=0.5, P(B)=0.2, P(B|A)=0.1. What is posterior P(A|B)?"
                speedCorrectAnswer = "0.25"
                speedOptions.value = listOf("0.10", "0.25", "0.50", "0.75").shuffled()
                speedDetailedSolution.value = "Bayes' Theorem: P(A|B) = P(B|A)*P(A) / P(B).\n" +
                        "- P(B|A) = 0.1\n" +
                        "- P(A) = 0.5\n" +
                        "- P(B) = 0.2\n" +
                        "- P(A|B) = (0.1 * 0.5) / 0.2 = 0.05 / 0.2 = 0.25."
            }
        }
    }

    fun submitSpeedAnswer(selectedOption: String) {
        if (speedFeedback.value.isNotEmpty()) return
        
        val isCorrect = selectedOption == speedCorrectAnswer
        if (isCorrect) {
            speedRoundScore.value += 1
            speedFeedback.value = "Correct! +10 XP"
            viewModelScope.launch {
                repository.recordActivityPerformance("Probability", true, xpEarned = 10)
            }
        } else {
            speedFeedback.value = "Incorrect. Answer was $speedCorrectAnswer"
            viewModelScope.launch {
                repository.recordActivityPerformance("Probability", false, xpEarned = 2)
                repository.logMistake(
                    "Probability", 
                    "Math Speed Round", 
                    speedQuestion.value, 
                    selectedOption, 
                    speedCorrectAnswer, 
                    speedDetailedSolution.value
                )
            }
        }
        
        viewModelScope.launch {
            delay(1200)
            if (isSpeedRoundActive.value) {
                generateSpeedQuestion()
            }
        }
    }

    // --- MARKET PATTERN GAME IMPLEMENTATION ---
    fun startMarketPatternGame() {
        isMarketActive.value = true
        generateMarketChart()
    }

    private fun generateMarketChart() {
        marketSelectedOption.value = null
        marketFeedback.value = ""
        marketChartVisible.value = true
        
        // Randomly pick chart type
        val patternIndex = Random.nextInt(5)
        marketPatternType = when (patternIndex) {
            0 -> "Trend Upward"
            1 -> "Mean Reverting"
            2 -> "Random Walk"
            3 -> "Volatility Spike"
            else -> "Jump Diffusion"
        }
        
        val points = mutableListOf<Float>()
        var currentPrice = 100f
        points.add(currentPrice)
        
        when (marketPatternType) {
            "Trend Upward" -> {
                for (i in 1..40) {
                    currentPrice += 1.5f + Random.nextFloat() * 2f - 0.5f
                    points.add(currentPrice)
                }
                marketDetailedSolution.value = "Trend Upward Pattern: Characterized by a steady positive drift / upward slope.\n" +
                        "In mathematical trading, this exhibits strong positive momentum (or positive alpha). Traders often use trend-following indicators or moving averages to capture these regimes."
            }
            "Mean Reverting" -> {
                val targetMean = 100f
                val speed = 0.25f
                for (i in 1..40) {
                    currentPrice += speed * (targetMean - currentPrice) + (Random.nextFloat() * 6f - 3f)
                    points.add(currentPrice)
                }
                marketDetailedSolution.value = "Mean Reverting Pattern: Characterized by prices oscillating around a stable long-term mean price of 100.\n" +
                        "In trading, deviation triggers trades in the opposite direction. Mathematically modeled using the Ornstein-Uhlenbeck stochastic process."
            }
            "Random Walk" -> {
                for (i in 1..40) {
                    currentPrice += (Random.nextFloat() * 4f - 2f)
                    points.add(currentPrice)
                }
                marketDetailedSolution.value = "Random Walk Pattern: Characterized by purely random independent price increments.\n" +
                        "Past movements do not predict future movements, demonstrating the Weak Form of the Efficient Market Hypothesis (EMH). Best model is a standard Brownian Motion."
            }
            "Volatility Spike" -> {
                for (i in 1..40) {
                    val vol = if (i > 25) 12f else 2f
                    currentPrice += (Random.nextFloat() * vol - vol / 2f)
                    points.add(currentPrice)
                }
                marketDetailedSolution.value = "Volatility Spike Pattern: Characterized by sudden, massive expansion in price variance and standard deviation without a clear directional trend.\n" +
                        "This indicates a massive surge in market uncertainty or options implied volatility, modeled using GARCH or stochastic volatility models."
            }
            "Jump Diffusion" -> {
                for (i in 1..40) {
                    val jump = if (i == 20) -25f else 0f
                    currentPrice += (Random.nextFloat() * 3f - 1.5f) + jump
                    points.add(currentPrice)
                }
                marketDetailedSolution.value = "Jump Diffusion Pattern: Characterized by steady continuous price changes mixed with sudden, sharp, discontinuous price shocks (jumps) at step 20.\n" +
                        "These events model extreme tail risk (e.g., earnings releases or black swan events) using Merton's Jump Diffusion model."
            }
        }
        marketChartPoints.value = points
        
        // Hide chart after 3 seconds
        viewModelScope.launch {
            delay(3000)
            marketChartVisible.value = false
        }
    }

    fun submitMarketPattern(option: String) {
        if (marketSelectedOption.value != null) return
        marketSelectedOption.value = option
        
        val isCorrect = option == marketPatternType
        if (isCorrect) {
            marketFeedback.value = "Perfect prediction! Your intuition is spot on. +20 XP"
            viewModelScope.launch {
                repository.recordActivityPerformance("Market Intuition", true)
            }
        } else {
            marketFeedback.value = "Incorrect. The chart represents a $marketPatternType pattern."
            viewModelScope.launch {
                repository.recordActivityPerformance("Market Intuition", false)
                repository.logMistake(
                    "Market Intuition", 
                    "Market Microstructure", 
                    "Visual chart pattern identification ($marketPatternType)", 
                    option, 
                    marketPatternType, 
                    marketDetailedSolution.value
                )
            }
        }
    }

    fun nextMarketRound() {
        generateMarketChart()
    }

    // --- OPTION INTUITION GAME IMPLEMENTATION ---
    fun startOptionIntuitionGame() {
        isOptionActive.value = true
        generateOptionPayoff()
    }

    private fun generateOptionPayoff() {
        optionSelectedOption.value = null
        optionFeedback.value = ""
        
        val strategies = listOf("Call Payoff", "Put Payoff", "Straddle Payoff", "Butterfly Spread", "Iron Condor", "Covered Call")
        optionCorrectStrategy = strategies.random()
        
        val points = mutableListOf<Pair<Float, Float>>()
        val strike = 50f
        
        for (x in 20..80) {
            val fx = x.toFloat()
            val y = when (optionCorrectStrategy) {
                "Call Payoff" -> {
                    val payoff = (fx - strike).coerceAtLeast(0f) - 5f // Strike 50, premium 5
                    optionDetailedSolution.value = "Call Payoff: Payoff of a long Call option with strike 50 and premium 5.\n" +
                            "- Below 50: The option is out-of-the-money, loss is flat and capped at the premium paid (-5).\n" +
                            "- Above 50: The option is in-the-money and grows linearly with the stock spot price. Break-even point is 55 (Strike + Premium)."
                    payoff
                }
                "Put Payoff" -> {
                    val payoff = (strike - fx).coerceAtLeast(0f) - 5f // Strike 50, premium 5
                    optionDetailedSolution.value = "Put Payoff: Payoff of a long Put option with strike 50 and premium 5.\n" +
                            "- Above 50: The option is out-of-the-money, loss is flat and capped at the premium paid (-5).\n" +
                            "- Below 50: The option is in-the-money and grows linearly as the stock falls. Break-even is 45 (Strike - Premium)."
                    payoff
                }
                "Straddle Payoff" -> {
                    val payoff = (fx - strike).coerceAtLeast(0f) + (strike - fx).coerceAtLeast(0f) - 8f // Premium 8
                    optionDetailedSolution.value = "Straddle Payoff: Long Straddle is Long 1 Call + Long 1 Put at same strike (50).\n" +
                            "This strategy forms a sharp V-shape.\n" +
                            "- Peak loss (-8) occurs if the stock settles exactly at 50.\n" +
                            "- Large movements in either direction generate linear profits. Useful for high volatility regimes."
                    payoff
                }
                "Butterfly Spread" -> {
                    // Long 40 call, short two 50 calls, long 60 call
                    val c40 = (fx - 40f).coerceAtLeast(0f)
                    val c50 = (fx - 50f).coerceAtLeast(0f)
                    val c60 = (fx - 60f).coerceAtLeast(0f)
                    val payoff = c40 - 2 * c50 + c60
                    optionDetailedSolution.value = "Butterfly Spread: Created by Long 1 Low Call (40), Long 1 High Call (60), and Short 2 Mid Calls (50).\n" +
                            "This forms a symmetric triangle pointing up.\n" +
                            "- Maximum profit is at the mid strike (50).\n" +
                            "- Limited, capped loss outside the 40-60 range. Great for low volatility expectations."
                    payoff * 2f - 3f // Premium adjusted scaling
                }
                "Iron Condor" -> {
                    optionDetailedSolution.value = "Iron Condor: A non-directional credit spread created by selling out-of-the-money calls and puts.\n" +
                            "This forms a mesa/flat-topped trapezoid.\n" +
                            "- Maximum profit (flat top) occurs if the stock stays inside the short strikes (45 to 55).\n" +
                            "- Capped losses on extreme upward/downward moves. Excellent for range-bound stagnant markets."
                    // Flat top mesa
                    if (fx < 35f) {
                        -10f
                    } else if (fx < 45f) {
                        (fx - 35f) * 2f - 10f
                    } else if (fx < 55f) {
                        10f
                    } else if (fx < 65f) {
                        10f - (fx - 55f) * 2f
                    } else {
                        -10f
                    }
                }
                else -> { // Covered Call
                    val stockProfit = fx - strike
                    val callShortValue = -(fx - strike).coerceAtLeast(0f)
                    optionDetailedSolution.value = "Covered Call: Created by owning the underlying Stock and selling an out-of-the-money Call option (strike 50).\n" +
                            "This forms a flat-capped line.\n" +
                            "- Above strike 50: Upside is capped. Selling the call generates premium yield which increases baseline profit.\n" +
                            "- Below strike 50: Same downside risk as stock ownership, buffered slightly by the call premium."
                    stockProfit + callShortValue + 4f // stock plus short call premium
                }
            }
            points.add(Pair(fx, y))
        }
        optionPayoffPoints.value = points
    }

    fun submitOptionStrategy(strategy: String) {
        if (optionSelectedOption.value != null) return
        optionSelectedOption.value = strategy
        
        val isCorrect = strategy == optionCorrectStrategy
        if (isCorrect) {
            optionFeedback.value = "Splendid! Option Greek intuition perfectly applied. +20 XP"
            viewModelScope.launch {
                repository.recordActivityPerformance("Risk Thinking", true)
            }
        } else {
            optionFeedback.value = "Incorrect. This represents a $optionCorrectStrategy strategy diagram."
            viewModelScope.launch {
                repository.recordActivityPerformance("Risk Thinking", false)
                repository.logMistake(
                    "Risk Thinking", 
                    "Derivatives", 
                    "Identifying payoff diagrams ($optionCorrectStrategy)", 
                    strategy, 
                    optionCorrectStrategy, 
                    optionDetailedSolution.value
                )
            }
        }
    }

    fun nextOptionRound() {
        generateOptionPayoff()
    }

    // --- PROBABILITY DUNGEON RPG IMPLEMENTATION ---
    fun startProbabilityDungeon() {
        isDungeonActive.value = true
        dungeonLevel.value = 1
        dungeonMonsterHp.value = 100
        dungeonPlayerHp.value = 100
        generateDungeonPuzzle()
    }

    private fun generateDungeonPuzzle() {
        dungeonFeedback.value = ""
        val monsters = listOf("Bayesian Dragon", "Martingale Troll", "Markowitz Golem", "Scholes Basilisk")
        dungeonMonsterName.value = monsters.random()
        
        val r = Random.nextInt(4)
        when (r) {
            0 -> {
                dungeonQuestion.value = "You encounter a treasure chest. The chest is locked. It opens with P = 0.4. What is the expected number of attempts needed to open it?"
                dungeonCorrectAnswer = "2.5"
                dungeonOptions.value = listOf("1.5", "2.0", "2.5", "4.0").shuffled()
                dungeonDetailedSolution.value = "Geometric Expected Value: The number of trials X until the first success in independent Bernoulli trials with probability P is a Geometric Distribution.\n" +
                        "The expected value E[X] = 1/P.\n" +
                        "Here P = 0.4, so E[X] = 1 / 0.4 = 2.5 attempts."
            }
            1 -> {
                dungeonQuestion.value = "A monster drops a rare sword with P = 0.05. If you fight 20 monsters, what is the probability of getting AT LEAST 1 sword? (Approximate)"
                dungeonCorrectAnswer = "64%"
                dungeonOptions.value = listOf("37%", "50%", "64%", "100%").shuffled()
                dungeonDetailedSolution.value = "Complementary Probability:\n" +
                        "1. Find the probability of getting ZERO swords in 20 trials. P(no sword in 1 fight) = 1 - 0.05 = 0.95.\n" +
                        "2. For 20 independent fights, P(0 swords) = (0.95)^20 ≈ 0.358 (or 35.8%).\n" +
                        "3. Subtract from 1: P(At least 1 sword) = 1 - 0.358 = 0.642 or approx 64%."
            }
            2 -> {
                dungeonQuestion.value = "A magic well has P = 0.6 of giving a health potion (+20 HP) and P = 0.4 of taking damage (-10 HP). What is the expected reward of drinking from it?"
                dungeonCorrectAnswer = "+8 HP"
                dungeonOptions.value = listOf("+5 HP", "+8 HP", "+12 HP", "+14 HP").shuffled()
                dungeonDetailedSolution.value = "Expected Value (EV) = Sum of (Probability * Outcome).\n" +
                        "EV = (0.6 * +20 HP) + (0.4 * -10 HP) = 12 - 4 = +8 HP."
            }
            else -> {
                dungeonQuestion.value = "Bayes chest: A test for dungeon poison is 99% accurate. 1% of chests are actually poisoned. If a chest tests positive, what is P(poisoned)?"
                dungeonCorrectAnswer = "50%"
                dungeonOptions.value = listOf("1%", "50%", "90%", "99%").shuffled()
                dungeonDetailedSolution.value = "Bayes' Theorem:\n" +
                        "P(Poisoned | Positive) = P(Positive | Poisoned) * P(Poisoned) / P(Positive)\n" +
                        "- P(Positive | Poisoned) = 0.99\n" +
                        "- P(Poisoned) = 0.01\n" +
                        "- P(Positive | Normal) = 0.01 (100% - 99% false alarm)\n" +
                        "- P(Positive) = (0.99 * 0.01) + (0.01 * 0.99) = 0.0198\n" +
                        "- P(Poisoned | Positive) = 0.0099 / 0.0198 = 0.50 (exactly 50%)."
            }
        }
    }

    fun submitDungeonAnswer(selected: String) {
        if (dungeonFeedback.value.isNotEmpty()) return
        
        val isCorrect = selected == dungeonCorrectAnswer
        if (isCorrect) {
            dungeonMonsterHp.value = (dungeonMonsterHp.value - 50).coerceAtLeast(0)
            dungeonFeedback.value = "CORRECT! You cast Expectation Spark and deal 50 damage to the ${dungeonMonsterName.value}!"
            viewModelScope.launch {
                repository.recordActivityPerformance("Mathematical Reasoning", true)
            }
        } else {
            dungeonPlayerHp.value = (dungeonPlayerHp.value - 25).coerceAtLeast(0)
            dungeonFeedback.value = "INCORRECT! The ${dungeonMonsterName.value} counter-attacks and deals 25 damage to you. Answer was $dungeonCorrectAnswer."
            viewModelScope.launch {
                repository.recordActivityPerformance("Mathematical Reasoning", false)
                repository.logMistake(
                    "Mathematical Reasoning", 
                    "Probability Dungeon", 
                    dungeonQuestion.value, 
                    selected, 
                    dungeonCorrectAnswer, 
                    dungeonDetailedSolution.value
                )
            }
        }
        
        if (dungeonMonsterHp.value <= 0) {
            viewModelScope.launch {
                repository.addXp(40)
            }
        }
    }

    fun advanceDungeon() {
        if (dungeonMonsterHp.value <= 0) {
            dungeonLevel.value += 1
            if (dungeonLevel.value > 3) {
                isDungeonActive.value = false
                navigateTo(QuantScreen.Dashboard)
            } else {
                dungeonMonsterHp.value = 100
                generateDungeonPuzzle()
            }
        } else if (dungeonPlayerHp.value <= 0) {
            isDungeonActive.value = false
            navigateTo(QuantScreen.Dashboard)
        } else {
            generateDungeonPuzzle()
        }
        dungeonFeedback.value = ""
    }

    // --- AI QUANT COACH ---
    fun fetchAI_CoachFeedback() {
        viewModelScope.launch(Dispatchers.IO) {
            _isCoachLoading.value = true
            
            // Collect mistakes and stats
            val mistakes = repository.getRecentMistakes()
            val profile = userProfile.value
            
            val promptBuilder = StringBuilder()
            promptBuilder.append("User Level: ${profile.level}, Title: ${profile.title}, Streak: ${profile.streak}\n")
            promptBuilder.append("Math DNA: Speed ${profile.speedScore.roundToInt()}, Probability ${profile.probabilityScore.roundToInt()}, ")
            promptBuilder.append("Statistics ${profile.statisticsScore.roundToInt()}, Coding ${profile.codingScore.roundToInt()}, ")
            promptBuilder.append("Market Intuition ${profile.marketIntuitionScore.roundToInt()}, Reasoning ${profile.mathReasoningScore.roundToInt()}, ")
            promptBuilder.append("Risk ${profile.riskThinkingScore.roundToInt()}\n")
            
            if (mistakes.isEmpty()) {
                promptBuilder.append("Mistakes history: No recorded mistakes. Doing great!\n")
            } else {
                promptBuilder.append("Mistakes history:\n")
                mistakes.forEachIndexed { index, mistake ->
                    promptBuilder.append("${index + 1}. Topic: ${mistake.topic} (${mistake.subTopic}) - Question: ${mistake.question} (user answered ${mistake.userAnswer}, correct was ${mistake.correctAnswer})\n")
                }
            }
            
            val feedback = GeminiApiClient.getCoachFeedback(promptBuilder.toString())
            _coachFeedback.value = feedback
            _isCoachLoading.value = false
        }
    }

    fun clearAllMistakes() {
        viewModelScope.launch {
            repository.clearMistakes()
            fetchAI_CoachFeedback()
        }
    }

    // Start timed mistake reattempt
    fun startReattempt(mistake: MistakeLog) {
        currentReattemptMistake.value = mistake
        reattemptUserAnswer.value = ""
        reattemptFeedback.value = ""
        reattemptTimeLeft.value = 15 // 15 seconds timed limit
        isReattemptActive.value = true
        
        viewModelScope.launch {
            while (reattemptTimeLeft.value > 0 && isReattemptActive.value && reattemptFeedback.value.isEmpty()) {
                delay(1000)
                if (reattemptFeedback.value.isEmpty()) {
                    reattemptTimeLeft.value -= 1
                }
            }
            if (reattemptTimeLeft.value == 0 && reattemptFeedback.value.isEmpty()) {
                submitReattemptAnswer("") // timeout
            }
        }
    }

    // Submit mistake reattempt
    fun submitReattemptAnswer(answer: String) {
        val mistake = currentReattemptMistake.value ?: return
        if (reattemptFeedback.value.isNotEmpty()) return
        
        val isCorrect = answer.trim().lowercase() == mistake.correctAnswer.trim().lowercase()
        if (isCorrect) {
            reattemptFeedback.value = "CORRECT! Mistake conquered! +20 XP"
            viewModelScope.launch {
                repository.deleteMistake(mistake.id)
                repository.addXp(20)
            }
        } else {
            reattemptFeedback.value = "INCORRECT. Answer was ${mistake.correctAnswer}. Try again!"
        }
    }

    fun closeReattempt() {
        isReattemptActive.value = false
        currentReattemptMistake.value = null
    }

    // --- CUSTOM DRILL IMPLEMENTATION ---
    fun startCustomDrill() {
        customDrillScore.value = 0
        customDrillTimer.value = customDuration.value
        isCustomDrillActive.value = true
        generateCustomDrillQuestion()

        viewModelScope.launch {
            while (customDrillTimer.value > 0 && isCustomDrillActive.value) {
                delay(1000)
                customDrillTimer.value -= 1
            }
            if (customDrillTimer.value == 0) {
                isCustomDrillActive.value = false
            }
        }
    }

    private fun generateCustomDrillQuestion() {
        val ops = mutableListOf<String>()
        if (customAddEnabled.value) ops.add("+")
        if (customSubEnabled.value) ops.add("-")
        if (customMulEnabled.value) ops.add("*")
        if (customDivEnabled.value) ops.add("/")

        if (ops.isEmpty()) {
            customDrillQuestion.value = "Enable at least one operation!"
            customDrillAnswer = ""
            return
        }

        val op = ops.random()
        when (op) {
            "+" -> {
                val a = kotlin.random.Random.nextInt(customAddMin.value, customAddMax.value + 1)
                val b = kotlin.random.Random.nextInt(customAddMin.value, customAddMax.value + 1)
                customDrillQuestion.value = "$a + $b"
                customDrillAnswer = (a + b).toString()
            }
            "-" -> {
                val a = kotlin.random.Random.nextInt(customSubMin.value, customSubMax.value + 1)
                val b = kotlin.random.Random.nextInt(customSubMin.value, customSubMax.value + 1)
                customDrillQuestion.value = "$a - $b"
                customDrillAnswer = (a - b).toString()
            }
            "*" -> {
                val a = kotlin.random.Random.nextInt(customMulMin.value, customMulMax.value + 1)
                val b = kotlin.random.Random.nextInt(customMulMin2.value, customMulMax2.value + 1)
                if (kotlin.random.Random.nextBoolean()) {
                    customDrillQuestion.value = "$a × $b"
                } else {
                    customDrillQuestion.value = "$b × $a"
                }
                customDrillAnswer = (a * b).toString()
            }
            "/" -> {
                val b = kotlin.random.Random.nextInt(customDivMin.value, customDivMax.value + 1)
                val multiplier = kotlin.random.Random.nextInt(customDivMin2.value, customDivMax2.value + 1)
                val a = b * multiplier
                customDrillQuestion.value = "$a ÷ $b"
                customDrillAnswer = multiplier.toString()
            }
        }
    }

    fun submitCustomDrillAnswer(answer: String) {
        if (!isCustomDrillActive.value || customDrillAnswer.isEmpty()) return
        
        val isCorrect = answer.trim() == customDrillAnswer
        if (isCorrect) {
            customDrillScore.value += 1
            generateCustomDrillQuestion()
        }
    }
}

// Simple supporting classes
data class Achievement(
    val name: String,
    val description: String,
    val icon: String
)
