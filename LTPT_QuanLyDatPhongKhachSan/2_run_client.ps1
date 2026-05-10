
# ============================================================
# 2_run_client.ps1 - Chay ung dung giao dien (chay SAU server)
# ============================================================
. "$PSScriptRoot\_classpath_helper.ps1"
$JAVA = if ($env:JAVA_HOME) { "$env:JAVA_HOME\bin\java.exe" } else { "java" }
$CP = Get-ProjectClasspath $PSScriptRoot

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  KHOI DONG GIAO DIEN CLIENT" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

& $JAVA -cp $CP `
    "--add-opens=java.base/java.lang=ALL-UNNAMED" `
    "--add-opens=java.base/java.util=ALL-UNNAMED" `
    "--add-opens=java.base/java.io=ALL-UNNAMED" `
    "--add-opens=java.base/java.math=ALL-UNNAMED" `
    "--add-opens=java.desktop/javax.swing=ALL-UNNAMED" `
    "--add-opens=java.desktop/java.awt=ALL-UNNAMED" `
    "-Dsun.java2d.uiScale=1" `
    "-Djava.rmi.server.hostname=127.0.0.1" `
    "-Dfile.encoding=UTF-8" `
    "launcher.ClientLauncher"
