package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class UltimateMojibakeFixer {
    public static void main(String[] args) throws Exception {
        Map<String, String> replacements = new LinkedHashMap<>();
        
        // Vowels with accents - Mojibake patterns
        // Format: replacements.put("pattern", "correct_char");
        
        // Lowercase
        replacements.put("\u00C3\u00A0", "\u00e0");
        replacements.put("\u00C3\u00A1", "\u00e1");
        replacements.put("\u00E1\u00BA\u00A3", "\u1ea3");
        replacements.put("\u00C3\u00A3", "\u00e3");
        replacements.put("\u00E1\u00BA\u00A1", "\u1ea1");
        
        replacements.put("\u00C4\u0083", "\u0103");
        replacements.put("\u00E1\u00BA\u00B1", "\u1eb1");
        replacements.put("\u00E1\u00BA\u00AF", "\u1eaf");
        replacements.put("\u00E1\u00BA\u00B3", "\u1eb3");
        replacements.put("\u00E1\u00BA\u00B5", "\u1eb5");
        replacements.put("\u00E1\u00BA\u00B7", "\u1eb7");
        
        replacements.put("\u00C3\u00A2", "\u00e2");
        replacements.put("\u00E1\u00BA\u00A7", "\u1ea7");
        replacements.put("\u00E1\u00BA\u00A5", "\u1ea5");
        replacements.put("\u00E1\u00BA\u00A9", "\u1ea9");
        replacements.put("\u00E1\u00BA\u00AB", "\u1eab");
        replacements.put("\u00E1\u00BA\u00AD", "\u1ead");
        
        replacements.put("\u00C3\u00A8", "\u00e8");
        replacements.put("\u00C3\u00A9", "\u00e9");
        replacements.put("\u00E1\u00BA\u00BD", "\u1ebd");
        replacements.put("\u00E1\u00BA\u00B9", "\u1eb9");
        replacements.put("\u00E1\u00BA\u00BB", "\u1ebb");
        
        replacements.put("\u00C3\u00AA", "\u00ea");
        replacements.put("\u00E1\u00BB\u0081", "\u1ec1");
        replacements.put("\u00E1\u00BA\u00BF", "\u1ebf");
        replacements.put("\u00E1\u00BB\u0083", "\u1ec3");
        replacements.put("\u00E1\u00BB\u0085", "\u1ec5");
        replacements.put("\u00E1\u00BB\u0087", "\u1ec7");
        
        replacements.put("\u00C3\u00AC", "\u00ec");
        replacements.put("\u00C3\u00AD", "\u00ed");
        replacements.put("\u00E1\u00BB\u0089", "\u1ec9");
        replacements.put("\u00C4\u00A9", "\u0129");
        replacements.put("\u00E1\u00BB\u008B", "\u1ecb");
        
        replacements.put("\u00C3\u00B2", "\u00f2");
        replacements.put("\u00C3\u00B3", "\u00f3");
        replacements.put("\u00E1\u00BB\u008F", "\u1ecf");
        replacements.put("\u00C3\u00B5", "\u00f5");
        replacements.put("\u00E1\u00BB\u008D", "\u1ecd");
        
        replacements.put("\u00C3\u00B4", "\u00f4");
        replacements.put("\u00E1\u00BB\u0093", "\u1ed3");
        replacements.put("\u00E1\u00BB\u0091", "\u1ed1");
        replacements.put("\u00E1\u00BB\u0095", "\u1ed5");
        replacements.put("\u00E1\u00BB\u0097", "\u1ed7");
        replacements.put("\u00E1\u00BB\u0099", "\u1ed9");
        
        replacements.put("\u01A1", "\u01a1");
        replacements.put("\u00E1\u00BB\u009D", "\u1edd");
        replacements.put("\u00E1\u00BB\u009F", "\u1edb");
        replacements.put("\u00E1\u00BB\u009F", "\u1edf"); // Note: sometimes dual mapping
        replacements.put("\u00E1\u00BB\u00A1", "\u1ee1");
        replacements.put("\u00E1\u00BB\u00A3", "\u1ee3");
        
        replacements.put("\u00C3\u00B9", "\u00f9");
        replacements.put("\u00C3\u00BA", "\u00fa");
        replacements.put("\u00E1\u00BB\u00A7", "\u1ee7");
        replacements.put("\u0169", "\u0169");
        replacements.put("\u00E1\u00BB\u00A5", "\u1ee5");
        
        replacements.put("\u01B0", "\u01b0");
        replacements.put("\u00E1\u00BB\u00AB", "\u1eeb");
        replacements.put("\u00E1\u00BB\u00AD", "\u1ee9");
        replacements.put("\u00E1\u00BB\u00AF", "\u1eed");
        replacements.put("\u00E1\u00BB\u00B1", "\u1ef1");
        replacements.put("\u00E1\u00BB\u00AF", "\u1eef");
        replacements.put("\u00E1\u00BB\u00B3", "\u1ef3");
        
        // Em dash pattern
        replacements.put("\u00E2\u0080\u0094", "\u2014");
        replacements.put("\u00C3\u00A2\u00E2\u0082\u00AC\u00E2\u0080\u009D", "\u2014");
        replacements.put("\u00C3\u00BD", "\u00fd");
        replacements.put("\u00E1\u00BB\u00B5", "\u1ef5");
        replacements.put("\u00E1\u00BB\u00B7", "\u1ef7");
        replacements.put("\u00E1\u00BB\u00B9", "\u1ef9");
        
        replacements.put("\u00C4\u0091", "\u0111\u00e3");
        
        // Uppercase
        replacements.put("\u00C3\u0080", "\u00c0");
        replacements.put("\u00C3\u0081", "\u00c1");
        replacements.put("\u00E1\u00BA\u00A2", "\u1ea2");
        replacements.put("\u00C3\u0083", "\u00c3");
        replacements.put("\u00E1\u00BA\u00A0", "\u1ea0");
        
        replacements.put("\u00C4\u0082", "\u0102");
        replacements.put("\u00E1\u00BA\u00B0", "\u1eb0");
        replacements.put("\u00E1\u00BA\u00AE", "\u1eae");
        replacements.put("\u00E1\u00BA\u00B2", "\u1eb2");
        replacements.put("\u00E1\u00BA\u00B4", "\u1eb4");
        replacements.put("\u00E1\u00BA\u00B6", "\u1eb6");
        
        replacements.put("\u00C3\u0082", "\u00c2");
        replacements.put("\u00E1\u00BA\u00A6", "\u1ea6");
        replacements.put("\u00E1\u00BA\u00A4", "\u1ea4");
        replacements.put("\u00E1\u00BA\u00A8", "\u1ea8");
        replacements.put("\u00E1\u00BA\u00AA", "\u1eaa");
        replacements.put("\u00E1\u00BA\u00AC", "\u1eac");
        
        replacements.put("\u00C3\u0088", "\u00c8");
        replacements.put("\u00C3\u0089", "\u00c9");
        replacements.put("\u00E1\u00BA\u00BC", "\u1ebc");
        replacements.put("\u00E1\u00BA\u00B8", "\u1eb8");
        replacements.put("\u00E1\u00BA\u00BA", "\u1eba");
        
        replacements.put("\u00C3\u008A", "\u00ca");
        replacements.put("\u00E1\u00BB\u0080", "\u1ec0");
        replacements.put("\u00E1\u00BA\u00BE", "\u1ebe");
        replacements.put("\u00E1\u00BB\u0082", "\u1ec2");
        replacements.put("\u00E1\u00BB\u0084", "\u1ec4");
        replacements.put("\u00E1\u00BB\u0086", "\u1ec6");
        
        replacements.put("\u00C3\u008C", "\u00cc");
        replacements.put("\u00C3\u008D", "\u00cd");
        replacements.put("\u00E1\u00BB\u0088", "\u1ec8");
        replacements.put("\u00C4\u00A8", "\u0128");
        replacements.put("\u00E1\u00BB\u008A", "\u1eca");
        
        replacements.put("\u00C3\u0092", "\u00d2");
        replacements.put("\u00C3\u0093", "\u00d3");
        replacements.put("\u00E1\u00BB\u008E", "\u1ece");
        replacements.put("\u00C3\u0095", "\u00d5");
        replacements.put("\u00E1\u00BB\u008C", "\u1ecc");
        
        replacements.put("\u00C3\u0094", "\u00d4");
        replacements.put("\u00E1\u00BB\u0092", "\u1ed2");
        replacements.put("\u00E1\u00BB\u0090", "\u1ed0");
        replacements.put("\u00E1\u00BB\u0094", "\u1ed4");
        replacements.put("\u00E1\u00BB\u0096", "\u1ed6");
        replacements.put("\u00E1\u00BB\u0098", "\u1ed8");
        
        replacements.put("\u01A0", "\u01a0");
        replacements.put("\u00E1\u00BB\u009C", "\u1edc");
        replacements.put("\u00E1\u00BB\u009E", "\u1eda");
        replacements.put("\u00E1\u00BB\u009E", "\u1ede");
        replacements.put("\u00E1\u00BB\u00A0", "\u1ee0");
        replacements.put("\u00E1\u00BB\u00A2", "\u1ee2");
        
        replacements.put("\u00C3\u0099", "\u00d9");
        replacements.put("\u00C3\u009A", "\u00da");
        replacements.put("\u00E1\u00BB\u00A6", "\u1ee6");
        replacements.put("\u0168", "\u0168");
        replacements.put("\u00E1\u00BB\u00A4", "\u1ee4");
        
        replacements.put("\u01AF", "\u01af");
        replacements.put("\u00E1\u00BB\u00AA", "\u1eea");
        replacements.put("\u00E1\u00BB\u00AC", "\u1ee8");
        replacements.put("\u00E1\u00BB\u00AE", "\u1eec");
        replacements.put("\u00E1\u00BB\u00B0", "\u1eee");
        replacements.put("\u00E1\u00BB\u00B2", "\u1ef0");
        
        replacements.put("\u00E1\u00BB\u00B2", "\u1ef2");
        replacements.put("\u00C3\u009D", "\u00dd");
        replacements.put("\u00E1\u00BB\u00B4", "\u1ef4");
        replacements.put("\u00E1\u00BB\u00B6", "\u1ef6");
        replacements.put("\u00E1\u00BB\u00B8", "\u1ef8");
        
        replacements.put("\u00C4\u0090", "\u0110");
        
        // Special characters
        replacements.put("\u00E2\u0080\u0094", "\u2014"); // Em dash
        replacements.put("\u00E2\u0080\u009C", "\u201c"); // Left double quote
        replacements.put("\u00E2\u0080\u009D", "\u201d"); // Right double quote
        replacements.put("\u00E2\u0080\u0098", "\u2018"); // Left single quote
        replacements.put("\u00E2\u0080\u0099", "\u2019"); // Right single quote
        replacements.put("\u00E2\u0080\u00A6", "\u2026"); // Ellipsis
        
        // Complex phrases found in the code
        replacements.put("T\u00E1\u00BA\u00A5t c\u00E1\u00BA\u00A3", "T\u1ea5t c\u1ea3");
        replacements.put("Ch\u00C6\u00B0a", "Ch\u01b0a");
        replacements.put("\u00C4\u0090\u00C3\u00A3", "\u0110\u00e3");
        replacements.put("Kh\u00C3\u00A1ch", "Kh\u00e1ch");
        replacements.put("H\u00C3\u00A0ng", "H\u00e0ng");
        replacements.put("Ph\u00C3\u00B2ng", "Phong");
        replacements.put("phi\u00E1\u00BA\u00BFu", "phi\u1ebfu");
        
        Files.walk(Paths.get("src/main/java"))
             .filter(p -> p.toString().endsWith(".java"))
             .forEach(p -> {
                 try {
                     String content = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
                     boolean changed = false;
                     
                     for (Map.Entry<String, String> entry : replacements.entrySet()) {
                         if (content.contains(entry.getKey())) {
                             content = content.replace(entry.getKey(), entry.getValue());
                             changed = true;
                         }
                     }
                     
                     // Final clean-up for artifacts of previous bad fixes
                     if (content.contains("th\u1EEFc")) {
                         content = content.replace("th\u1EEFc", "th\u1EF1c");
                         changed = true;
                     }
                     if (content.contains("\u00C3\u00A2\u00E2\u0080\u0094")) {
                         content = content.replace("\u00C3\u00A2\u00E2\u0080\u0094", "\u2014");
                         changed = true;
                     }
                     if (content.contains("\u00E2\u0080\u0094")) {
                         content = content.replace("\u00E2\u0080\u0094", "\u2014");
                         changed = true;
                     }
                     
                     if (changed) {
                         Files.write(p, content.getBytes(StandardCharsets.UTF_8));
                         System.out.println("Fixed: " + p);
                     }
                 } catch (Exception e) {}
             });
    }
}
