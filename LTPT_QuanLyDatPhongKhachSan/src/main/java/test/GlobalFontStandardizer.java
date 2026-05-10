package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

public class GlobalFontStandardizer {
    public static void main(String[] args) throws Exception {
        Files.walk(Paths.get("src/main/java/GUI"))
             .filter(p -> p.toString().endsWith(".java"))
             .forEach(p -> {
                 try {
                     byte[] bytes = Files.readAllBytes(p);
                     String content = new String(bytes, StandardCharsets.UTF_8);
                     String original = content;

                     // Replace new Font(..., Font.BOLD, ...) -> FontUtil.getBold(...)
                     content = content.replaceAll("new Font\\([^,]+,\\s*Font\\.BOLD,\\s*(\\d+)(\\.0f|f)?\\)", "Util.FontUtil.getBold($1f)");
                     
                     // Replace new Font(..., Font.PLAIN, ...) -> FontUtil.getRegular(...)
                     content = content.replaceAll("new Font\\([^,]+,\\s*Font\\.PLAIN,\\s*(\\d+)(\\.0f|f)?\\)", "Util.FontUtil.getRegular($1f)");
                     
                     // Handle cases where style is just an int literal
                     content = content.replaceAll("new Font\\([^,]+,\\s*1,\\s*(\\d+)(\\.0f|f)?\\)", "Util.FontUtil.getBold($1f)"); // 1 = BOLD
                     content = content.replaceAll("new Font\\([^,]+,\\s*0,\\s*(\\d+)(\\.0f|f)?\\)", "Util.FontUtil.getRegular($1f)"); // 0 = PLAIN

                     if (!content.equals(original)) {
                         Files.write(p, content.getBytes(StandardCharsets.UTF_8));
                         System.out.println("Standardized Fonts in: " + p);
                     }
                 } catch (Exception e) {
                     System.err.println("Error standardizing " + p + ": " + e.getMessage());
                 }
             });
        System.out.println("Global Font Standardization Complete.");
    }
}
