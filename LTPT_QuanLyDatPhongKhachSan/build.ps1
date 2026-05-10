
# ============================================================
# build.ps1 - Build script for Khach San Gia Minh
# ============================================================
$JAVA_HOME = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { "C:\Program Files\Java\jdk-21" }
$JAVAC = "$JAVA_HOME\bin\javac.exe"
if (!(Test-Path $JAVAC)) { $JAVAC = "javac" }
$M2 = "$env:USERPROFILE\.m2\repository"
$PROJECT_DIR = $PSScriptRoot
$SRC_DIR = "$PROJECT_DIR\src\main\java"
$RES_DIR = "$PROJECT_DIR\src\main\resources"
$OUT_DIR = "$PROJECT_DIR\target\classes"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  BUILD THANH CONG!" -ForegroundColor Green
Write-Host "  Nhan 1_run_server.ps1 de bat dau." -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan

# Tao thu muc output
if (!(Test-Path $OUT_DIR)) { New-Item -ItemType Directory -Path $OUT_DIR | Out-Null }

# Thu thap tat ca jars vao classpath
$JARS = @(
    # Local lib
    "$PROJECT_DIR\lib\mariadb-java-client-3.1.4.jar",
    "$PROJECT_DIR\lib\flatlaf-3.4.1.jar",
    "$PROJECT_DIR\lib\jackson-databind-2.17.1.jar",
    "$PROJECT_DIR\lib\jackson-core-2.17.1.jar",
    "$PROJECT_DIR\lib\jackson-annotations-2.17.1.jar",
    "$PROJECT_DIR\lib\jbcrypt-0.4.jar",
    "$PROJECT_DIR\lib\jcalendar-1.4.jar",
    "$PROJECT_DIR\lib\slf4j-api-2.0.13.jar",
    "$PROJECT_DIR\lib\slf4j-simple-2.0.13.jar",
    "$PROJECT_DIR\lib\jakarta.mail-2.0.2.jar",
    "$PROJECT_DIR\lib\jakarta.activation-2.0.1.jar",
    "$PROJECT_DIR\lib\commons-9.3.0.jar",
    "$PROJECT_DIR\lib\io-9.3.0.jar",
    "$PROJECT_DIR\lib\kernel-9.3.0.jar",
    "$PROJECT_DIR\lib\layout-9.3.0.jar",
    "$PROJECT_DIR\lib\itext-pdfa-5.5.9.jar",
    # Hibernate + JPA (QUAN TRONG: phai co hibernate-commons-annotations)
    "$M2\org\hibernate\common\hibernate-commons-annotations\6.0.6.Final\hibernate-commons-annotations-6.0.6.Final.jar",
    "$M2\org\hibernate\orm\hibernate-core\6.2.7.Final\hibernate-core-6.2.7.Final.jar",
    "$M2\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar",
    "$M2\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar",
    "$M2\jakarta\xml\bind\jakarta.xml.bind-api\4.0.0\jakarta.xml.bind-api-4.0.0.jar",
    "$M2\org\glassfish\jaxb\jaxb-runtime\4.0.5\jaxb-runtime-4.0.5.jar",
    "$M2\org\antlr\antlr4-runtime\4.10.1\antlr4-runtime-4.10.1.jar",
    "$M2\net\bytebuddy\byte-buddy\1.17.5\byte-buddy-1.17.5.jar",
    "$M2\org\jboss\logging\jboss-logging\3.5.0.Final\jboss-logging-3.5.0.Final.jar",
    "$M2\com\fasterxml\classmate\1.5.1\classmate-1.5.1.jar",
    "$M2\io\smallrye\jandex\3.0.5\jandex-3.0.5.jar",
    # Jakarta EE + Lombok
    "$M2\jakarta\platform\jakarta.jakartaee-api\10.0.0\jakarta.jakartaee-api-10.0.0.jar",
    "$M2\org\projectlombok\lombok\1.18.32\lombok-1.18.32.jar",
    # Apache POI
    "$M2\org\apache\poi\poi\5.2.3\poi-5.2.3.jar",
    "$M2\org\apache\poi\poi-ooxml\5.2.3\poi-ooxml-5.2.3.jar",
    "$M2\org\apache\poi\poi-ooxml-lite\5.2.3\poi-ooxml-lite-5.2.3.jar",
    "$M2\org\apache\xmlbeans\xmlbeans\5.1.1\xmlbeans-5.1.1.jar",
    "$M2\org\apache\commons\commons-compress\1.21\commons-compress-1.21.jar",
    "$M2\org\apache\commons\commons-collections4\4.4\commons-collections4-4.4.jar",
    "$M2\org\apache\logging\log4j\log4j-api\2.18.0\log4j-api-2.18.0.jar",
    "$M2\commons-io\commons-io\2.11.0\commons-io-2.11.0.jar",
    "$M2\commons-codec\commons-codec\1.15\commons-codec-1.15.jar",
    "$M2\org\apache\commons\commons-math3\3.6.1\commons-math3-3.6.1.jar",
    "$M2\com\zaxxer\SparseBitSet\1.2\SparseBitSet-1.2.jar"
)

# Kiem tra jar nao bi thieu
$missing = $JARS | Where-Object { !(Test-Path $_) }
if ($missing) {
    Write-Host "THIEU JAR:" -ForegroundColor Red
    $missing | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
    exit 1
}

$CP = $JARS -join ";"
$CP += ";$OUT_DIR"

# Tim tat ca file .java
Write-Host "Tim tat ca file .java..." -ForegroundColor Yellow
$JAVA_FILES = Get-ChildItem -Path $SRC_DIR -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
Write-Host "  Tim thay $($JAVA_FILES.Count) file .java" -ForegroundColor Green

# Ghi danh sach file vao temp file
$FILE_LIST = "$PROJECT_DIR\target\sources.txt"
$JAVA_FILES | Set-Content $FILE_LIST

# Bien dich
Write-Host "Dang bien dich..." -ForegroundColor Yellow
& $JAVAC -encoding UTF-8 --release 21 -cp $CP -proc:none -d $OUT_DIR "@$FILE_LIST"

if ($LASTEXITCODE -eq 0) {
    Write-Host "BUILD THANH CONG!" -ForegroundColor Green
    # Copy resources
    Write-Host "Copy resources..." -ForegroundColor Yellow
    Copy-Item -Path "$RES_DIR\*" -Destination $OUT_DIR -Recurse -Force
    Write-Host "BUILD HOAN TAT! Chay 1_run_server.ps1 truoc, sau do chay 2_run_client.ps1" -ForegroundColor Green
} else {
    Write-Host "BUILD LOI!" -ForegroundColor Red
    exit 1
}
