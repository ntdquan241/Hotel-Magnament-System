package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

public class FinalMojibakeCleaner {
    public static void main(String[] args) throws Exception {
        System.out.println("Starting Final Remnant Cleanup...");
        
        Map<String, String> remnants = new HashMap<>();
        remnants.put("th\u1ef1c", "th\u1ef1c");
        remnants.put("Th\u1ef1c", "Th\u1ef1c");
        remnants.put("\u0111\u00e2y", "\u0111\u00e2y");
        remnants.put("m\u1edbi", "m\u1edbi");
        remnants.put("\u0111\u00e2y", "\u0111\u00e2y");
        remnants.put("l\u01b0u", "l\u01b0u");
        remnants.put("tr\u00fa", "tr\u00fa");
        remnants.put("\u0111\u0103ng", "\u0111\u0103ng");
        remnants.put("hi\u1ec7n", "hi\u1ec7n");
        remnants.put("Phong", "Phong");
        remnants.put("ph\u00f2ng", "ph\u00f2ng");
        remnants.put("tr\u1ed1ng", "tr\u1ed1ng");
        remnants.put("Ch\u1edd", "Ch\u1edd");
        remnants.put("ch\u1edd", "ch\u1edd");
        remnants.put("nh\u1eadn", "nh\u1eadn");
        remnants.put("tr\u1ea3", "tr\u1ea3");
        remnants.put("h\u1ee7y", "h\u1ee7y");
        remnants.put("kh\u00e1ch", "kh\u00e1ch");
        remnants.put("Kh\u00e1ch", "Kh\u00e1ch");

        Files.walk(Paths.get("src"))
             .filter(p -> p.toString().endsWith(".java"))
             .forEach(p -> {
                 try {
                     String content = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
                     boolean changed = false;
                     for (Map.Entry<String, String> entry : remnants.entrySet()) {
                         if (content.contains(entry.getKey())) {
                             content = content.replace(entry.getKey(), entry.getValue());
                             changed = true;
                         }
                     }
                     if (changed) {
                         Files.write(p, content.getBytes(StandardCharsets.UTF_8));
                         System.out.println("Cleaned: " + p);
                     }
                 } catch (Exception e) {}
             });
        
        System.out.println("Cleanup Complete.");
    }
}
