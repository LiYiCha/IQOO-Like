@echo off
setlocal enabledelayedexpansion

cd /d "%~dp0"

set "NO_PAUSE=0"
if /i "%~1"=="--no-pause" set "NO_PAUSE=1"

set "GRADLEW=%~dp0gradlew.bat"
set "APK_SRC=%~dp0app\build\outputs\apk\release\app-release.apk"
set "APK_DST=%~dp0app-release.apk"

if not exist "%GRADLEW%" (
    echo [ERROR] gradlew.bat not found in: %~dp0
    goto :fail
)

if not exist "%~dp0keystore.properties" (
    echo [WARN] keystore.properties not found; Gradle will fall back to debug signing.
)

echo [INFO] Building release APK...
call "%GRADLEW%" assembleRelease --stacktrace
if errorlevel 1 (
    echo [ERROR] assembleRelease failed.
    goto :fail
)

if not exist "%APK_SRC%" (
    echo [ERROR] Output APK not found: %APK_SRC%
    goto :fail
)

echo [INFO] Moving APK to project root...
move /y "%APK_SRC%" "%APK_DST%" >nul
if errorlevel 1 (
    echo [ERROR] Failed to move APK to: %APK_DST%
    goto :fail
)

for %%F in ("%APK_DST%") do set "APK_SIZE=%%~zF"
echo.
echo [SUCCESS] Release APK ready:
echo   %APK_DST% (%APK_SIZE% bytes)
echo.

if "%NO_PAUSE%"=="0" pause
exit /b 0

:fail
echo.
if "%NO_PAUSE%"=="0" pause
exit /b 1
