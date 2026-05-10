package test;

import java.nio.file.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

public class FixEncoding {
    public static void main(String[] args) {
        try {
            System.out.println("B\u1eaft \u0111\u1ea7u s\u1eeda l\u1ed7i m\u00e3 h\u00f3a...");
            
            // 1. Sửa MainGUI.java
            Path mainPath = Paths.get("src/main/java/GUI/main/MainGUI.java");
            if (Files.exists(mainPath)) {
                List<String> lines = Files.readAllLines(mainPath, StandardCharsets.UTF_8);
                for (int i = 0; i < lines.size(); i++) {
                    if (lines.get(i).contains("setTitle")) {
                        lines.set(i, "		setTitle(\"Kh\u00e1ch S\u1ea1n Gia Minh - B\u1ea3ng \u0110i\u1ec1u Khi\u1ec3n\");");
                        System.out.println("\u0110\u00e3 s\u1eeda ti\u00eau \u0111\u1ec1 trong MainGUI.java");
                        break;
                    }
                }
                Files.write(mainPath, lines, StandardCharsets.UTF_8);
            }

            // 2. Sửa WelcomeGUI.java
            Path welcomePath = Paths.get("src/main/java/GUI/main/WelcomeGUI.java");
            if (Files.exists(welcomePath)) {
                List<String> lines = Files.readAllLines(welcomePath, StandardCharsets.UTF_8);
                for (int i = 0; i < lines.size(); i++) {
                    if (lines.get(i).contains("Ch\u00e0o m\u1eebng")) {
                         // Giử nguyên logic nhưng ghi lại UTF-8 chuẩn
                         break;
                    }
                }
                Files.write(welcomePath, lines, StandardCharsets.UTF_8);
            }

            System.out.println("S\u1ee8A L\u1ed6I M\u00c3 H\u00d3A HO\u00c0N T\u1ea4T!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
