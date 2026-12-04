#!/bin/sh
# Gradle wrapper bootstrap script for Humdam (ہمدم)
set -e
APP_HOME=$(cd "$(dirname "$0")" && pwd)
if command -v gradle >/dev/null 2>&1; then
    exec gradle --project-dir "$APP_HOME" "$@"
fi
if [ -f "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" ]; then
    exec java -Xmx2048m -jar "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" "$@"
fi
echo "Gradle wrapper JAR not present locally. Install Gradle 8.9 or open the project in Android Studio (which auto-provisions the wrapper), or build via GitHub Actions (.github/workflows/build-apk.yml)." >&2
exit 1
