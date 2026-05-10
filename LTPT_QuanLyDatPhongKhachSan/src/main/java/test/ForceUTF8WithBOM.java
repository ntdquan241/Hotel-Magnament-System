package test;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;

public class ForceUTF8WithBOM {
    private static final byte[] BOM = {(byte)0xEF, (byte)0xBB, (byte)0xBF};

    public static void main(String[] args) throws Exception {
        Files.walk(Paths.get("src"))
             .filter(p -> p.toString().endsWith(".java"))
             .forEach(p -> {
                 try {
                     byte[] bytes = Files.readAllBytes(p);
                     boolean hasBOM = bytes.length >= 3 && 
                                     bytes[0] == BOM[0] && 
                                     bytes[1] == BOM[1] && 
                                     bytes[2] == BOM[2];
                     
                     if (!hasBOM) {
                         byte[] newBytes = new byte[bytes.length + 3];
                         System.arraycopy(BOM, 0, newBytes, 0, 3);
                         System.arraycopy(bytes, 0, newBytes, 3, bytes.length);
                         Files.write(p, newBytes);
                         System.out.println("Added BOM to: " + p);
                     }
                 } catch (Exception e) {
                     System.err.println("Error processing " + p + ": " + e.getMessage());
                 }
             });
        System.out.println("Global Encoding Normalization (UTF-8 with BOM) Complete.");
    }
}
