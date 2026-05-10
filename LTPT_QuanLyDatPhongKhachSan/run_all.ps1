# ============================================================
# run_all.ps1 - Kich ban tu dong fix loi, build va chay toan bo he thong
# ============================================================

$PROJECT_DIR = $PSScriptRoot

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  1. FIX MISSING JARS" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

& powershell -ExecutionPolicy Bypass -File "$PROJECT_DIR\fix_missing_jars.ps1"

if ($LASTEXITCODE -ne 0) {
    Write-Host "[!] Loi khi copy JARs. Huy bo." -ForegroundColor Red
    exit 1
}

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  2. BUILD PROJECT" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

& powershell -ExecutionPolicy Bypass -File "$PROJECT_DIR\build.ps1"

if ($LASTEXITCODE -ne 0) {
    Write-Host "[!] Loi khi build project. Huy bo." -ForegroundColor Red
    exit 1
}

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  3. KHOI DONG SERVER & CLIENT" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

Write-Host "Khoi dong RMI Server trong cua so moi..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-ExecutionPolicy Bypass -NoExit -Command `"cd '$PROJECT_DIR'; & '.\1_run_server.ps1'`"" -WindowStyle Normal

Write-Host "Doi Server khoi dong (5 giay)..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

Write-Host "Khoi dong Client GUI..." -ForegroundColor Green
& powershell -ExecutionPolicy Bypass -File "$PROJECT_DIR\2_run_client.ps1"
