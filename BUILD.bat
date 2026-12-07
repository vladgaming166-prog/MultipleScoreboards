@echo off
setlocal EnableExtensions
cd /d "%~dp0"

echo ============================================
echo  MultipleScoreboards - Build
echo ============================================
echo.

where java >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java was not found on PATH.
    echo Install Java 25 or newer (required by Paper 26.1.2), then run BUILD.bat again.
    echo.
    pause
    exit /b 1
)

echo Detected Java:
java -version
echo.

if not exist "gradlew.bat" (
    echo ERROR: Gradle wrapper is missing (gradlew.bat).
    echo Restore the project files and try again.
    echo.
    pause
    exit /b 1
)

echo Building with Gradle...
call "gradlew.bat" --no-daemon build
if errorlevel 1 (
    echo.
    echo ============================================
    echo  BUILD FAILED
    echo ============================================
    echo Compilation did not succeed. Scroll up for the compiler errors.
    echo The console will stay open so you can read them.
    echo.
    pause
    exit /b 1
)

echo.
echo ============================================
echo  BUILD SUCCESS
echo ============================================
echo.
if exist "build\libs\" (
    echo Compiled JAR file(s):
    dir /b "build\libs\*.jar"
    echo.
    echo Folder: %cd%\build\libs
) else (
    echo WARNING: build\libs was not created.
)
echo.
pause
endlocal
exit /b 0
