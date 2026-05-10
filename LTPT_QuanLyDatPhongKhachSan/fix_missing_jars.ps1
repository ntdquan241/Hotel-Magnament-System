# ============================================================
# fix_missing_jars.ps1 — Copy cac jar bi thieu vao thu muc lib/
# Chay script nay 1 LAN DUY NHAT de fix loi Hibernate
# ============================================================
$M2 = "$env:USERPROFILE\.m2\repository"
$LIB = "$PSScriptRoot\lib"

Write-Host "=== Fix Missing JARs ===" -ForegroundColor Cyan

$jarsToAdd = @(
    @{
        Src = "$M2\org\hibernate\common\hibernate-commons-annotations\6.0.6.Final\hibernate-commons-annotations-6.0.6.Final.jar"
        Dst = "$LIB\hibernate-commons-annotations-6.0.6.Final.jar"
        Name = "hibernate-commons-annotations-6.0.6.Final.jar"
    }
)

$allOk = $true
foreach ($jar in $jarsToAdd) {
    if (!(Test-Path $jar.Src)) {
        Write-Host "  [MISSING SOURCE] $($jar.Name) khong tim thay trong Maven cache!" -ForegroundColor Red
        Write-Host "  Chay: mvn dependency:resolve truoc" -ForegroundColor Yellow
        $allOk = $false
        continue
    }
    if (Test-Path $jar.Dst) {
        Write-Host "  [OK] $($jar.Name) da ton tai" -ForegroundColor Green
        continue
    }
    Copy-Item $jar.Src $jar.Dst -Force
    Write-Host "  [COPIED] $($jar.Name)" -ForegroundColor Green
}

if ($allOk) {
    Write-Host ""
    Write-Host "=== Tat ca jar da san sang! Chay build.ps1 de rebuild ===" -ForegroundColor Green
    Write-Host ""
    Write-Host "Chay lenh sau:" -ForegroundColor Yellow
    Write-Host "  powershell -ExecutionPolicy Bypass -File build.ps1" -ForegroundColor White
} else {
    Write-Host ""
    Write-Host "[!] Co jar bi thieu. Chay: mvn dependency:resolve" -ForegroundColor Red
}
