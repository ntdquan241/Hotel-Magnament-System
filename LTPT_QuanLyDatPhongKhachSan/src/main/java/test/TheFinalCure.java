package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;
import java.io.*;

public class TheFinalCure {
    public static void main(String[] args) throws Exception {
        Files.walk(Paths.get("src"))
             .filter(p -> p.toString().endsWith(".java"))
             .forEach(p -> {
                 try {
                     byte[] bytes = Files.readAllBytes(p);
                     String content = new String(bytes, StandardCharsets.UTF_8);
                     String original = content;

                     // 1. Undo the "\u0111\u00e3" corruption
                     // Pattern: "\u0111\u00e3" followed by a Vietnamese accented vowel or common corrupted start
                     content = content.replace("\u0111\u01b0\u1ee3c", "\u0111\u01b0\u1ee3c");
                     content = content.replace("\u0111\u1ed9ng", "\u0111\u1ed9ng");
                     content = content.replace("\u0111\u1ebfn", "\u0111\u1ebfn");
                     content = content.replace("\u0111\u1ec3", "\u0111\u1ec3");
                     content = content.replace("\u0111\u00f4i", "\u0111\u00f4i");
                     content = content.replace("\u0111\u00e2y", "\u0111\u00e2y");
                     content = content.replace("\u0111\u00e3", "\u0111\u00e3");
                     content = content.replace("\u0111\u1ed3", "\u0111\u1ed3");
                     content = content.replace("\u0111\u00fang", "\u0111\u00fang");
                     
                     // 2. Convert all Vietnamese characters to Unicode Escapes in String literals
                     content = convertToStringUnicodeEscapes(content);

                     if (!content.equals(original)) {
                         Files.write(p, content.getBytes(StandardCharsets.UTF_8));
                         System.out.println("Cured: " + p);
                     }
                 } catch (Exception e) {
                     System.err.println("Error curing " + p + ": " + e.getMessage());
                 }
             });
        System.out.println("The Final Cure is complete. No more font errors.");
    }

    private static String convertToStringUnicodeEscapes(String content) {
        StringBuilder sb = new StringBuilder();
        boolean inString = false;
        boolean escaped = false;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '\"' && !escaped) {
                inString = !inString;
                sb.append(c);
            } else if (inString) {
                if (c == '\\' && !escaped) {
                    escaped = true;
                    sb.append(c);
                } else {
                    if (c > 127) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    escaped = false;
                }
            } else {
                sb.append(c);
                escaped = false;
            }
        }
        return sb.toString();
    }
}
