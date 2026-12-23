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


## Production release signing for Myket

Debug APKs are for testing only. They are **not suitable for Myket submission**. The repository now has a separate GitHub Actions job that builds a production-signed release APK when signing is configured.

Create one Android upload/release keystore on a trusted computer and keep a secure offline backup. Never commit the keystore or passwords to this repository. Add these values in **GitHub → Settings → Secrets and variables → Actions → Secrets**:

- `ANDROID_KEYSTORE_BASE64`: the keystore file encoded as a single Base64 string.
- `ANDROID_KEYSTORE_PASSWORD`: keystore password.
- `ANDROID_KEY_ALIAS`: key alias.
- `ANDROID_KEY_PASSWORD`: key password.

Then add this repository Actions variable under **Settings → Secrets and variables → Actions → Variables**:

- `RELEASE_SIGNING_READY` = `true`

The release job restores the keystore only in the temporary GitHub Actions runner, builds `app-release.apk`, and uploads it as the `ST-Trader-release-apk` artifact. A version tag such as `v0.4.0` also publishes that signed APK as a GitHub Release. Do not lose the keystore: future updates must be signed with the same key or Android/Myket may reject them as updates.

The keystore is deliberately not generated or stored by the workflow. The app's signing key belongs to the publisher and must remain private.

## Supabase account setup

The Android app supports:
- Email + password sign-up and sign-in.
- Guest Mode without a cloud account (guest access is not cloud-synced).
- No phone-number or SMS authentication; no SMS provider or SMS fees are required.

The repository intentionally contains no Supabase project credentials. To enable cloud authentication:

1. Create a Supabase project in the Supabase Dashboard.
2. Open **SQL Editor** and run `supabase/migrations/0001_profiles.sql`.
3. In **Authentication → Providers**, enable Email. Phone authentication is not used by this app.
4. Copy the project URL and the **publishable** key from the project's Connect/API settings. Never use a `service_role` or secret key in the Android app.
5. In GitHub, open **Settings → Secrets and variables → Actions → Variables** and add:
   - `SUPABASE_URL`
   - `SUPABASE_PUBLISHABLE_KEY`

The GitHub Actions workflow passes these values into Gradle at build time. They are compiled into the mobile app; the publishable key is intended for client applications and must be protected by RLS policies. The SQL migration enables RLS and limits profile access to the matching authenticated user.

Without these project variables, the app still builds and Guest Mode works, but cloud sign-in buttons stay disabled and the app explains that Supabase is not configured.

For local Gradle builds, set `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` as environment variables or Gradle project properties.

## Remaining release-readiness work

1. Connect a licensed/appropriate live market-data provider and show source, timestamp, connection state and stale-data warnings. Until then, all market prices and chart candles are Demo data.
2. Expand the position-size calculator for instrument precision, contract size, pip value, fees, slippage and leverage; clearly label unsupported contract types.
3. Add automated unit/UI tests, accessibility checks, crash handling and final device testing.
4. Complete privacy-policy and store-listing materials, then verify the signed release APK and Myket requirements before submission.

## Important

ST Trader is a decision-support and calculation tool. It does not execute trades or guarantee results. Demo market values must never be treated as live prices. Position sizing must be checked against each instrument's contract specifications before real-world use.
