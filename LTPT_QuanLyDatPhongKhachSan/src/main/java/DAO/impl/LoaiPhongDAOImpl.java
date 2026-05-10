package DAO.impl;

import DAO.LoaiPhongDAO;
import ConnectDB.DatabaseConnection;
import Entity.LoaiPhong;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoaiPhongDAOImpl extends UnicastRemoteObject implements LoaiPhongDAO {
    
    public LoaiPhongDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<LoaiPhong> getAllLoaiPhong() throws RemoteException {
        List<LoaiPhong> list = new ArrayList<>();
        String sql = "SELECT * FROM LoaiPhong";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LoaiPhong lp = new LoaiPhong();
                lp.setMaLoaiPhong(rs.getString("MaLoaiPhong"));
                lp.setTenLoai(rs.getString("TenLoai"));
                lp.setDonGia(rs.getBigDecimal("DonGia"));
                lp.setSucChua(rs.getInt("SucChua"));
                lp.setMoTa(rs.getString("MoTa"));
                list.add(lp);
            }
        } catch (SQLException e) {
            throw new RemoteException("Database error", e);
        }
        return list;
    }

    @Override
    public boolean addLoaiPhong(LoaiPhong lp) throws RemoteException {
        String sql = "INSERT INTO LoaiPhong (MaLoaiPhong, TenLoai, DonGia, SucChua, MoTa) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lp.getMaLoaiPhong());
            ps.setString(2, lp.getTenLoai());
            ps.setBigDecimal(3, lp.getDonGia());
            ps.setInt(4, lp.getSucChua());
            ps.setString(5, lp.getMoTa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("Database error", e);
        }
    }

    @Override
    public boolean updateLoaiPhong(LoaiPhong lp) throws RemoteException {
        String sql = "UPDATE LoaiPhong SET TenLoai = ?, DonGia = ?, SucChua = ?, MoTa = ? WHERE MaLoaiPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lp.getTenLoai());
            ps.setBigDecimal(2, lp.getDonGia());
            ps.setInt(3, lp.getSucChua());
            ps.setString(4, lp.getMoTa());
            ps.setString(5, lp.getMaLoaiPhong());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("Database error", e);
        }
    }

    @Override
    public boolean deleteLoaiPhong(String maLoaiPhong) throws RemoteException {
        String sql = "DELETE FROM LoaiPhong WHERE MaLoaiPhong = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLoaiPhong);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("Database error: Ensure no Rooms are using this Type", e);
        }
    }
}
