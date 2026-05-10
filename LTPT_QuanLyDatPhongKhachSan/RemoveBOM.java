import java.nio.file.*;
import java.util.stream.*;
import java.io.IOException;

public class RemoveBOM {
    public static void main(String[] args) throws IOException {
        Files.walk(Paths.get("src")).filter(p -> p.toString().endsWith(".java")).forEach(p -> {
            try {
                byte[] bytes = Files.readAllBytes(p);
                if (bytes.length >= 3 && bytes[0] == (byte)0xEF && bytes[1] == (byte)0xBB && bytes[2] == (byte)0xBF) {
                    byte[] noBom = new byte[bytes.length - 3];
                    System.arraycopy(bytes, 3, noBom, 0, noBom.length);
                    Files.write(p, noBom);
                    System.out.println("Removed BOM: " + p);
                } else if (bytes.length >= 2 && bytes[0] == (byte)0xFF && bytes[1] == (byte)0xFE) { // UTF-16 LE
                    System.out.println("Has UTF-16 LE BOM: " + p);
                }
            } catch (Exception e) {}
        });
    }
}
