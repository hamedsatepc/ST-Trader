# ST Trader

A native Android trading companion built with Kotlin and Jetpack Compose.

## Current milestone

- Light, iOS-inspired visual language: white surfaces, soft gray canvas, navy typography, emerald accents.
- Welcome screen shown on each fresh app launch with the footer **Created by Hamed Sate**.
- Immersive full-screen experience. Android system bars can temporarily appear with an edge swipe, preserving system gestures.
- App-level Back control on every main screen, Android system Back handling, and exit confirmation.
- Motion system: logo entrance, animated welcome transition, screen transitions, and spring-based navigation feedback.
- No AI module.
- Demo market sections include crypto, forex, stocks and commodities; values are placeholders, not live prices.
- Risk-based position-size calculator (basic linear-price model).
- Instrument detail screens with candlestick charts, selectable demo history windows, EMA 9/21, RSI 14 and MACD calculations.
- Market rows on the dashboard and markets screen open their matching instrument detail.

## Stack

- Kotlin
- Jetpack Compose + Material 3
- Android Gradle Plugin 9.4.0
- Gradle 9.6.0
- Compose BOM 2026.09.00
- Minimum Android API 26
- Java 17

## Open and build

Open this folder in Android Studio. Install Android SDK Platform 37 and use JDK 17 or newer. The first Gradle sync requires internet access to download Android and Compose dependencies.

The Linux `gradlew` launcher downloads the official Gradle 9.6.0 binary distribution on first use and validates its published SHA-256 checksum. You do not need to install Gradle system-wide. It requires `curl`, `unzip`, and `sha256sum`.

Make the launcher executable once, then build:

```bash
chmod +x gradlew
./gradlew --version
./gradlew :app:assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Next milestones

1. Integrate verified live market-data providers, with timestamps and stale-data handling.
2. Add interactive candlestick charts and RSI, MACD, EMA and SMA calculations.
3. Add a Room-backed trade journal.
4. Expand risk calculations for instrument precision, contract size, pip value, fees, slippage and leverage.
5. Add notifications, preferences, accessibility checks, tests and release signing.

## Important

ST Trader is a decision-support and calculation tool. It does not execute trades or guarantee results. Demo market values must never be treated as live prices. Position sizing must be checked against each instrument's contract specifications before real-world use.
