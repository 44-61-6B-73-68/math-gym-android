# Math Gym: Gamified Quantitative Finance Training

Math Gym is a feature-rich, interactive Android application designed for quantitative finance aspirants, traders, and software engineers. Built entirely with Kotlin and Jetpack Compose, it features games and drills to build speed and intuition for quant interviews, mental arithmetic, derivative pricing, and statistical analysis.

## Key Features

1. **Mental Math Gym**
   - High-pressure, speed-based math drills.
   - Tests percentages, logarithms (base-2 and base-10), nearest-integer square roots, expected value calculations, powers of 2/3, and product approximations.
   - Implements dynamic time limits that automatically scale down (giving you less time) as your player level and win streaks increase.

2. **Math Speed Round**
   - Rapid-fire 60-second multiple-choice arithmetic game.
   - Compete against the clock to score points and build raw calculation speed under strict time pressure.

3. **Market Pattern Simulator**
   - Interactive financial time-series chart generator.
   - Learn to recognize market regimes and random processes visually.
   - Identify models including:
     - Trend Upward / Downward
     - Mean Reverting (Ornstein-Uhlenbeck style)
     - Random Walk (Geometric Brownian Motion)
     - Volatility Spikes
     - Jump Diffusion processes

4. **Option Intuition Game**
   - Visual option payoff diagram matcher.
   - Learn to map payoff charts with their respective derivatives strategies:
     - Plain Vanilla Calls & Puts
     - Straddle Payoffs
     - Butterfly Spreads
     - Iron Condor Spreads
     - Covered Calls

5. **Probability Dungeon (RPG)**
   - Battle quantitative finance monsters (like the Bayesian Dragon!) in a gamified RPG.
   - Attack and defend by solving probability questions, conditional probabilities, permutations, and combinatorics.

6. **Custom Arithmetic Drill (Zetamac Style)**
   - Fully customizable mental math playground.
   - Choose active operators (+, -, *, /), define min/max bounds for digits/operands, and set custom round durations.

7. **Mistakes Ledger & Re-evaluation Gym**
   - Automatically tracks every calculation error.
   - Go to your personal mistakes ledger to review details and re-attempt missed questions under a strict re-evaluation timer.

8. **AI Coach & Daily Math Hacks**
   - Integrated AI Coach that evaluates your profile statistics (Level, Streaks, Mistakes) to generate strategic, professional advice.
   - Get a daily mathematical shortcut (Daily Math Hack) every 24 hours to expand your mental math toolkit.

---

## Tech Stack & Architecture

- **UI Framework**: Modern declarative Jetpack Compose UI.
- **Architecture**: MVVM (Model-View-ViewModel) pattern using Kotlin StateFlows for reactive, unidirectional data flow.
- **Database**: Local persistence using Room Database to store profile statistics, daily progress milestones, and mistake history.
- **Networking**: Retrofit, OkHttp, and Moshi Serialization for secure API integrations.
- **Secrets Management**: Secrets Gradle Plugin for safe build-time key injection.

---

## Prerequisites

- **Android Studio** (Koala or newer recommended)
- **JDK 11+**
- An Android device or Emulator running Android 7.0+ (API level 24+)

---

## Setup & Running the Project

1. **Clone the repository**:
   ```bash
   git clone https://github.com/YOUR_USERNAME/math-gym.git
   cd math-gym
   ```
2. **Configure the API Key**:
   Math Gym utilizes the Gemini API to power the AI Coach feedback and generate Daily Math Hacks. To add your API key:
   - Create a file named `.env` in the root folder of the project.
   - Add your API key using the following format:
     ```env
     GEMINI_API_KEY=your_actual_api_key_here
     ```
   - *Note:* The Secrets Gradle Plugin will automatically read this `.env` file during the build process and inject `BuildConfig.GEMINI_API_KEY` into the app. Do not check `.env` into version control (it is already added to `.gitignore`).

3. **Open in Android Studio**:
   - Launch Android Studio, select **Open**, and select the project root directory.
   - Allow Gradle to sync and download all dependencies.

4. **Build and Run**:
   - Connect an emulator or physical Android device.
   - Click the **Run** button (green play icon) in the Android Studio toolbar.

---

## License

This project is licensed under the MIT License. See the `LICENSE` file for details.
