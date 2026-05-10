package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class SymbolAndVowelFixer {
    public static void main(String[] args) throws Exception {
        Map<String, String> fixedMap = new LinkedHashMap<>();
        
        // Symbols/Icons Mojibake
        fixedMap.put("\u00EF\u00BC\u2039", "\uFF0B"); 
        fixedMap.put("\u00EF\u00BC\u008B", "\uFF0B");
        fixedMap.put("\u00E2\u0153\u017D", "\u270E"); 
        fixedMap.put("\u00E2\u009C\u017D", "\u270E");
        fixedMap.put("\u00E2\u009C\u008E", "\u270E");
        fixedMap.put("\u00E2\u0153\u2022", "\u2716"); 
        fixedMap.put("\u00E2\u009C\u2022", "\u2716");
        fixedMap.put("\u00E2\u009C\u0095", "\u2716");
        fixedMap.put("\u00E2\u2020\u00BA", "\u21BB"); 
        fixedMap.put("\u00E2\u0086\u00BA", "\u21BB");
        
        // Vowel Artifacts
        fixedMap.put("S\u1EE9a", "S\u1eeda");
        fixedMap.put("s\u1EE9a", "s\u1eeda");
        
        Files.walk(Paths.get("src"))
             .filter(p -> p.toString().endsWith(".java"))
             .forEach(p -> {
                 try {
                     byte[] bytes = Files.readAllBytes(p);
                     String content = new String(bytes, StandardCharsets.UTF_8);
                     boolean changed = false;
                     for (Map.Entry<String, String> entry : fixedMap.entrySet()) {
                         if (content.contains(entry.getKey())) {
                             content = content.replace(entry.getKey(), entry.getValue());
                             changed = true;
                         }
                     }
                     if (changed) Files.write(p, content.getBytes(StandardCharsets.UTF_8));
                 } catch (Exception e) {}
             });
        System.out.println("Symbol Fix Complete.");
    }
}
