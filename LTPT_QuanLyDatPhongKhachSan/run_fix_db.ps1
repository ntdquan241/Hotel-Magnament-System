# run_fix_db.ps1
$JAVA_HOME = "C:\Program Files\Java\jdk-22"
$JAVA = "$JAVA_HOME\bin\java.exe"
$M2 = "$env:USERPROFILE\.m2\repository"
$PROJECT_DIR = $PSScriptRoot
$OUT_DIR = "$PROJECT_DIR\target\classes"

$JARS = @(
    "$PROJECT_DIR\lib\mariadb-java-client-3.1.4.jar",
    "$PROJECT_DIR\lib\flatlaf-3.4.1.jar"
)

$CP = ($JARS -join ";") + ";$OUT_DIR"

Write-Host "Dang bien dich FixDB..." -ForegroundColor Yellow
& "$JAVA_HOME\bin\javac.exe" -encoding UTF-8 -cp $CP -d $OUT_DIR "$PROJECT_DIR\src\main\java\test\FixDB.java"

Write-Host "Dang chay FixDB..." -ForegroundColor Cyan
& $JAVA -cp $CP test.FixDB
