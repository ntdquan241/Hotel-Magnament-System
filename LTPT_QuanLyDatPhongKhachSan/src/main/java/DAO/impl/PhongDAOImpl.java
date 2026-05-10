package DAO.impl;

import DAO.PhongDAO;
import ConnectDB.DatabaseConnection;
import Entity.Phong;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Triển khai DAO phân tán cho quản lý Phong.
 * Sử dụng JDBC thuần để tối ưu hiệu năng v� đãảm bảo tính nhất quán.
 */
public class PhongDAOImpl extends UnicastRemoteObject implements PhongDAO {
    
    private static final Logger LOGGER = Logger.getLogger(PhongDAOImpl.class.getName());

    public PhongDAOImpl() throws RemoteException {
        super();
        ensureHiddenStatusExists();
    }

    private void ensureHiddenStatusExists() {
        String checkSql = "SELECT COUNT(*) FROM TrangThaiPhong WHERE MaTrangThai = 'DA_AN'";
        String insertSql = "INSERT INTO TrangThaiPhong (MaTrangThai, TenTrangThai) VALUES ('DA_AN', 'Đã ẩn')";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(checkSql);
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate(insertSql);
                LOGGER.log(Level.INFO, "Đã thêm trạng thái DA_AN vào DB.");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Không thể kiểm tra/thêm trạng thái DA_AN", e);
        }
    }

    @Override
    public List<Object[]> getDanhSachPhongFull() throws RemoteException {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT p.MaPhong, lp.TenLoai, ttp.TenTrangThai, p.GiaTienMotDem, p.SucChua, " +
                     "       kh.HoTen, pdp.NgayNhan, pdp.NgayTraDuKien, ttp.MaTrangThai, p.MoTa, p.Tang " +
                     "FROM Phong p " +
                     "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                     "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai " +
                     "LEFT JOIN ( " +
                     "    SELECT MaPhong, MaKhachHang, NgayNhan, NgayTraDuKien " +
                     "    FROM PhieuDatPhong " +
                     "    WHERE TinhTrang = 'DA_NHAN' " +
                     "    AND MaPhieu IN ( " +
                     "        SELECT MAX(MaPhieu) FROM PhieuDatPhong WHERE TinhTrang = 'DA_NHAN' GROUP BY MaPhong " +
                     "    ) " +
                     ") AS pdp ON p.MaPhong = pdp.MaPhong " +
                     "LEFT JOIN KhachHang kh ON pdp.MaKhachHang = kh.MaKH " +
                     "WHERE ttp.MaTrangThai <> 'DA_AN' " +
                     "ORDER BY p.Tang, p.MaPhong";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new Object[]{
                    rs.getString("MaPhong"), rs.getString("TenLoai"), rs.getString("TenTrangThai"),
                    rs.getBigDecimal("GiaTienMotDem"), rs.getInt("SucChua"), rs.getString("HoTen"),
                    rs.getDate("NgayNhan") != null ? rs.getDate("NgayNhan").toLocalDate() : null,
                    rs.getDate("NgayTraDuKien") != null ? rs.getDate("NgayTraDuKien").toLocalDate() : null,
                    rs.getString("MaTrangThai"), rs.getString("MoTa"), rs.getInt("Tang")
                });
            }
        } catch (SQLException e) {
            throw new RemoteException("L\u1ed7i DB", e);
        }
        return results;
    }

    @Override
    public Object[] getPhongByIdSimple(String maPhong) throws RemoteException {
        String sql = "SELECT p.MaPhong, lp.TenLoai, ttp.TenTrangThai, lp.DonGia, lp.SucChua, p.MoTa " +
                     "FROM Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                     "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai WHERE p.MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{rs.getString("MaPhong"), rs.getString("TenLoai"), rs.getString("TenTrangThai"),
                                        rs.getBigDecimal("DonGia"), rs.getInt("SucChua"), rs.getString("MoTa")};
                }
            }
        } catch (SQLException e) {
            throw new RemoteException("L\u1ed7i DB", e);
        }
        return null;
    }

    @Override
    public boolean updatePhongTrangThai(String maPhong, String maTrangThaiMoi) throws RemoteException {
        String sql = "UPDATE Phong SET MaTrangThai = ? WHERE MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTrangThaiMoi);
            ps.setString(2, maPhong);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("L\u1ed7i DB", e);
        }
    }

    @Override
    public boolean addPhong(Phong phong) throws RemoteException {
        String sql = "INSERT INTO Phong (MaPhong, MaTrangThai, MaLoaiPhong, MoTa, GiaTienMotDem, SucChua, Tang) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phong.getMaPhong());
            ps.setString(2, phong.getMaTrangThai());
            ps.setString(3, phong.getMaLoaiPhong());
            ps.setString(4, phong.getMoTa());
            ps.setBigDecimal(5, phong.getGiaTienMotDem());
            ps.setInt(6, phong.getSucChua());
            ps.setInt(7, phong.getTang());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("L\u1ed7i DB", e);
        }
    }

    @Override
    public List<Object[]> filterPhong(String tenTrangThai, String tenLoai, String khoangGia, String sucChuaStr) throws RemoteException {
        List<Object[]> results = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT p.MaPhong, lp.TenLoai, ttp.TenTrangThai, lp.DonGia, lp.SucChua, " +
            "       kh.HoTen, pdp.NgayNhan, pdp.NgayTraDuKien, ttp.MaTrangThai, p.MoTa " +
            "FROM Phong p " +
            "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
            "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai " +
            "LEFT JOIN ( " +
            "    SELECT MaPhong, MaKhachHang, NgayNhan, NgayTraDuKien " +
            "    FROM PhieuDatPhong " +
            "    WHERE TinhTrang = 'DA_NHAN' " +
            "    AND MaPhieu IN ( " +
            "        SELECT MAX(MaPhieu) FROM PhieuDatPhong WHERE TinhTrang = 'DA_NHAN' GROUP BY MaPhong " +
            "    ) " +
            ") AS pdp ON p.MaPhong = pdp.MaPhong " +
            "LEFT JOIN KhachHang kh ON pdp.MaKhachHang = kh.MaKH " +
            "WHERE ttp.MaTrangThai <> 'DA_AN' "
        );

        if (tenTrangThai != null && !tenTrangThai.equals("T\u1ea5t c\u1ea3")) {
            sql.append(" AND ttp.TenTrangThai = ?");
        }
        if (tenLoai != null && !tenLoai.equals("T\u1ea5t c\u1ea3")) {
            sql.append(" AND lp.TenLoai = ?");
        }
        if (sucChuaStr != null && !sucChuaStr.equals("T\u1ea5t c\u1ea3")) {
            sql.append(" AND lp.SucChua = ?");
        }
        if (khoangGia != null && !khoangGia.equals("T\u1ea5t c\u1ea3")) {
            if (khoangGia.contains("< 500")) sql.append(" AND lp.DonGia < 500000");
            else if (khoangGia.contains("500 - 1tr")) sql.append(" AND lp.DonGia BETWEEN 500000 AND 1000000");
            else if (khoangGia.contains("1tr - 2tr")) sql.append(" AND lp.DonGia BETWEEN 1000000 AND 2000000");
            else if (khoangGia.contains("> 2tr")) sql.append(" AND lp.DonGia > 2000000");
        }
        sql.append(" ORDER BY p.MaPhong");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int paramIdx = 1;
            if (tenTrangThai != null && !tenTrangThai.equals("T\u1ea5t c\u1ea3")) ps.setString(paramIdx++, tenTrangThai);
            if (tenLoai != null && !tenLoai.equals("T\u1ea5t c\u1ea3")) ps.setString(paramIdx++, tenLoai);
            if (sucChuaStr != null && !sucChuaStr.equals("T\u1ea5t c\u1ea3")) ps.setString(paramIdx++, sucChuaStr);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Object[]{
                        rs.getString("MaPhong"), rs.getString("TenLoai"), rs.getString("TenTrangThai"),
                        rs.getBigDecimal("DonGia"), rs.getInt("SucChua"), rs.getString("HoTen"),
                        rs.getDate("NgayNhan") != null ? rs.getDate("NgayNhan").toLocalDate() : null,
                        rs.getDate("NgayTraDuKien") != null ? rs.getDate("NgayTraDuKien").toLocalDate() : null,
                        rs.getString("MaTrangThai"), rs.getString("MoTa")
                    });
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i filterPhong", e);
            throw new RemoteException("L\u1ed7i DB", e);
        }
        return results;
    }

    @Override
    public List<Object[]> getDanhSachPhongTheoTrangThai(String maTrangThai) throws RemoteException {
        List<Object[]> results = new ArrayList<>();
        String sql = "SELECT p.MaPhong, lp.TenLoai, lp.DonGia, lp.SucChua FROM Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong WHERE p.MaTrangThai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTrangThai);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new Object[]{rs.getString("MaPhong"), rs.getString("TenLoai"), rs.getBigDecimal("DonGia"), rs.getInt("SucChua")});
                }
            }
        } catch (SQLException e) {
            throw new RemoteException("L\u1ed7i DB", e);
        }
        return results;
    }

    @Override
    public boolean swapRoomData(String sourceRoomId, String targetRoomId) throws RemoteException {
        String sqlGetStatus = "SELECT MaTrangThai FROM Phong WHERE MaPhong = ?";
        String sqlUpdateStatus = "UPDATE Phong SET MaTrangThai = ? WHERE MaPhong = ?";
        String sqlUpdatePhieu = "UPDATE PhieuDatPhong SET MaPhong = ? WHERE MaPhong = ? AND TinhTrang = 'DA_NHAN'";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psGet = conn.prepareStatement(sqlGetStatus);
                 PreparedStatement psUpd = conn.prepareStatement(sqlUpdateStatus);
                 PreparedStatement psPhieu = conn.prepareStatement(sqlUpdatePhieu)) {
                
                // Get current statuses
                String sourceStatus = "";
                psGet.setString(1, sourceRoomId);
                try (ResultSet rs = psGet.executeQuery()) { if (rs.next()) sourceStatus = rs.getString(1); }
                
                String targetStatus = "";
                psGet.setString(1, targetRoomId);
                try (ResultSet rs = psGet.executeQuery()) { if (rs.next()) targetStatus = rs.getString(1); }

                // Swap statuses in Phong table
                psUpd.setString(1, targetStatus);
                psUpd.setString(2, sourceRoomId);
                psUpd.executeUpdate();

                psUpd.setString(1, sourceStatus);
                psUpd.setString(2, targetRoomId);
                psUpd.executeUpdate();

                // We only need to move bookings from source to target. 
                // The UI enforces that target is an empty room, so target has no active bookings.
                psPhieu.setString(1, targetRoomId);
                psPhieu.setString(2, sourceRoomId);
                psPhieu.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                LOGGER.log(Level.SEVERE, "L\u1ed7i swapRoomData", e);
                return false;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i k\u1ebft n\u1ed1i swapRoomData", e);
            return false;
        }
    }

    @Override
    public boolean checkInPhong(String maPhong) throws RemoteException {
        return updatePhongTrangThai(maPhong, "DANG_SU_DUNG");
    }

    @Override
    public boolean checkOutPhong(String maPhong) throws RemoteException {
        return updatePhongTrangThai(maPhong, "DANG_DON_DEP");
    }

    @Override
    public boolean donDepXong(String maPhong) throws RemoteException {
        return updatePhongTrangThai(maPhong, "TRONG");
    }

    @Override
    public int donDepTatCaPhong() throws RemoteException {
        String sql = "UPDATE Phong SET MaTrangThai = 'TRONG' WHERE MaTrangThai = 'DANG_DON_DEP'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            return 0;
        }
    }

    @Override
    public int anNhieuPhong(List<String> maPhongList) throws RemoteException {
        int count = 0;
        for (String ma : maPhongList) {
            if (updatePhongTrangThai(ma, "DA_AN")) count++;
        }
        return count;
    }

    @Override
    public int khoiPhucNhieuPhong(List<String> maPhongList) throws RemoteException {
        int count = 0;
        for (String ma : maPhongList) {
            if (updatePhongTrangThai(ma, "TRONG")) count++;
        }
        return count;
    }

    @Override
    public List<String> getDanhSachTenLoaiPhong() throws RemoteException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT TenLoai FROM LoaiPhong ORDER BY TenLoai";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString("TenLoai"));
        } catch (SQLException e) {}
        return list;
    }

    @Override
    public String getMaLoaiPhongByTen(String tenLoai) throws RemoteException {
        String sql = "SELECT MaLoaiPhong FROM LoaiPhong WHERE TenLoai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenLoai);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("MaLoaiPhong");
            }
        } catch (SQLException e) {}
        return null;
    }

    @Override
    public BigDecimal getDonGiaApDung(String maPhong, LocalDate ngayCheckin) throws RemoteException {
        String sql = "SELECT lp.DonGia FROM Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong WHERE p.MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal("DonGia");
            }
        } catch (SQLException e) {}
        return BigDecimal.ZERO;
    }

    @Override
    public boolean updatePhong(String maPhong, String maLoaiPhong, BigDecimal giaTien, int sucChua, String moTa, int tang) throws RemoteException {
        String sql = "UPDATE Phong SET MaLoaiPhong = ?, GiaTienMotDem = ?, SucChua = ?, MoTa = ?, Tang = ? WHERE MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLoaiPhong);
            ps.setBigDecimal(2, giaTien);
            ps.setInt(3, sucChua);
            ps.setString(4, moTa);
            ps.setInt(5, tang);
            ps.setString(6, maPhong);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("L\u1ed7i DB", e);
        }
    }

    @Override
    public boolean deletePhongPermanently(String maPhong) throws RemoteException {
        String sql = "DELETE FROM Phong WHERE MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public int xoaTatCaPhongAn() throws RemoteException {
        String sql = "DELETE FROM Phong WHERE MaTrangThai = 'DA_AN'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            return 0;
        }
    }

    @Override
    public Map<String, Integer> getTinhTrangPhong() throws RemoteException {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT ttp.TenTrangThai, COUNT(p.MaPhong) as SoLuong FROM Phong p JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai WHERE p.MaTrangThai <> 'DA_AN' GROUP BY ttp.TenTrangThai";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("TenTrangThai"), rs.getInt("SoLuong"));
            }
        } catch (SQLException e) {
            throw new RemoteException("L\u1ed7i DB", e);
        }
        return map;
    }
    @Override
    public int countByStatus(String status) throws RemoteException {
        String sql = "SELECT COUNT(*) FROM Phong WHERE MaTrangThai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i countByStatus", e);
        }
        return 0;
    }

    @Override
    public Map<String, Integer> getTanSuatDatPhong() throws RemoteException {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT MaPhong, COUNT(MaPhieu) as SoLuot FROM PhieuDatPhong GROUP BY MaPhong";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("MaPhong"), rs.getInt("SoLuot"));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi getTanSuatDatPhong", e);
        }
        return map;
    }

    @Override
    public boolean checkOutMultiple(List<String> maPhongList) throws RemoteException {
        if (maPhongList == null || maPhongList.isEmpty()) return true;
        String sql = "UPDATE Phong SET MaTrangThai = 'DANG_DON_DEP' WHERE MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            for (String ma : maPhongList) {
                ps.setString(1, ma);
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi checkOutMultiple", e);
            return false;
        }
    }

    @Override
    public List<Phong> getAllPhong() throws RemoteException {
        List<Phong> list = new ArrayList<>();
        String sql = "SELECT * FROM Phong";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Phong p = new Phong();
                p.setMaPhong(rs.getString("MaPhong"));
                p.setMaTrangThai(rs.getString("MaTrangThai"));
                p.setMaLoaiPhong(rs.getString("MaLoaiPhong"));
                p.setMoTa(rs.getString("MoTa"));
                p.setGiaTienMotDem(rs.getBigDecimal("GiaTienMotDem"));
                p.setSucChua(rs.getInt("SucChua"));
                p.setTang(rs.getInt("Tang"));
                list.add(p);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi getAllPhong", e);
        }
        return list;
    }

    @Override
    public boolean deletePhong(String maPhong) throws RemoteException {
        return deletePhongPermanently(maPhong);
    }

    @Override
    public Phong getPhongById(String maPhong) throws RemoteException {
        String sql = "SELECT * FROM Phong WHERE MaPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Phong p = new Phong();
                    p.setMaPhong(rs.getString("MaPhong"));
                    p.setMaTrangThai(rs.getString("MaTrangThai"));
                    p.setMaLoaiPhong(rs.getString("MaLoaiPhong"));
                    p.setMoTa(rs.getString("MoTa"));
                    p.setGiaTienMotDem(rs.getBigDecimal("GiaTienMotDem"));
                    p.setSucChua(rs.getInt("SucChua"));
                    p.setTang(rs.getInt("Tang"));
                    return p;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi getPhongById", e);
        }
        return null;
    }
}
