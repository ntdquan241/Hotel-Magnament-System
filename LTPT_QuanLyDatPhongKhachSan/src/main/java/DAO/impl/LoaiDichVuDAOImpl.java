package DAO.impl;

import DAO.LoaiDichVuDAO;
import ConnectDB.DatabaseConnection;
import Entity.LoaiDichVu;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoaiDichVuDAOImpl extends UnicastRemoteObject implements LoaiDichVuDAO {
    
    public LoaiDichVuDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<LoaiDichVu> getAllLoaiDichVu() throws RemoteException {
        List<LoaiDichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM LoaiDichVu";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LoaiDichVu ldv = new LoaiDichVu();
                ldv.setMaLoaiDV(rs.getString("MaLoaiDV"));
                ldv.setTenLoaiDV(rs.getString("TenLoaiDV"));
                list.add(ldv);
            }
        } catch (SQLException e) {
            throw new RemoteException("Database error", e);
        }
        return list;
    }

    @Override
    public boolean addLoaiDichVu(LoaiDichVu ldv) throws RemoteException {
        String sql = "INSERT INTO LoaiDichVu (MaLoaiDV, TenLoaiDV) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ldv.getMaLoaiDV());
            ps.setString(2, ldv.getTenLoaiDV());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("Database error", e);
        }
    }

    @Override
    public boolean updateLoaiDichVu(LoaiDichVu ldv) throws RemoteException {
        String sql = "UPDATE LoaiDichVu SET TenLoaiDV = ? WHERE MaLoaiDV = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ldv.getTenLoaiDV());
            ps.setString(2, ldv.getMaLoaiDV());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("Database error", e);
        }
    }

    @Override
    public boolean deleteLoaiDichVu(String maLoaiDV) throws RemoteException {
        String sql = "DELETE FROM LoaiDichVu WHERE MaLoaiDV = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLoaiDV);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("Database error: Ensure no Services are using this Type", e);
        }
    }
}
