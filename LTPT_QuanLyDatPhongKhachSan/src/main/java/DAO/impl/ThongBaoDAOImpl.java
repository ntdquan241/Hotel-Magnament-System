package DAO.impl;

import DAO.ThongBaoDAO;
import ConnectDB.DatabaseConnection;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ThongBaoDAOImpl extends UnicastRemoteObject implements ThongBaoDAO {
    
    public ThongBaoDAOImpl() throws RemoteException {
        super();
    }

    // Tính năng: Ghi nhận thông báo hệ thống mới
    @Override
    public boolean logAction(String maNV, String noiDung, String mucDo) throws RemoteException {
        String sql = "INSERT INTO ThongBao (MaNV, NoiDung, ThoiGian, MucDoUuTien) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, maNV);
            stmt.setString(2, noiDung);
            stmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            stmt.setString(4, mucDo); 
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // Tính năng: Lấy danh sách 5 thông báo mới nhất
    @Override
    public List<String[]> getDanhSachThongBao() throws RemoteException {
        List<String[]> thongBao = new ArrayList<>();
        String sql = "SELECT MaNV, NoiDung, ThoiGian, MucDoUuTien FROM ThongBao ORDER BY ThoiGian DESC LIMIT 5";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                thongBao.add(new String[]{
                    rs.getString("NoiDung"), rs.getString("MucDoUuTien"), 
                    rs.getString("MaNV"), rs.getTimestamp("ThoiGian").toString()
                });
            }
        } catch (SQLException e) {}
        return thongBao;
    }
}
