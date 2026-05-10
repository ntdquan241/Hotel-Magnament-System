package DAO.impl;

import DAO.ThongKeDAO;
import Util.EntityManagerFactoryUtil;
import ConnectDB.DatabaseConnection;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.util.*;

/**
 * Triển khai DAO phân tán cho hệ thống Thống Kê.
 */
public class ThongKeDAOImpl extends UnicastRemoteObject implements ThongKeDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(ThongKeDAOImpl.class.getName());

    public ThongKeDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public Map<String, BigDecimal> getDoanhThuTheoThang(int nam) throws RemoteException {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) result.put("T" + i, BigDecimal.ZERO);
        String sql = "SELECT MONTH(NgayLap) AS Thang, SUM(TongTien) AS DoanhThu FROM HoaDon WHERE YEAR(NgayLap) = ? AND TrangThai = 'DA_THANH_TOAN' GROUP BY MONTH(NgayLap) ORDER BY Thang";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put("T" + rs.getInt("Thang"), rs.getBigDecimal("DoanhThu"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i JDBC getDoanhThuTheoThang", e);
        }
        return result;
    }

    @Override
    public Map<String, BigDecimal> getDoanhThuTheoNam(int soNamGanNhat) throws RemoteException {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        String sql = "SELECT YEAR(NgayLap) AS Nam, SUM(TongTien) AS DoanhThu FROM HoaDon WHERE TrangThai = 'DA_THANH_TOAN' GROUP BY YEAR(NgayLap) ORDER BY Nam DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soNamGanNhat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(String.valueOf(rs.getInt("Nam")), rs.getBigDecimal("DoanhThu"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i JDBC getDoanhThuTheoNam", e);
        }
        return result;
    }

    @Override
    public Map<String, BigDecimal> getDoanhThuTheoNam() throws RemoteException {
        return getDoanhThuTheoNam(10);
    }

    @Override
    public Map<String, Integer> getTopPhongDuocThue(int limit) throws RemoteException {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT MaPhong, COUNT(*) AS SoLuot FROM ChiTietHoaDon GROUP BY MaPhong ORDER BY SoLuot DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("MaPhong"), rs.getInt("SoLuot"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i JDBC getTopPhongDuocThue", e);
        }
        return result;
    }

    @Override
    public Map<String, Integer> getTopDichVuSuDung(int limit) throws RemoteException {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT dv.TenDV, SUM(ctdv.SoLuong) AS TongSL FROM ChiTietDichVu ctdv JOIN DichVu dv ON ctdv.MaDV = dv.MaDV GROUP BY dv.TenDV ORDER BY TongSL DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("TenDV"), rs.getInt("TongSL"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i JDBC getTopDichVuSuDung", e);
        }
        return result;
    }

    @Override
    public Map<String, BigDecimal> getDoanhThuTheoLoaiPhong(int thang, int nam) throws RemoteException {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        String sql = "SELECT lp.TenLoai, SUM(cthd.ThanhTien) AS DoanhThu FROM ChiTietHoaDon cthd " +
                     "JOIN Phong p ON cthd.MaPhong = p.MaPhong JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                     "JOIN HoaDon hd ON cthd.MaHD = hd.MaHD WHERE MONTH(hd.NgayLap) = ? AND YEAR(hd.NgayLap) = ? AND hd.TrangThai = 'DA_THANH_TOAN' " +
                     "GROUP BY lp.TenLoai";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, thang); ps.setInt(2, nam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("TenLoai"), rs.getBigDecimal("DoanhThu"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i JDBC getDoanhThuTheoLoaiPhong", e);
        }
        return result;
    }

    @Override
    public Map<String, Object> getTongQuanThongKe() throws RemoteException {
        Map<String, Object> result = new HashMap<>();
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            result.put("tongPhong", ((Number) em.createNativeQuery("SELECT COUNT(*) FROM Phong").getSingleResult()).intValue());
            result.put("phongDangDung", ((Number) em.createNativeQuery("SELECT COUNT(*) FROM Phong WHERE MaTrangThai = 'DSD'").getSingleResult()).intValue());
            result.put("doanhThuNgay", em.createNativeQuery("SELECT COALESCE(SUM(TongTien), 0) FROM HoaDon WHERE DATE(NgayLap) = CURDATE() AND TrangThai = 'DA_THANH_TOAN'").getSingleResult());
            result.put("checkInNgay", ((Number) em.createNativeQuery("SELECT COUNT(*) FROM PhieuDatPhong WHERE NgayNhan = CURDATE()").getSingleResult()).intValue());
            result.put("checkOutNgay", ((Number) em.createNativeQuery("SELECT COUNT(*) FROM HoaDon WHERE DATE(NgayLap) = CURDATE()").getSingleResult()).intValue());
        } catch (Exception e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i getTongQuanThongKe", e);
        } finally {
            em.close();
        }
        return result;
    }

    @Override
    public List<Object[]> getTopLoaiPhong(int limit) throws RemoteException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT lp.TenLoai, COUNT(cthd.MaPhong) AS SoLuot, SUM(cthd.ThanhTien) AS DoanhThu " +
                     "FROM ChiTietHoaDon cthd JOIN Phong p ON cthd.MaPhong = p.MaPhong JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                     "GROUP BY lp.TenLoai ORDER BY SoLuot DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getString("TenLoai"), rs.getInt("SoLuot"), rs.getBigDecimal("DoanhThu")});
                }
            }
        } catch (SQLException e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i JDBC getTopLoaiPhong", e);
        }
        return list;
    }

    @Override
    public Object[] getTongQuanThang(int thang, int nam) throws RemoteException {
        String sql = "SELECT COUNT(*) AS SoHD, COALESCE(SUM(TongTien),0) AS TongTien, COALESCE(SUM(TienPhong),0) AS TienPhong, " +
                     "COALESCE(SUM(TienDichVu),0) AS TienDichVu, COALESCE(SUM(TienGiam),0) AS TienGiam, COALESCE(SUM(ThueVAT),0) AS ThueVAT " +
                     "FROM HoaDon WHERE MONTH(NgayLap) = ? AND YEAR(NgayLap) = ? AND TrangThai = 'DA_THANH_TOAN'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, thang); ps.setInt(2, nam);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{rs.getInt("SoHD"), rs.getBigDecimal("TongTien"), rs.getBigDecimal("TienPhong"),
                                        rs.getBigDecimal("TienDichVu"), rs.getBigDecimal("TienGiam"), rs.getBigDecimal("ThueVAT")};
                }
            }
        } catch (SQLException e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i JDBC getTongQuanThang", e);
        }
        return new Object[]{0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO};
    }

    @Override
    public List<Integer> getAvailableYears() throws RemoteException {
        List<Integer> years = new ArrayList<>();
        String sql = "SELECT DISTINCT YEAR(NgayLap) AS Nam FROM HoaDon ORDER BY Nam DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) years.add(rs.getInt("Nam"));
        } catch (SQLException e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i JDBC getAvailableYears", e);
        }
        if (years.isEmpty()) years.add(java.time.LocalDate.now().getYear());
        return years;
    }
}
