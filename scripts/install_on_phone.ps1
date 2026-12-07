<#
.SYNOPSIS
  Installs the debug APK onto a USB-connected Android phone, tunnels localhost:8000
  over USB via `adb reverse` (for FastAPI Phase 2 AI Worksheets), and launches the app.
#>
$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
$Adb = "C:\Users\sachi\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$Apk = Join-Path $RepoRoot "android-app\app\build\outputs\apk\debug\app-debug.apk"
$PackageId = "org.jharkhand.palash.mtbmle.debug"
$Activity = "org.jharkhand.palash.mtbmle.MainActivity"

if (-not (Test-Path $Adb)) {
    throw "adb.exe not found at $Adb"
}
if (-not (Test-Path $Apk)) {
    throw "APK not found at $Apk. Build it first with .\gradlew.bat :app:assembleDebug"
}

Write-Host "[1/4] Checking connected Android phone..." -ForegroundColor Cyan
$devices = & $Adb devices
Write-Host $devices
if (-not ($devices -match "\tdevice$")) {
    Write-Host "No authorized Android phone detected! Plug in USB, enable USB Debugging, and tap 'Allow' on your phone." -ForegroundColor Red
    exit 1
}

Write-Host "[2/4] Forwarding phone port 8000 -> laptop FastAPI port 8000 over USB..." -ForegroundColor Cyan
& $Adb reverse tcp:8000 tcp:8000

Write-Host "[3/4] Installing app-debug.apk onto your phone..." -ForegroundColor Cyan
& $Adb install -r $Apk

Write-Host "[4/4] Launching app on your phone..." -ForegroundColor Green
& $Adb shell am start -n "$PackageId/$Activity"
Write-Host "Done! App is now running on your phone." -ForegroundColor Green
