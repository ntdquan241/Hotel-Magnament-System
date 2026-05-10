package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

public class DeepMojibakeFixer {
    private static final String VN_CHARS = "\u00e0\u00e1\u1ea1\u1ea3\u00e3\u00e2\u1ea7\u1ea5\u1ead\u1ea9\u1eab\u0103\u1eb1\u1eaf\u1eb7\u1eb3\u1eb5\u00e8\u00e9\u1eb9\u1ebb\u1ebd\u00ea\u1ec1\u1ebf\u1ec7\u1ec3\u1ec5\u00ec\u00ed\u1ecb\u1ec9\u0129\u00f2\u00f3\u1ecd\u1ecf\u00f5\u00f4\u1ed3\u1ed1\u1ed9\u1ed5\u1ed7\u01a1\u1edd\u1edb\u1ee3\u1edf\u1ee1\u00f9\u00fa\u1ee5\u1ee7\u0169\u01b0\u1eeb\u1ee9\u1ef1\u1eed\u1eef\u1ef3\u00fd\u1ef5\u1ef7\u1ef9\u0111\u00e3\u00c0\u00c1\u1ea0\u1ea2\u00c3\u00c2\u1ea6\u1ea4\u1eac\u1ea8\u1eaa\u0102\u1eb0\u1eae\u1eb6\u1eb2\u1eb4\u00c8\u00c9\u1eb8\u1eba\u1ebc\u00ca\u1ec0\u1ebe\u1ec6\u1ec2\u1ec4\u00cc\u00cd\u1eca\u1ec8\u0128\u00d2\u00d3\u1ecc\u1ece\u00d5\u00d4\u1ed2\u1ed0\u1ed8\u1ed4\u1ed6\u01a0\u1edc\u1eda\u1ee2\u1ede\u1ee0\u00d9\u00da\u1ee4\u1ee6\u0168\u01af\u1eea\u1ee8\u1ef0\u1eec\u1eee\u1ef2\u00dd\u1ef4\u1ef6\u1ef8\u0110";
    
    // Map smart characters back to their Windows-1252 byte values
    private static final Map<Character, Integer> SMART_MAP = new HashMap<>();
    static {
        SMART_MAP.put('\u20AC', 0x80);
        SMART_MAP.put('\u201A', 0x82);
        SMART_MAP.put('\u0192', 0x83);
        SMART_MAP.put('\u201E', 0x84);
        SMART_MAP.put('\u2026', 0x85);
        SMART_MAP.put('\u2020', 0x86);
        SMART_MAP.put('\u2021', 0x87);
        SMART_MAP.put('\u02C6', 0x88);
        SMART_MAP.put('\u2030', 0x89);
        SMART_MAP.put('\u0160', 0x8A);
        SMART_MAP.put('\u2039', 0x8B);
        SMART_MAP.put('\u0152', 0x8C);
        SMART_MAP.put('\u017D', 0x8E);
        SMART_MAP.put('\u2018', 0x91);
        SMART_MAP.put('\u2019', 0x92);
        SMART_MAP.put('\u201C', 0x93);
        SMART_MAP.put('\u201D', 0x94);
        SMART_MAP.put('\u2022', 0x95);
        SMART_MAP.put('\u2013', 0x96);
        SMART_MAP.put('\u2014', 0x97);
        SMART_MAP.put('\u02DC', 0x98);
        SMART_MAP.put('\u2122', 0x99);
        SMART_MAP.put('\u0161', 0x9A);
        SMART_MAP.put('\u203A', 0x9B);
        SMART_MAP.put('\u0153', 0x9C);
        SMART_MAP.put('\u017E', 0x9E);
        SMART_MAP.put('\u0178', 0x9F);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Starting Smarter Deep Mojibake Fix...");
        
        Files.walk(Paths.get("src/main/java"))
             .filter(p -> p.toString().endsWith(".java"))
             .forEach(p -> fixFile(p));
             
        Path mainPath = Paths.get("src/Main/java");
        if (Files.exists(mainPath)) {
            Files.walk(mainPath)
                 .filter(p -> p.toString().endsWith(".java"))
                 .forEach(p -> fixFile(p));
        }
        
        System.out.println("Deep Fix Complete.");
    }

    private static void fixFile(Path p) {
        try {
            byte[] bytes = Files.readAllBytes(p);
            String content = new String(bytes, StandardCharsets.UTF_8);
            String fixed = fixContent(content);
            
            if (!fixed.equals(content)) {
                Files.write(p, fixed.getBytes(StandardCharsets.UTF_8));
                System.out.println("Fixed: " + p);
            }
        } catch (Exception e) {}
    }

    private static String fixContent(String content) {
        // Regex to find sequences of 0x80-0xFF or the smart character equivalents
        // We match any sequence that contains at least one "suspicious" character.
        StringBuilder sb = new StringBuilder();
        int lastMatchEnd = 0;
        
        // This regex matches clusters of characters that are likely Mojibake.
        // It includes the smart characters identified in SMART_MAP.
        Pattern pattern = Pattern.compile("([\u0080-\u00FF\u20AC\u201A\u0192\u201E\u2026\u2020\u2021\u02C6\u2030\u0160\u2039\u0152\u017D\u2018\u2019\u201C\u201D\u2022\u2013\u2014\u02DC\u2122\u0161\u203A\u0153\u017E\u0178][\u0080-\u00FF\u20AC\u201A\u0192\u201E\u2026\u2020\u2021\u02C6\u2030\u0160\u2039\u0152\u017D\u2018\u2019\u201C\u201D\u2022\u2013\u2014\u02DC\u2122\u0161\u203A\u0153\u017E\u0178 \t\"]*)+");
        Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            String match = matcher.group();
            String fixedMatch = tryFixCluster(match);
            
            sb.append(content, lastMatchEnd, matcher.start());
            sb.append(fixedMatch);
            lastMatchEnd = matcher.end();
        }
        sb.append(content.substring(lastMatchEnd));
        
        return sb.toString();
    }

    private static String tryFixCluster(String cluster) {
        try {
            // Manually convert the string to bytes, mapping smart characters back to their 1252 byte values
            byte[] rawBytes = new byte[cluster.length()];
            for (int i = 0; i < cluster.length(); i++) {
                char c = cluster.charAt(i);
                if (c <= 0xFF) {
                    rawBytes[i] = (byte) c;
                } else if (SMART_MAP.containsKey(c)) {
                    rawBytes[i] = SMART_MAP.get(c).byteValue();
                } else {
                    // If we encounter a character that isn't Mojibake-able, this cluster isn't pure Mojibake.
                    return cluster;
                }
            }
            
            String decoded = new String(rawBytes, StandardCharsets.UTF_8);
            if (isBetterVietnamese(decoded, cluster)) {
                return decoded;
            }
        } catch (Exception e) {}
        return cluster;
    }

    private static boolean isBetterVietnamese(String candidate, String original) {
        int originalVnCount = countVnChars(original);
        int candidateVnCount = countVnChars(candidate);
        
        if (candidateVnCount > originalVnCount) return true;
        if (candidateVnCount > 0 && candidateVnCount == originalVnCount && candidate.length() < original.length()) return true;
        
        return false;
    }

    private static int countVnChars(String s) {
        int count = 0;
        for (char c : s.toCharArray()) {
            if (VN_CHARS.indexOf(c) != -1) count++;
        }
        return count;
    }
}
