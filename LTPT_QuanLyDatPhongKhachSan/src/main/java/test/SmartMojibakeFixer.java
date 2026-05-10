package test;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.regex.*;
import java.util.*;

public class SmartMojibakeFixer {
    public static void main(String[] args) {
        System.out.println("B\u1eaft \u0111\u1ea7u qu\u00e9t v\u00e0 t\u1ef1 \u0111\u1ed9ng s\u1eeda font Mojibake...");
        try {
            int[] fixedFilesCount = {0};
            
            // Regex to match words that have Mojibake signature characters
            // 'Ã', 'á', 'Ä', 'Â', 'Ê', 'Ô', 'Æ', 'Å', 'â', 'ê', 'ô', 'ƒ', 'ˆ', '˜', 'œ', 'š'
            Pattern pattern = Pattern.compile("[a-zA-Z0-9_]*[\u00c3\u00e1\u00c4\u00c2\u00ca\u00d4\u00c6\u00c5\u00e2\u00ea\u00f4\u0192\u02c6\u02dc\u0153\u0161][a-zA-Z0-9_\u00c3\u00e1\u00c4\u00c2\u00ca\u00d4\u00c6\u00c5\u00e2\u00ea\u00f4\u0192\u02c6\u02dc\u0153\u0161\u00bb\u00ab\u00b2\u00b3\u00bc\u00bd\u00be\u00bf\u00c0\u00c1\u00c2\u00c3\u00c4\u00c5\u00c6\u00c7\u00c8\u00c9\u00ca\u00cb\u00cc\u00cd\u00ce\u00cf\u00d0\u00d1\u00d2\u00d3\u00d4\u00d5\u00d6\u00d7\u00d8\u00d9\u00da\u00db\u00dc\u00dd\u00de\u00df\u00e0\u00e1\u00e2\u00e3\u00e4\u00e5\u00e6\u00e7\u00e8\u00e9\u00ea\u00eb\u00ec\u00ed\u00ee\u00ef\u00f0\u00f1\u00f2\u00f3\u00f4\u00f5\u00f6\u00f7\u00f8\u00f9\u00fa\u00fb\u00fc\u00fd\u00fe\u00ff]*");

            Files.walk(Paths.get("src/main/java"))
                 .filter(p -> p.toString().endsWith(".java"))
                 .forEach(p -> {
                     try {
                         String text = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
                         boolean changed = false;
                         
                         Matcher matcher = pattern.matcher(text);
                         StringBuffer sb = new StringBuffer();
                         
                         while (matcher.find()) {
                             String original = matcher.group();
                             String decoded = tryDecode(original);
                             
                             if (decoded != null && !decoded.equals(original)) {
                                 matcher.appendReplacement(sb, Matcher.quoteReplacement(decoded));
                                 changed = true;
                                 System.out.println("  " + original + " -> " + decoded);
                             } else {
                                 matcher.appendReplacement(sb, Matcher.quoteReplacement(original));
                             }
                         }
                         matcher.appendTail(sb);
                         
                         // Also do a pass for known multi-word phrases that might be tricky
                         String newText = sb.toString();
                         
                         // Hardcoded dictionary for remaining edge cases
                         Map<String, String> dict = new HashMap<>();
                         dict.put("T\u1ea5t c\u1ea3", "T\u1ea5t c\u1ea3");
                         dict.put("Ch\u01b0a thanh to\u00e1n", "Ch\u01b0a thanh to\u00e1n");
                         dict.put("\u0110\u00e3 thanh to\u00e1n", "\u0110\u00e3 thanh to\u00e1n");
                         dict.put("\u0110\u00e3 nh\u1eadn ph\u00f2ng", "\u0110\u00e3 nh\u1eadn ph\u00f2ng");
                         dict.put("Ch\u1edd nh\u1eadn ph\u00f2ng", "Ch\u1edd nh\u1eadn ph\u00f2ng");
                         dict.put("\u0110\u00e3 tr\u1ea3 ph\u00f2ng", "\u0110\u00e3 tr\u1ea3 ph\u00f2ng");
                         dict.put("\u0110\u00e3 h\u1ee7y", "\u0110\u00e3 h\u1ee7y");
                         dict.put("Kh\u00e1ch h\u00e0ng", "Kh\u00e1ch h\u00e0ng");
                         dict.put("kh\u00e1ch h\u00e0ng", "kh\u00e1ch h\u00e0ng");
                         dict.put("D\u1ecbch v\u1ee5", "D\u1ecbch v\u1ee5");
                         dict.put("d\u1ecbch v\u1ee5", "d\u1ecbch v\u1ee5");
                         dict.put("B\u1ea3o tr\u00ec", "B\u1ea3o tr\u00ec");
                         dict.put("Phong tr\u1ed1ng", "Phong tr\u1ed1ng");
                         dict.put("Phong \u0111\u00e3 \u0111\u1eb7t", "Phong \u0111\u00e3 \u0111\u1eb7t");
                         dict.put("Phong \u0111ang thu\u00ea", "Phong \u0111ang thu\u00ea");
                         dict.put("Lo\u1ea1i ph\u00f2ng", "Lo\u1ea1i ph\u00f2ng");
                         dict.put("Gi\u00e1", "Gi\u00e1");
                         dict.put("Tr\u1ea1ng th\u00e1i", "Tr\u1ea1ng th\u00e1i");
                         dict.put("Thanh to\u00e1n", "Thanh to\u00e1n");
                         dict.put("In h\u00f3a \u0111\u01a1n", "In h\u00f3a \u0111\u01a1n");
                         dict.put("Chi ti\u1ebft", "Chi ti\u1ebft");
                         dict.put("L\u01b0u", "L\u01b0u");
                         dict.put("Th\u00eam", "Th\u00eam");
                         dict.put("C\u1eadp nh\u1eadt", "C\u1eadp nh\u1eadt");
                         dict.put("X\u00f3a", "X\u00f3a");
                         dict.put("Khuy\u1ebfn m\u00e3i", "Khuy\u1ebfn m\u00e3i");
                         dict.put("M\u00e3", "M\u00e3");
                         dict.put("S\u1ed1 \u0111i\u1ec7n tho\u1ea1i", "S\u1ed1 \u0111i\u1ec7n tho\u1ea1i");
                         dict.put("S\u1ed1 l\u01b0\u1ee3ng", "S\u1ed1 l\u01b0\u1ee3ng");
                         dict.put("T\u1ed5ng ti\u1ec1n", "T\u1ed5ng ti\u1ec1n");
                         dict.put("Th\u00e0nh ti\u1ec1n", "Th\u00e0nh ti\u1ec1n");
                         dict.put("Ti\u00e1\u00bb n th\u1eeba", "Ti\u1ec1n th\u1eeba");
                         dict.put("Ng\u00e0y l\u1eadp", "Ng\u00e0y l\u1eadp");
                         dict.put("Ng\u00e0y nh\u1eadn", "Ng\u00e0y nh\u1eadn");
                         dict.put("Ng\u00e0y tr\u1ea3", "Ng\u00e0y tr\u1ea3");
                         dict.put("\u0110\u1ed3ng", "\u0110\u1ed3ng");
                         dict.put("Bi\u1ec3u \u0111\u1ed3", "Bi\u1ec3u \u0111\u1ed3");
                         dict.put("Doanh thu", "Doanh thu");
                         dict.put("B\u00e1o c\u00e1o", "B\u00e1o c\u00e1o");
                         dict.put("Th\u1ed1ng k\u00ea", "Th\u1ed1ng k\u00ea");
                         dict.put("M\u00e0n h\u00ecnh", "M\u00e0n h\u00ecnh");
                         dict.put("Qu\u1ea3n l\u00fd", "Qu\u1ea3n l\u00fd");
                         dict.put("H\u00e0ng d\u1eabn", "H\u00e0ng d\u1eabn");
                         dict.put("D\u1eef li\u1ec7u", "D\u1eef li\u1ec7u");
                         dict.put("Ch\u01b0a", "Ch\u01b0a");
                         dict.put("\u0110\u00e3", "\u0110\u00e3");
                         dict.put("H\u00fat thu\u1ed1c", "H\u00fat thu\u1ed1c");
                         dict.put("T\u1ea7ng", "T\u1ea7ng");
                         dict.put("T\u00ecm ki\u1ebfm", "T\u00ecm ki\u1ebfm");
                         dict.put("Tri\u1ec3n khai", "Tri\u1ec3n khai");
                         dict.put("kh\u00f4ng", "kh\u00f4ng");
                         dict.put("Th\u1ea5t b\u1ea1i", "Th\u1ea5t b\u1ea1i");
                         dict.put("Th\u00e0nh c\u00f4ng", "Th\u00e0nh c\u00f4ng");
                         dict.put("\u0110\u1ed3ng \u00fd", "\u0110\u1ed3ng \u00fd");
                         dict.put("X\u00e1c nh\u1eadn", "X\u00e1c nh\u1eadn");
                         dict.put("S\u1ed1", "S\u1ed1");
                         dict.put("\u0111i\u1ec7n tho\u1ea1i", "\u0111i\u1ec7n tho\u1ea1i");
                         dict.put("gi\u1edbi t\u00ednh", "gi\u1edbi t\u00ednh");
                         dict.put("Gi\u01b0\u1eddng", "Gi\u01b0\u1eddng");
                         dict.put("\u0111\u00e3ng", "\u0111\u00f3ng");
                         dict.put("m\u1edf", "m\u1edf");
                         dict.put("v\u00e0", "v\u00e0");
                         dict.put("c\u1ee7a", "c\u1ee7a");
                         dict.put("L\u1ed7i", "L\u1ed7i");
                         dict.put("H\u00f3a \ufffd \u01a1n", "H\u00f3a \u0110\u01a1n");
                         dict.put("Phi\u1ebfu \u0110\u1eb7t", "Phi\u1ebfu \u0110\u1eb7t");
                         dict.put("Kh\u00e1ch H\u00e0ng", "Kh\u00e1ch H\u00e0ng");
                         dict.put("\u0110\u00e3 nh\u1eadn ph\u00f2ng", "\u0110\u00e3 nh\u1eadn ph\u00f2ng");
                         dict.put("Ch\u1edd nh\u1eadn ph\u00f2ng", "Ch\u1edd nh\u1eadn ph\u00f2ng");
                         dict.put("\u0110\u00e3 tr\u1ea3 ph\u00f2ng", "\u0110\u00e3 tr\u1ea3 ph\u00f2ng");
                         dict.put("\u0110\u00e3 h\u1ee7y", "\u0110\u00e3 h\u1ee7y");
                         dict.put("Tr\u1ee3 l\u00fd", "Tr\u1ee3 l\u00fd");
                         dict.put("\u0111\u1ea1i", "\u0111\u1ea1i");
                         dict.put("h\u1ed7 tr\u1ee3", "h\u1ed7 tr\u1ee3");
                         dict.put("th\u1eddi gian", "th\u1eddi gian");
                         dict.put("th\u1ef1c", "th\u1ef1c");
                         dict.put("\u0110\u00e3 thanh to\u00e1n", "\u0110\u00e3 thanh to\u00e1n");

                         for (Map.Entry<String, String> entry : dict.entrySet()) {
                             if (newText.contains(entry.getKey())) {
                                 newText = newText.replace(entry.getKey(), entry.getValue());
                                 changed = true;
                             }
                         }
                         
                         if (changed) {
                             Files.write(p, newText.getBytes(StandardCharsets.UTF_8));
                             System.out.println("Fixed: " + p.toString());
                             fixedFilesCount[0]++;
                         }
                     } catch (Exception e) {}
                 });
            
            System.out.println("Ho\u00e0n t\u1ea5t! \u0110\u00e3 s\u1eeda " + fixedFilesCount[0] + " files.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static String tryDecode(String original) {
        try {
            // Encode the string to windows-1252 or iso-8859-1
            // Try ISO-8859-1 first as it preserves all bytes
            byte[] bytes = original.getBytes(StandardCharsets.ISO_8859_1);
            String decoded = new String(bytes, StandardCharsets.UTF_8);
            
            // Check if decoded contains normal Vietnamese characters and NO mojibake characters
            if (isVietnamese(decoded) && !hasMojibake(decoded)) {
                return decoded;
            }
            
            // If it failed, try Windows-1252
            byte[] bytes2 = original.getBytes("windows-1252");
            String decoded2 = new String(bytes2, StandardCharsets.UTF_8);
            if (isVietnamese(decoded2) && !hasMojibake(decoded2)) {
                return decoded2;
            }
            
        } catch (Exception e) {}
        return null;
    }
    
    private static boolean isVietnamese(String s) {
        String vnChars = "\u00e0\u00e1\u1ea1\u1ea3\u00e3\u00e2\u1ea7\u1ea5\u1ead\u1ea9\u1eab\u0103\u1eb1\u1eaf\u1eb7\u1eb3\u1eb5\u00e8\u00e9\u1eb9\u1ebb\u1ebd\u00ea\u1ec1\u1ebf\u1ec7\u1ec3\u1ec5\u00ec\u00ed\u1ecb\u1ec9\u0129\u00f2\u00f3\u1ecd\u1ecf\u00f5\u00f4\u1ed3\u1ed1\u1ed9\u1ed5\u1ed7\u01a1\u1edd\u1edb\u1ee3\u1edf\u1ee1\u00f9\u00fa\u1ee5\u1ee7\u0169\u01b0\u1eeb\u1ee9\u1ef1\u1eed\u1eef\u1ef3\u00fd\u1ef5\u1ef7\u1ef9\u0111\u00e3\u00c0\u00c1\u1ea0\u1ea2\u00c3\u00c2\u1ea6\u1ea4\u1eac\u1ea8\u1eaa\u0102\u1eb0\u1eae\u1eb6\u1eb2\u1eb4\u00c8\u00c9\u1eb8\u1eba\u1ebc\u00ca\u1ec0\u1ebe\u1ec6\u1ec2\u1ec4\u00cc\u00cd\u1eca\u1ec8\u0128\u00d2\u00d3\u1ecc\u1ece\u00d5\u00d4\u1ed2\u1ed0\u1ed8\u1ed4\u1ed6\u01a0\u1edc\u1eda\u1ee2\u1ede\u1ee0\u00d9\u00da\u1ee4\u1ee6\u0168\u01af\u1eea\u1ee8\u1ef0\u1eec\u1eee\u1ef2\u00dd\u1ef4\u1ef6\u1ef8\u0110";
        for (char c : s.toCharArray()) {
            if (vnChars.indexOf(c) != -1) return true;
        }
        return false;
    }
    
    private static boolean hasMojibake(String s) {
        // Known mojibake characters that shouldn't appear in normal Vietnamese text
        String badChars = "\u00c3\u00e1\u00c4\u00c2\u00ca\u00d4\u00c6\u00c5\u00e2\u00ea\u00f4\u0192\u02c6\u02dc\u0153\u0161\u00bb\u00ab\u00b2\u00b3\u00bc\u00bd\u00be\u00bf\u00c7\u00cb\u00ce\u00cf\u00d0\u00d1\u00d6\u00d7\u00d8\u00db\u00dc\u00de\u00df\u00e4\u00e5\u00e6\u00e7\u00eb\u00ee\u00ef\u00f0\u00f1\u00f6\u00f7\u00f8\u00fb\u00fc\u00fe\u00ff";
        for (char c : s.toCharArray()) {
            if (badChars.indexOf(c) != -1) return true;
        }
        return false;
    }
}
