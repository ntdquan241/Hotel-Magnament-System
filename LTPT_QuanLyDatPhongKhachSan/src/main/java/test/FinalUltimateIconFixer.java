package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FinalUltimateIconFixer {
    public static void main(String[] args) throws Exception {
        Map<String, String> fixedMap = new LinkedHashMap<>();
        
        // Literal Mojibake strings to replace
        fixedMap.put("\uD83D\uDD0D", "\\uD83D\\uDD0D"); // Magnifying glass
        fixedMap.put("\u00ef\u00bc\u2039", "\\uFF0B");    // Fullwidth Plus
        fixedMap.put("\u00E2\u0153\u017D", "\\u270E"); // Pencil
        fixedMap.put("\u00E2\u0153\u2022", "\\u2716"); // Cross
        fixedMap.put("\u00E2\u2020\u00BA", "\\u21BB"); // Refresh
        
        // Also catch the literal symbols I just put in, just in case they are causing issues
        fixedMap.put("\uD83D\uDD0D", "\\uD83D\\uDD0D");
        fixedMap.put("\uFF0B", "\\uFF0B");
        fixedMap.put("\u270E", "\\u270E");
        fixedMap.put("\u2716", "\\u2716");
        fixedMap.put("\u21BB", "\\u21BB");
        fixedMap.put("\u27F3", "\\u21BB");
        
        Files.walk(Paths.get("src"))
             .filter(p -> p.toString().endsWith(".java"))
             .forEach(p -> {
                 try {
                     String content = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
                     String original = content;
                     for (Map.Entry<String, String> entry : fixedMap.entrySet()) {
                         content = content.replace(entry.getKey(), entry.getValue());
                     }
                     if (!content.equals(original)) {
                         Files.write(p, content.getBytes(StandardCharsets.UTF_8));
                         System.out.println("Fixed Icons to Unicode Escapes: " + p);
                     }
                 } catch (Exception e) {}
             });
    }
}
