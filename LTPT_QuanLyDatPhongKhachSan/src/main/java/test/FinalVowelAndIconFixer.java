package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FinalVowelAndIconFixer {
    public static void main(String[] args) throws Exception {
        Map<String, String> fixedMap = new LinkedHashMap<>();
        
        // Literal replacements for vowels and common mojibake remnants
        fixedMap.put("tr\u1ef1c", "tr\u1ef1c");
        fixedMap.put("S\u01a1 \u0111\u1ed3", "S\u01a1 \u0111\u1ed3");
        fixedMap.put("\u0111\u00e2y", "\u0111\u00e2y");
        fixedMap.put("t\u1ef1", "t\u1ef1");
        fixedMap.put("s\u1eed", "s\u1eed");
        fixedMap.put("gi\u1eef", "gi\u1eef");
        fixedMap.put("g\u1eedi", "g\u1eedi");
        fixedMap.put("\u0111\u00e3", "\u0111\u00e3");
        fixedMap.put("\u0111\u00e3ng", "\u0111\u00fang");
        fixedMap.put("\u0111\u00e3\u01b0c", "\u0111\u01b0\u1ee3c");
        fixedMap.put("\u0111\u00e3", "\u0111\u00e3"); // Normalization
        
        // Variable artifacts (post-fix cleanup)
        fixedMap.put("rev", "rev");
        fixedMap.put("dv", "dv");
        fixedMap.put("hd", "hd");
        fixedMap.put("kh", "kh");
        fixedMap.put("nv", "nv");
        fixedMap.put("value", "value"); // Seen in some diffs
        fixedMap.put("value ", "value "); // Seen in some diffs
        
        // HTML artifacts
        fixedMap.put("<div", "<div");
        fixedMap.put("div", "div");

        Files.walk(Paths.get("src"))
             .filter(p -> p.toString().endsWith(".java"))
             .forEach(p -> {
                 try {
                     byte[] bytes = Files.readAllBytes(p);
                     String content = new String(bytes, StandardCharsets.UTF_8);
                     String original = content;
                     
                     for (Map.Entry<String, String> entry : fixedMap.entrySet()) {
                         content = content.replace(entry.getKey(), entry.getValue());
                     }
                     
                     // Regex for cleaning specific variable patterns if literals miss them
                     content = content.replaceAll("\\bvalue\\b", "value");
                     
                     if (!content.equals(original)) {
                         Files.write(p, content.getBytes(StandardCharsets.UTF_8));
                         System.out.println("Cleaned Text: " + p);
                     }
                 } catch (Exception e) {}
             });
        System.out.println("Text Fix Complete.");
    }
}
