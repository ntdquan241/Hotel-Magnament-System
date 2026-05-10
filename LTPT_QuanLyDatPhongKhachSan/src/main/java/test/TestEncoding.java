package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;

public class TestEncoding {
    public static void main(String[] args) {
        try {
            Path path = Paths.get("src/main/java/DAO/impl/TraCuuDAOImpl.java");
            String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            
            // Extract a substring that we know has mojibake
            // For example: "T\u1ea5t c\u1ea3" or "Tri\u1ec3n khai"
            int idx = text.indexOf("T");
            if (idx != -1) {
                String mojibake = text.substring(idx, Math.min(idx + 500, text.length()));
                System.out.println("Original: " + mojibake);
                
                // Decode using ISO-8859-1
                byte[] bytes = mojibake.getBytes(StandardCharsets.ISO_8859_1);
                String fixed = new String(bytes, StandardCharsets.UTF_8);
                System.out.println("Fixed ISO: " + fixed);
                
                // Decode using Windows-1252
                byte[] bytes2 = mojibake.getBytes(java.nio.charset.Charset.forName("windows-1252"));
                String fixed2 = new String(bytes2, StandardCharsets.UTF_8);
                System.out.println("Fixed 1252: " + fixed2);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
