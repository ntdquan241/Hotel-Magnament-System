package Util;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public class DataExporter {
    
    // Hàm xuất dữ liệu Map ra file CSV để mở bằng Excel
    public static void exportMapToCSV(String title, Map<String, ?> data, String keyHeader, String valueHeader) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("L\u01b0u b\u00e1o c\u00e1o CSV");
        
        // Chỉ cho phép chọn đãuôi file .csv
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        
        // Tữ động gán tên file mặc đãịnh kèm ngày giờ hiện tại
        chooser.setSelectedFile(new java.io.File(title + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".csv"));
        
        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(chooser.getSelectedFile(), StandardCharsets.UTF_8)) {
                // Ghi mã BOM (Byte Order Mark) để MS Excel nhận diện đã�ng font tiếng Việt (UTF-8)
                fw.write('\ufeff');
                
                // Ghi dòng tiêu đãề cột
                fw.write("\"" + keyHeader + "\",\"" + valueHeader + "\"\n");
                
                // Ghi vòng lặp dữ liệu, bọc trong dấu ngoặc kép "" để tránh lỗi vỡ cột nếu text có chứa dấu phẩy
                for (Map.Entry<String, ?> entry : data.entrySet()) {
                    String key = entry.getKey().replace("\"", "\"\"");
                    String val = entry.getValue().toString().replace("\"", "\"\"");
                    fw.write("\"" + key + "\",\"" + val + "\"\n");
                }
                
                JOptionPane.showMessageDialog(null, "Xu\u1ea5t d\u1eef li\u1ec7u th\u00e0nh c\u00f4ng!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "L\u1ed7i khi xu\u1ea5t d\u1eef li\u1ec7u: " + e.getMessage());
            }
        }
    }
}
