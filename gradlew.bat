@echo off
setlocal
set DIRNAME=%~dp0
where gradle >nul 2>nul
if %errorlevel%==0 (
    gradle --project-dir "%DIRNAME%" %*
    exit /b %errorlevel%
)
if exist "%DIRNAME%gradle\wrapper\gradle-wrapper.jar" (
    java -Xmx2048m -jar "%DIRNAME%gradle\wrapper\gradle-wrapper.jar" %*
    exit /b %errorlevel%
)
echo Gradle wrapper JAR not present locally. Open in Android Studio or run via GitHub Actions (.github/workflows/build-apk.yml).
exit /b 1
