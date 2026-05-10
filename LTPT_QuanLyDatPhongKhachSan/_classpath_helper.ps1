
# ============================================================
# _classpath_helper.ps1 - Ham dung chung cho Server va Client
# ============================================================
function Get-ProjectClasspath {
    param($ProjectDir)
    $M2 = "$env:USERPROFILE\.m2\repository"
    $OUT = "$ProjectDir\target\classes"
    $JARS = @(
        "$ProjectDir\lib\mariadb-java-client-3.1.4.jar",
        "$ProjectDir\lib\flatlaf-3.4.1.jar",
        "$ProjectDir\lib\jackson-databind-2.17.1.jar",
        "$ProjectDir\lib\jackson-core-2.17.1.jar",
        "$ProjectDir\lib\jackson-annotations-2.17.1.jar",
        "$ProjectDir\lib\jbcrypt-0.4.jar",
        "$ProjectDir\lib\jcalendar-1.4.jar",
        "$ProjectDir\lib\slf4j-api-2.0.13.jar",
        "$ProjectDir\lib\slf4j-simple-2.0.13.jar",
        "$ProjectDir\lib\jakarta.mail-2.0.2.jar",
        "$ProjectDir\lib\jakarta.activation-2.0.1.jar",
        "$ProjectDir\lib\commons-9.3.0.jar",
        "$ProjectDir\lib\io-9.3.0.jar",
        "$ProjectDir\lib\kernel-9.3.0.jar",
        "$ProjectDir\lib\layout-9.3.0.jar",
        "$ProjectDir\lib\itext-pdfa-5.5.9.jar",
        # Hibernate commons annotations (bat buoc cho Hibernate 6.x)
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
        "$M2\com\zaxxer\SparseBitSet\1.2\SparseBitSet-1.2.jar",
        $OUT
    )
    return $JARS -join ";"
}
