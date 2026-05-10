package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
import java.io.IOException;

public class FindMojibake {
    public static void main(String[] args) throws IOException {
        Set<String> words = new TreeSet<>();
        Pattern p = Pattern.compile("[\\p{L}0-9]*[\u00c3\u00e1\u00c4][\\p{L}0-9\\p{M}\ufffd\ufffd\ufffd\u01b0\ufffd]*");

        Files.walk(Paths.get("src/main/java"))
             .filter(file -> file.toString().endsWith(".java"))
             .forEach(file -> {
                 try {
                     String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                     Matcher m = p.matcher(content);
                     while (m.find()) {
                         String w = m.group().trim();
                         if (!w.isEmpty() && !w.equals("A") && !w.equals("a")) {
                             words.add(w);
                         }
                     }
                 } catch (Exception e) { }
             });

        Files.write(Paths.get("mojibake_words.txt"), words, StandardCharsets.UTF_8);
        System.out.println("Done. Found " + words.size() + " words.");
    }
}
