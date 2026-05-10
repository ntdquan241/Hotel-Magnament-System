package Util;

import Entity.*;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * InvoiceHTMLExporter â€” Công cụ xuất hóa đãơn đãiện tứ (Tiêu chuẩn Jade).
 * - Tạo tài liệu HTML chất lượng cao với thiết kế hiện đãại, chuyên nghiệp.
 * - Hỗ trợ in ấn, lưu trử v\u00e0 gửi trực tiếp qua Email cho khách hàng.
 * - Tữ động tính toán v\u00e0 trình bày dữ liệu phòng & dịch vụ rõ ràng.
 */
public class InvoiceHTMLExporter {

    private DecimalFormat currencyFormatter = new DecimalFormat("#,##0 VN\u0110");
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public InvoiceHTMLExporter() {}

    /**
     * Xuất danh sách hóa đãơn ra file HTML cục bộ trên máy tính.
     * @param maHDList Danh sách các mã hóa đãơn cần xuất.
     */
    public void export(List<String> maHDList) {
        if (maHDList == null || maHDList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Kh\u00f4ng c\u00f3 h\u00f3a \u0111\u01a1n n\u00e0o \u0111\u1ec3 x\u1ee9 l\u00fd.", "Th\u00f4ng b\u00e1o", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("L\u01b0u H\u00f3a \u0110\u01a1n \u0110i\u1ec7n T\u1ee9");
        fileChooser.setSelectedFile(new File("GiaMinh_HD_" + maHDList.get(0) + ".html"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("T\u00e0i li\u1ec7u HTML (*.html)", "html"));

        if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getAbsolutePath().endsWith(".html")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".html");
            }

            try {
                // Tạo nội dung HTML
                String htmlContent = generateHTMLStringMultiple(maHDList);
                
                // Ghi file UTF-8
                try (FileWriter fw = new FileWriter(fileToSave)) {
                    fw.write(htmlContent);
                }
                
                JOptionPane.showMessageDialog(null, "\u0110\u00e3 xu\u1ea5t h\u00f3a \u0111\u01a1n th\u00e0nh c\u00f4ng!", "Ho\u00e0n t\u1ea5t", JOptionPane.INFORMATION_MESSAGE);
                
                // Mở file ngay sau khi xuất để người dùng xem/in
                Desktop.getDesktop().open(fileToSave);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "L\u1ed7i khi xu\u1ea5t file: " + e.getMessage(), "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Gứi hóa đãơn trực tiếp cho khách hàng qua Email đã� đãăng ký.
     * @param maHD Mã hóa đãơn cần gửi.
     */
    public void emailInvoice(String maHD) {
        try {
            HoaDon hd = ClientContext.getHoaDonDAO().getHoaDonById(maHD);
            if (hd == null) return;
            
            KhachHang kh = ClientContext.getKhachHangDAO().getKhachHang(hd.getMaKH());
            if (kh == null || kh.getEmail() == null || kh.getEmail().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Kh\u00e1ch h\u00e0ng n\u00e0y ch\u01b0a \u0111\u0103ng k\u00fd Email tr\u00ean h\u1ec7 th\u1ed1ng!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String htmlContent = generateHTMLString(maHD);
            
            // Chạy luồng phụ để không làm treo giao diện GUI khi gửi mail
            new Thread(() -> {
                EmailService emailService = new EmailService();
                boolean success = emailService.sendInvoiceEmail(kh.getEmail(), kh.getHoTen(), hd.getMaHD(), htmlContent);
                SwingUtilities.invokeLater(() -> {
                    if (success) {
                        JOptionPane.showMessageDialog(null, "H\u00f3a \u0111\u01a1n \u0111\u00e3 \u0111\u01b0\u1ee3c g\u1eedi t\u1edbi: " + kh.getEmail());
                    } else {
                        JOptionPane.showMessageDialog(null, "G\u1ee9i email th\u1ea5t b\u1ea1i. H\u00e3y ki\u1ec3m tra l\u1ea1i c\u1ea5u h\u00ecnh SMTP trong email.properties!", "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
                    }
                });
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "L\u1ed7i h\u1ec7 th\u1ed1ng khi x\u1ee9 l\u00fd email: " + e.getMessage());
        }
    }

    /** Tạo chuỗi HTML cho một hóa đãơn đãơn lẻ */
    public String generateHTMLString(String maHD) throws Exception {
        return generateHTMLStringMultiple(List.of(maHD));
    }

    /** 
     * Tạo chuỗi HTML cho danh sách nhiều hóa đãơn (nối tiếp nhau).
     * @param maHDList Danh sách mã hóa đãơn.
     * @return Chuỗi HTML hoàn chỉnh.
     */
    private String generateHTMLStringMultiple(List<String> maHDList) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>").append(getHTMLStyles()).append("</head><body>");

        for (String maHD : maHDList) {
            HoaDon hd = ClientContext.getHoaDonDAO().getHoaDonById(maHD);
            if (hd == null) continue;
            
            KhachHang kh = ClientContext.getKhachHangDAO().getKhachHang(hd.getMaKH());
            List<ChiTietHoaDon> dsPhongThue = ClientContext.getChiTietHoaDonDAO().getChiTietByMaHD(maHD);
            List<ChiTietDichVu> dsDichVu = ClientContext.getChiTietDichVuDAO().getChiTietByMaHD(maHD);

            sb.append("<div class='invoice-card'>");
            sb.append("<div class='brand'>GIA MINH HOTEL</div>");
            sb.append("<div class='title'>H\u00d3A \u0110\u01a0N THANH TO\u00c1N</div>");
            sb.append("<div class='subtitle'>M\u00e3 giao d\u1ecbch: #").append(hd.getMaHD()).append("</div>");
            
            // Thông tin khách hàng v\u00e0 ngày lập
            sb.append("<div class='info-grid'>");
            sb.append("<div><strong>Kh\u00e1ch h\u00e0ng:</strong> ").append(kh != null ? kh.getHoTen() : "Kh\u00e1ch v\u00e3ng lai").append("<br>");
            sb.append("<strong>Li\u00ean h\u1ec7:</strong> ").append(kh != null ? kh.getSoDienThoai() : "N/A").append("</div>");
            sb.append("<div style='text-align:right;'><strong>Ng\u00e0y l\u1eadp:</strong> ").append(hd.getNgayLap().format(dtf)).append("<br>");
            sb.append("<strong>Tr\u1ea1ng th\u00e1i:</strong> <span class='status'>").append(hd.getTrangThai().getDisplayName()).append("</span></div>");
            sb.append("</div>");

            // Bảng danh mục tiền phòng v\u00e0 dịch vụ
            sb.append(buildRoomTable(dsPhongThue));
            sb.append(buildServiceTable(dsDichVu));
            
            // Phần tổng kết tài chính
            sb.append(buildTotalsSection(hd));
            
            sb.append("<div class='footer'>C\u1ea3m \u01a1n qu\u00fd kh\u00e1ch \u0111\u00e3 tin t\u01b0\u01a1ng d\u1ecbch v\u1ee5 c\u1ee7a ch\u00fang t\u00f4i.<br>H\u1eb9n g\u1eb7p l\u1ea1i qu\u00fd kh\u00e1ch!</div>");
            sb.append("</div>");
        }

        sb.append("</body></html>");
        return sb.toString();
    }

    /** Định nghĩa các quy tắc CSS cho hóa đãơn đãiện tứ (Giao diện hiện đãại) */
    private String getHTMLStyles() {
        return "<style>" +
            "body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f1f5f9; padding: 40px; color: #1e293b; }" +
            ".invoice-card { max-width: 850px; margin: 0 auto 30px; background: #fff; border-radius: 12px; box-shadow: 0 10px 25px rgba(0,0,0,0.05); padding: 50px; position: relative; overflow: hidden; }" +
            ".brand { color: #10b981; font-weight: 800; font-size: 14px; letter-spacing: 2px; margin-bottom: 10px; }" +
            ".title { font-size: 28px; font-weight: 700; color: #0f172a; margin-bottom: 5px; }" +
            ".subtitle { font-size: 14px; color: #64748b; margin-bottom: 30px; }" +
            ".info-grid { display: grid; grid-template-columns: 1fr 1fr; border-top: 1px solid #f1f5f9; border-bottom: 1px solid #f1f5f9; padding: 20px 0; margin-bottom: 30px; }" +
            ".status { color: #10b981; font-weight: bold; }" +
            "h3 { font-size: 16px; color: #334155; margin: 25px 0 10px; text-transform: uppercase; letter-spacing: 1px; }" +
            "table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }" +
            "th { background: #f8fafc; color: #475569; font-size: 12px; font-weight: 600; text-transform: uppercase; padding: 12px; text-align: left; border-bottom: 2px solid #e2e8f0; }" +
            "td { padding: 12px; border-bottom: 1px solid #f1f5f9; font-size: 14px; }" +
            ".text-right { text-align: right; }" +
            ".totals-container { margin-top: 30px; margin-left: auto; width: 350px; background: #f8fafc; padding: 20px; border-radius: 8px; }" +
            ".total-row { display: flex; justify-content: space-between; padding: 5px 0; font-size: 14px; }" +
            ".grand-total { border-top: 2px solid #e2e8f0; margin-top: 10px; padding-top: 10px; font-weight: 700; font-size: 18px; color: #10b981; }" +
            ".footer { text-align: center; margin-top: 50px; color: #94a3b8; font-size: 12px; font-style: italic; }" +
            "@media print { body { background: #fff; padding: 0; } .invoice-card { box-shadow: none; border: none; } }" +
            "</style>";
    }

    /** Xây dững bảng danh sách phòng thuê */
    private String buildRoomTable(List<ChiTietHoaDon> dsPhongThue) {
        if (dsPhongThue == null || dsPhongThue.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("<h3>Danh m\u1ee5c ti\u1ec1n ph\u00f2ng</h3><table>");
        sb.append("<tr><th>M\u00e3 Phong</th><th>Ng\u00e0y Nh\u1eadn</th><th>Ng\u00e0y Tr\u1ea3</th><th class='text-right'>\u0110\u01a1n Gi\u00e1</th><th class='text-right'>Th\u00e0nh Ti\u1ec1n</th></tr>");
        for (ChiTietHoaDon c : dsPhongThue) {
            sb.append("<tr><td>").append(c.getMaPhong()).append("</td>")
              .append("<td>").append(c.getNgayNhanPhong().format(dtf)).append("</td>")
              .append("<td>").append(c.getNgayTraPhong() != null ? c.getNgayTraPhong().format(dtf) : "-").append("</td>")
              .append("<td class='text-right'>").append(currencyFormatter.format(c.getDonGiaPhong())).append("</td>")
              .append("<td class='text-right'><b>").append(currencyFormatter.format(c.getThanhTien())).append("</b></td></tr>");
        }
        sb.append("</table>");
        return sb.toString();
    }

    /** Xây dững bảng danh sách dịch vụ đã� sử dụng */
    private String buildServiceTable(List<ChiTietDichVu> dsDichVu) throws Exception {
        if (dsDichVu == null || dsDichVu.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("<h3>Danh m\u1ee5c d\u1ecbch v\u1ee5</h3><table>");
        sb.append("<tr><th>D\u1ecbch V\u1ee5</th><th class='text-right'>S\u1ed1 L\u01b0\u1ee3ng</th><th class='text-right'>\u0110\u01a1n Gi\u00e1</th><th class='text-right'>Th\u00e0nh Ti\u1ec1n</th></tr>");
        for (ChiTietDichVu c : dsDichVu) {
            DichVu dv = ClientContext.getDichVuDAO().getDichVuById(c.getMaDV());
            String ten = (dv != null) ? dv.getTenDV() : "D\u1ecbch v\u1ee5: " + c.getMaDV();
            BigDecimal tt = c.getDonGia().multiply(BigDecimal.valueOf(c.getSoLuong()));
            sb.append("<tr><td>").append(ten).append("</td>")
              .append("<td class='text-right'>").append(c.getSoLuong()).append("</td>")
              .append("<td class='text-right'>").append(currencyFormatter.format(c.getDonGia())).append("</td>")
              .append("<td class='text-right'><b>").append(currencyFormatter.format(tt)).append("</b></td></tr>");
        }
        sb.append("</table>");
        return sb.toString();
    }

    /** Xây dững phần tổng tiền, thuế v\u00e0 giảm giá */
    private String buildTotalsSection(HoaDon hd) {
        StringBuilder sb = new StringBuilder("<div class='totals-container'>");
        sb.append("<div class='total-row'><span>Ti\u1ec1n ph\u00f2ng:</span><span>").append(currencyFormatter.format(hd.getTienPhong())).append("</span></div>")
          .append("<div class='total-row'><span>Ti\u1ec1n d\u1ecbch v\u1ee5:</span><span>").append(currencyFormatter.format(hd.getTienDichVu())).append("</span></div>")
          .append("<div class='total-row' style='color:#ef4444;'><span>Gi\u1ea3m gi\u00e1:</span><span>- ").append(currencyFormatter.format(hd.getTienGiam())).append("</span></div>")
          .append("<div class='total-row'><span>Thu\u1ebf VAT (10%):</span><span>").append(currencyFormatter.format(hd.getThueVAT())).append("</span></div>")
          .append("<div class='total-row grand-total'><span>T\u1ed4NG C\u1ed8NG:</span><span>").append(currencyFormatter.format(hd.getTongTien())).append("</span></div>")
          .append("</div>");
        return sb.toString();
    }
}
