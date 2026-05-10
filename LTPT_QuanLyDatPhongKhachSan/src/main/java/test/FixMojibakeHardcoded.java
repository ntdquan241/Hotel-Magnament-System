package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FixMojibakeHardcoded {
    public static void main(String[] args) {
        Map<String, String> dict = new LinkedHashMap<>();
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
        dict.put("Ti\u1ec1n th\u1eeba", "Ti\u1ec1n th\u1eeba");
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
        dict.put("\u0111\u00f3ng", "\u0111\u00f3ng");
        dict.put("m\u1edf", "m\u1edf");
        dict.put("v\u00e0", "v\u00e0");
        dict.put("c\u1ee7a", "c\u1ee7a");
        dict.put("L\u1ed7i", "L\u1ed7i");
        dict.put("H\u00f3a \u0110\u01a1n", "H\u00f3a \u0110\u01a1n");
        dict.put("Phi\u1ebfu \u0110\u1eb7t", "Phi\u1ebfu \u0110\u1eb7t");
        dict.put("Kh\u00e1ch H\u00e0ng", "Kh\u00e1ch H\u00e0ng");
        dict.put("\u0110\u00e3 nh\u1eadn ph\u00f2ng", "\u0110\u00e3 nh\u1eadn ph\u00f2ng");
        dict.put("Ch\u1edd nh\u1eadn ph\u00f2ng", "Ch\u1edd nh\u1eadn ph\u00f2ng");
        dict.put("\u0110\u00e3 tr\u1ea3 ph\u00f2ng", "\u0110\u00e3 tr\u1ea3 ph\u00f2ng");
        dict.put("\u0110\u00e3 h\u1ee7y", "\u0110\u00e3 h\u1ee7y");
        dict.put("Tr\u1ee3 l\u00fd", "Tr\u1ee3 l\u00fd");
        dict.put("\u1ea3o", "\u1ea3o");
        dict.put("th\u00f4ng minh", "th\u00f4ng minh");
        dict.put("Thi\u1ebft k\u1ebf", "Thi\u1ebft k\u1ebf");
        dict.put("giao di\u1ec7n", "giao di\u1ec7n");
        dict.put("hi\u1ec7n \u0111\u1ea1i", "hi\u1ec7n \u0111\u1ea1i");
        dict.put("h\u1ed7 tr\u1ee3", "h\u1ed7 tr\u1ee3");
        dict.put("truy v\u1ea5n", "truy v\u1ea5n");
        dict.put("d\u1eef li\u1ec7u", "d\u1eef li\u1ec7u");
        dict.put("th\u1eddi gian th\u1ef1c", "th\u1eddi gian th\u1ef1c");

        int[] fixedCount = {0};
        try {
            Files.walk(Paths.get("src/main/java"))
                 .filter(p -> p.toString().endsWith(".java"))
                 .forEach(p -> {
                     try {
                         String content = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
                         boolean changed = false;
                         for (Map.Entry<String, String> entry : dict.entrySet()) {
                             if (content.contains(entry.getKey())) {
                                 content = content.replace(entry.getKey(), entry.getValue());
                                 changed = true;
                             }
                         }
                         if (changed) {
                             Files.write(p, content.getBytes(StandardCharsets.UTF_8));
                             System.out.println("Fixed: " + p.toString());
                             fixedCount[0]++;
                         }
                     } catch (Exception e) {}
                 });
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("DONE. Fixed " + fixedCount[0] + " files.");
    }
}
