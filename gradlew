#!/usr/bin/env sh
# ST Trader Gradle bootstrap launcher.
# Downloads the pinned official Gradle distribution on first use and verifies SHA-256.
set -eu

GRADLE_VERSION="9.6.0"
GRADLE_SHA256="bbaeb2fef8710818cf0e261201dab964c572f92b942812df0c3620d62a529a01"
GRADLE_BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/st-trader-bootstrap"
GRADLE_DIR="$GRADLE_BASE/gradle-$GRADLE_VERSION"
GRADLE_ZIP="$GRADLE_BASE/gradle-$GRADLE_VERSION-bin.zip"

if [ ! -x "$GRADLE_DIR/bin/gradle" ]; then
    mkdir -p "$GRADLE_BASE"

    if [ ! -s "$GRADLE_ZIP" ]; then
        if ! command -v curl >/dev/null 2>&1; then
            echo "curl is required. Install it with: sudo apt install curl" >&2
            exit 1
        fi
        echo "Downloading official Gradle $GRADLE_VERSION (first run only)..."
        curl --fail --location --retry 3 --retry-delay 2 \
            "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" \
            --output "$GRADLE_ZIP"
    fi

    if ! printf '%s  %s\n' "$GRADLE_SHA256" "$GRADLE_ZIP" | sha256sum --check --status; then
        echo "Gradle ZIP checksum mismatch. Removing the invalid download." >&2
        rm -f "$GRADLE_ZIP"
        exit 1
    fi

    if ! command -v unzip >/dev/null 2>&1; then
        echo "unzip is required. Install it with: sudo apt install unzip" >&2
        exit 1
    fi

    unzip -q -o "$GRADLE_ZIP" -d "$GRADLE_BASE"
    rm -f "$GRADLE_ZIP"
fi

exec "$GRADLE_DIR/bin/gradle" "$@"
