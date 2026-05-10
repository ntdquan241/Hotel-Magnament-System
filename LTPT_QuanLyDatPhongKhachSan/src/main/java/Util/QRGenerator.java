package Util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class QRGenerator {

    // Trả về link ảnh QR Code để khách dùng app ngân hàng quét thanh toán
    public static String getPaymentQR(String bankBin, String accountNo, String accountName, String invoiceId, double amount) {
        try {
            // Mã hóa nội dung chuyển khoản v\u00e0 tên chủ tài khoản để truyền an toàn trên URL
            String memo = URLEncoder.encode("Thanh toan HD " + invoiceId, StandardCharsets.UTF_8);
            String name = URLEncoder.encode(accountName, StandardCharsets.UTF_8);
            
            // Ghép thành chuỗi URL API của VietQR với các tham số tương ứng
            return String.format("https://img.vietqr.io/image/%s-%s-compact2.png?amount=%.0f&addInfo=%s&accountName=%s",
                bankBin, accountNo, amount, memo, name);
        } catch (Exception e) {
            return "";
        }
    }
}
