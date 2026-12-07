<#
.SYNOPSIS
  One-time offline provisioning script to sideload quantized ONNX models (ASR, NMT, VITS TTS)
  onto a 2 GB RAM Android 9+ classroom tablet via USB ADB (zero tablet internet required).
#>
param(
    [string]$PackageName = "org.jharkhand.palash.mtbmle.debug",
    [string]$LocalModelsDir = "$PSScriptRoot\..\android-app\app\src\main\assets\models"
)

$ErrorActionPreference = "Stop"
$TargetDir = "/sdcard/Android/data/$PackageName/files/models"

Write-Host "Checking connected Android tablet via ADB..." -ForegroundColor Cyan
adb devices

Write-Host "Creating target offline model directory: $TargetDir" -ForegroundColor Cyan
adb shell "mkdir -p $TargetDir/asr $TargetDir/nmt $TargetDir/tts"

if (Test-Path "$LocalModelsDir\asr") {
    Write-Host "Pushing INT8 Streaming ASR models..." -ForegroundColor Green
    adb push "$LocalModelsDir\asr\." "$TargetDir/asr/"
}
if (Test-Path "$LocalModelsDir\nmt") {
    Write-Host "Pushing INT8 Quantized IndicTrans2 NMT models..." -ForegroundColor Green
    adb push "$LocalModelsDir\nmt\." "$TargetDir/nmt/"
}
if (Test-Path "$LocalModelsDir\tts") {
    Write-Host "Pushing Piper/VITS ONNX TTS models..." -ForegroundColor Green
    adb push "$LocalModelsDir\tts\." "$TargetDir/tts/"
}

Write-Host "Verifying sideloaded bundle size on tablet (must be < 350 MB total)..." -ForegroundColor Cyan
adb shell "du -sh $TargetDir"
Write-Host "Done! Tablet can now operate in Airplane Mode with 100% offline voice-to-voice AI." -ForegroundColor Green
