
@echo off
setlocal

REM Find ADB
set "ADB="

for /f "delims=" %%A in ('where adb 2^>nul') do (
    if not defined ADB set "ADB=%%A"
)

if not defined ADB (
    set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
)

if not exist "%ADB%" (
    echo ERROR: ADB not found.
    pause
    exit /b 1
)

REM Check for running emulator
"%ADB%" -e get-state >nul 2>&1

if errorlevel 1 (
    echo ERROR: Start an Android emulator first.
    pause
    exit /b 1
)

REM Check sample_images folder
if not exist "%~dp0sample_images\" (
    echo ERROR: sample_images folder not found.
    pause
    exit /b 1
)

REM Create destination folder
"%ADB%" -e shell mkdir -p /sdcard/Pictures/TripTrack

REM Copy supported images
set /a COPIED=0

for %%E in (jpg jpeg png webp) do (
    for %%F in ("%~dp0sample_images\*.%%E") do (
        if exist "%%~fF" (
            echo Copying %%~nxF

            "%ADB%" -e push "%%~fF" /sdcard/Pictures/TripTrack/

            if not errorlevel 1 (
                set /a COPIED+=1

                "%ADB%" -e shell am broadcast ^
                    -a android.intent.action.MEDIA_SCANNER_SCAN_FILE ^
                    -d "file:///sdcard/Pictures/TripTrack/%%~nxF"
            )
        )
    )
)

echo.
echo Finished copying images.
echo Successfully copied: %COPIED%
pause
