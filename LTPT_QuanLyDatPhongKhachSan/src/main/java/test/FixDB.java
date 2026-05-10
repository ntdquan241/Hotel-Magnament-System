package test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class FixDB {
    public static void main(String[] args) {
        // Use 127.0.0.1 to avoid Windows-specific localhost resolution issues
        String url = "jdbc:mariadb://127.0.0.1:3306/QLDPKS?useSSL=false&allowPublicKeyRetrieval=true";
        String password = "sapassword";
        
        try (Connection conn = DriverManager.getConnection(url, "root", password);
             Statement stmt = conn.createStatement()) {
             
            System.out.println(">>> \u0110ang b\u1eaft \u0111\u1ea7u \u0111\u1ed3ng b\u1ed9 h\u00f3a c\u01a1 s\u1edf d\u1eef li\u1ec7u v\u1edbi Entity/Enum Java...");
            
            // 1. Cập nhật bảng Phong để khớp với Entity (Thêm cột thiếu)
            addColIfMissing(stmt, "Phong", "GiaTienMotDem", "DECIMAL(18,2) DEFAULT 0");
            addColIfMissing(stmt, "Phong", "SucChua", "INT DEFAULT 1");
            addColIfMissing(stmt, "Phong", "Tang", "INT DEFAULT 1");
            
            // 1.1 Cập nhật bảng NhanVien
            addColIfMissing(stmt, "NhanVien", "PhaiDoiMatKhau", "BOOLEAN DEFAULT FALSE");
            
            // 2. Đồng bộ hóa dữ liệu Enum cho DichVu
            stmt.executeUpdate("UPDATE DichVu SET TrangThai = 'HOAT_DONG' WHERE TrangThai = 'Ho\u1ea1t \u0111\u1ed9ng'");
            stmt.executeUpdate("UPDATE DichVu SET TrangThai = 'NGUNG' WHERE TrangThai = 'Ng\u01b0ng ho\u1ea1t \u0111\u1ed9ng'");
            
            // 3. Đồng bộ hóa dữ liệu Enum cho KhuyenMai
            stmt.executeUpdate("UPDATE KhuyenMai SET TrangThai = 'DANG_DIEN_RA' WHERE TrangThai = '\u0110ang di\u1ec5n ra'");
            stmt.executeUpdate("UPDATE KhuyenMai SET TrangThai = 'SAP_DIEN_RA' WHERE TrangThai = 'S\u1eafp di\u1ec5n ra'");
            stmt.executeUpdate("UPDATE KhuyenMai SET TrangThai = 'DA_KET_THUC' WHERE TrangThai = '\u0110\u00e3 k\u1ebft th\u00fac'");
            
            stmt.executeUpdate("UPDATE KhuyenMai SET LoaiKhuyenMai = 'PHONG' WHERE LoaiKhuyenMai = 'Theo ph\u00f2ng'");
            stmt.executeUpdate("UPDATE KhuyenMai SET LoaiKhuyenMai = 'DICHVU' WHERE LoaiKhuyenMai = 'Theo d\u1ecbch v\u1ee5'");
            stmt.executeUpdate("UPDATE KhuyenMai SET LoaiKhuyenMai = 'DICHVU' WHERE LoaiKhuyenMai = 'Theo h\u00f3a \u0111\u01a1n'");
            
            // 4. Đồng bộ hóa dữ liệu Enum cho TrangThaiPhong
            stmt.executeUpdate("UPDATE Phong SET MaTrangThai = 'TRONG' WHERE MaTrangThai = 'Tr\u1ed1ng'");
            stmt.executeUpdate("UPDATE Phong SET MaTrangThai = 'DANG_SU_DUNG' WHERE MaTrangThai = '\u0110ang s\u1eed d\u1ee5ng' OR MaTrangThai = 'DSD'");
            stmt.executeUpdate("UPDATE Phong SET MaTrangThai = 'DANG_DON_DEP' WHERE MaTrangThai = '\u0110ang d\u1ecdn d\u1eb9p' OR MaTrangThai = 'DD'");
            stmt.executeUpdate("UPDATE Phong SET MaTrangThai = 'BA_TRI' WHERE MaTrangThai = 'B\u1ea3o tr\u00ec' OR MaTrangThai = 'BTRI'");
            stmt.executeUpdate("UPDATE Phong SET MaTrangThai = 'DA_DAT_TRUOC' WHERE MaTrangThai = '\u0110\ufffd \u0111\u1eb7t tr\u01b0\u1edbc' OR MaTrangThai = 'DDP'");

            // 5. Cập nhật dữ liệu mặc đãịnh cho các cột mới của Phong (nếu cần)
            stmt.executeUpdate("UPDATE Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                             "SET p.GiaTienMotDem = lp.DonGia, p.SucChua = lp.SucChua WHERE p.GiaTienMotDem = 0");
            
            stmt.executeUpdate("UPDATE NhanVien SET PhaiDoiMatKhau = FALSE WHERE PhaiDoiMatKhau IS NULL");

            System.out.println(">>> \u0110\ufffd \u0111\u1ed3ng b\u1ed9 h\u00f3a th\u00e0nh c\u00f4ng!");
        } catch (Exception e) {
            System.err.println("!!! L\u1ed7i \u0111\u1ed3ng b\u1ed9 h\u00f3a: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void addColIfMissing(Statement stmt, String table, String col, String type) throws Exception {
        ResultSet rs = stmt.executeQuery("SHOW COLUMNS FROM " + table + " LIKE '" + col + "'");
        if (!rs.next()) {
            System.out.println("- \u0110ang th\u00eam c\u1ed9t " + col + " v\u00e0o b\u1ea3ng " + table + "...");
            stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + col + " " + type);
        }
    }
}
