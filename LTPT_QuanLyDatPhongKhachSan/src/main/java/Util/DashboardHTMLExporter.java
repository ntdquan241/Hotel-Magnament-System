package Util;

import DAO.ThongKeDAO;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Xuất báo cáo thống kê dướci dạng HTML chuyên nghiệp.
 */
public class DashboardHTMLExporter {

    private final DecimalFormat currencyFormatter = new DecimalFormat("#,##0 VN\u0110");
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public void export() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("L\u01b0u b\u00e1o c\u00e1o th\u1ed1ng k\u00ea");
        fileChooser.setSelectedFile(new File("BaoCao_GiaMinh_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyy")) + ".html"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("HTML Document (*.html)", "html"));

        if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".html")) {
                file = new File(file.getAbsolutePath() + ".html");
            }

            try {
                String html = generateHTML();
                try (FileWriter fw = new FileWriter(file)) {
                    fw.write(html);
                }
                JOptionPane.showMessageDialog(null, "Xu\u1ea5t b\u00e1o c\u00e1o th\u00e0nh c\u00f4ng!");
                Desktop.getDesktop().open(file);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "L\u1ed7i khi xu\u1ea5t b\u00e1o c\u00e1o: " + e.getMessage());
            }
        }
    }

    private String generateHTML() throws Exception {
        ThongKeDAO tk = ClientContext.getThongKeDAO();
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> stats = tk.getTongQuanThongKe();

        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><style>")
          .append("body { font-family: 'Segoe UI', sans-serif; background: #f4f7f6; padding: 40px; color: #333; }")
          .append(".report-container { background: #fff; max-width: 900px; margin: 0 auto; padding: 40px; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,0.1); }")
          .append("h1 { color: #0BB783; border-bottom: 2px solid #0BB783; padding-bottom: 10px; }")
          .append(".grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-top: 30px; }")
          .append(".card { background: #f9fbfd; padding: 20px; border-radius: 8px; border-left: 5px solid #0BB783; }")
          .append(".card h3 { margin-top: 0; font-size: 14px; color: #777; text-transform: uppercase; }")
          .append(".card p { font-size: 24px; font-weight: bold; margin: 5px 0; color: #333; }")
          .append("table { width: 100%; border-collapse: collapse; margin-top: 30px; }")
          .append("th, td { text-align: left; padding: 12px; border-bottom: 1px solid #eee; }")
          .append("th { background: #f8f9fa; color: #555; }")
          .append(".footer { margin-top: 50px; text-align: center; font-size: 12px; color: #999; }")
          .append("</style></head><body>");

        sb.append("<div class='report-container'>")
          .append("<h1>B\u00c1O C\u00c1O KINH DOANH - KH\u00c1CH S\u1ea0N GIA MINH</h1>")
          .append("<p>Th\u1eddi gian xu\u1ea5t b\u00e1o c\u00e1o: ").append(now.format(dtf)).append("</p>");

        sb.append("<div class='grid'>")
          .append("<div class='card'><h3>Doanh thu h\u00f4m nay</h3><p>").append(currencyFormatter.format(stats.getOrDefault("doanhThuNgay", 0))).append("</p></div>")
          .append("<div class='card'><h3>T\u1ef7 l\u1ec7 l\u1ea5p \u0111\u1ea7y</h3><p>").append(stats.getOrDefault("phongDangDung", 0)).append("/").append(stats.getOrDefault("tongPhong", 0)).append(" ph\u00f2ng</p></div>")
          .append("<div class='card'><h3>Check-in h\u00f4m nay</h3><p>").append(stats.getOrDefault("checkInNgay", 0)).append(" l\u01b0\u1ee3t</p></div>")
          .append("<div class='card'><h3>Check-out h\u00f4m nay</h3><p>").append(stats.getOrDefault("checkOutNgay", 0)).append(" l\u01b0\u1ee3t</p></div>")
          .append("</div>");

        sb.append("<h2>Top 5 ph\u00f2ng \u0111\u01b0\u1ee3c thu\u00ea nhi\u1ec1u nh\u1ea5t</h2>")
          .append("<table><tr><th>M\u00e3 Phong</th><th>S\u1ed1 l\u1ea7n thu\u00ea</th></tr>");
        Map<String, Integer> topRooms = tk.getTopPhongDuocThue(5);
        for (Map.Entry<String, Integer> e : topRooms.entrySet()) {
            sb.append("<tr><td>").append(e.getKey()).append("</td><td>").append(e.getValue()).append(" l\u01b0\u1ee3t</td></tr>");
        }
        sb.append("</table>");

        sb.append("<div class='footer'>B\u00e1o c\u00e1o \u0111\u01b0\u1ee3c t\u1ea1o t\u1ef1 \u0111\u1ed9ng b\u1edfi H\u1ec7 th\u1ed1ng Qu\u1ea3n l\u00fd Kh\u00e1ch s\u1ea1n Gia Minh v3.5</div>")
          .append("</div></body></html>");

        return sb.toString();
    }
}
