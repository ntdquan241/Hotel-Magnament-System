
# ============================================================
# 1_run_server.ps1 - Chay RMI Server (phai chay TRUOC client)
# ============================================================
. "$PSScriptRoot\_classpath_helper.ps1"
$JAVA = if ($env:JAVA_HOME) { "$env:JAVA_HOME\bin\java.exe" } else { "java" }
$CP = Get-ProjectClasspath $PSScriptRoot

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  BAT DAU RMI SERVER" -ForegroundColor Cyan
Write-Host "  Sau khi thay 'RMI Server dang chay'," -ForegroundColor Yellow
Write-Host "  mo terminal MOI va chay 2_run_client.ps1" -ForegroundColor Yellow
Write-Host "============================================" -ForegroundColor Cyan

& $JAVA -cp $CP `
    "--add-opens=java.base/java.lang=ALL-UNNAMED" `
    "--add-opens=java.base/java.util=ALL-UNNAMED" `
    "--add-opens=java.base/java.io=ALL-UNNAMED" `
    "--add-opens=java.base/java.math=ALL-UNNAMED" `
    "-Djava.rmi.server.hostname=127.0.0.1" `
    "-Dfile.encoding=UTF-8" `
    "launcher.ServerLauncher"
