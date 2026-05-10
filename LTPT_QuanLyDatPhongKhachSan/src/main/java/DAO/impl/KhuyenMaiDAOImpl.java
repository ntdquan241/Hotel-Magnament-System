package DAO.impl;

import DAO.KhuyenMaiDAO;
import Entity.KhuyenMai;
import Util.EntityManagerFactoryUtil;
import ConnectDB.DatabaseConnection;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhuyenMaiDAOImpl extends UnicastRemoteObject implements KhuyenMaiDAO {

    public KhuyenMaiDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<KhuyenMai> getAllKhuyenMaiEntity() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.createQuery("FROM KhuyenMai", KhuyenMai.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<KhuyenMai> getFilteredKhuyenMai(String tuKhoa, String loai, String trangThai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("FROM KhuyenMai k WHERE 1=1");
            if (tuKhoa != null && !tuKhoa.isEmpty()) jpql.append(" AND (k.maKhuyenMai LIKE :tk OR k.tenKM LIKE :tk)");
            if (loai != null && !loai.equals("ALL")) jpql.append(" AND k.loaiKhuyenMai = :loai");
            if (trangThai != null && !trangThai.equals("ALL")) jpql.append(" AND k.trangThai = :stt");
            
            TypedQuery<KhuyenMai> query = em.createQuery(jpql.toString(), KhuyenMai.class);
            if (tuKhoa != null && !tuKhoa.isEmpty()) query.setParameter("tk", "%" + tuKhoa + "%");
            if (loai != null && !loai.equals("ALL")) query.setParameter("loai", loai);
            if (trangThai != null && !trangThai.equals("ALL")) {
                try {
                    query.setParameter("stt", enums.TrangThaiKhuyenMai.valueOf(trangThai));
                } catch(IllegalArgumentException e) {
                    if (trangThai.equalsIgnoreCase("Đang diễn ra")) query.setParameter("stt", enums.TrangThaiKhuyenMai.DANG_DIEN_RA);
                    else if (trangThai.equalsIgnoreCase("Sắp diễn ra")) query.setParameter("stt", enums.TrangThaiKhuyenMai.SAP_DIEN_RA);
                    else if (trangThai.equalsIgnoreCase("Đã kết thúc")) query.setParameter("stt", enums.TrangThaiKhuyenMai.DA_KET_THUC);
                    else if (trangThai.equalsIgnoreCase("Đã ẩn")) query.setParameter("stt", enums.TrangThaiKhuyenMai.DA_AN);
                    else query.setParameter("stt", enums.TrangThaiKhuyenMai.DANG_DIEN_RA);
                }
            }
            
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public String generateSmartMaKM() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String lastMa = em.createQuery("SELECT k.maKhuyenMai FROM KhuyenMai k ORDER BY k.maKhuyenMai DESC", String.class)
                             .setMaxResults(1)
                             .getSingleResult();
            int nextId = Integer.parseInt(lastMa.substring(2)) + 1;
            return String.format("KM%03d", nextId);
        } catch (Exception e) {
            return "KM001";
        } finally {
            em.close();
        }
    }

    @Override
    public boolean addKhuyenMaiEntity(KhuyenMai km) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(km);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateKhuyenMaiEntity(KhuyenMai km) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(km);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean anKhuyenMai(String maKhuyenMai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            KhuyenMai km = em.find(KhuyenMai.class, maKhuyenMai);
            if (km != null) {
                km.setTrangThai(enums.TrangThaiKhuyenMai.DA_AN);
                tx.commit();
                return true;
            }
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public KhuyenMai getKhuyenMaiById(String maKM) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.find(KhuyenMai.class, maKM);
        } finally {
            em.close();
        }
    }

    @Override
    public KhuyenMai getKhuyenMaiTotNhat(BigDecimal tongTienHoaDon) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            List<KhuyenMai> activeKMs = em.createQuery("SELECT k FROM KhuyenMai k WHERE k.trangThai = :stt", KhuyenMai.class)
                                          .setParameter("stt", enums.TrangThaiKhuyenMai.DANG_DIEN_RA)
                                          .getResultList();
            KhuyenMai bestPromo = null;
            double maxDiscountAmount = 0.0;
            for (KhuyenMai km : activeKMs) {
                double discount = 0;
                String chietKhauStr = km.getChietKhau();
                if (chietKhauStr.contains("%")) {
                    double phanTram = Double.parseDouble(chietKhauStr.replace("%", "")) / 100.0;
                    discount = tongTienHoaDon.doubleValue() * phanTram;
                } else {
                    discount = Double.parseDouble(chietKhauStr);
                }
                if (discount > maxDiscountAmount) {
                    maxDiscountAmount = discount;
                    bestPromo = km;
                }
            }
            return bestPromo;
        } finally {
            em.close();
        }
    }

    // --- JDBC methods ---
    @Override
    public List<Object[]> getAllKhuyenMai() throws RemoteException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT MaKhuyenMai, TenKM, ChietKhau, LoaiKhuyenMai, NgayBatDau, NgayKetThuc, TrangThai, MoTa FROM KhuyenMai";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                                    rs.getDate(5), rs.getDate(6), rs.getString(7), rs.getString(8)});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public List<Object[]> searchKhuyenMai(String keyword, String trangThai) throws RemoteException {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT MaKhuyenMai, TenKM, ChietKhau, LoaiKhuyenMai, NgayBatDau, NgayKetThuc, TrangThai, MoTa FROM KhuyenMai WHERE 1=1");
        if (keyword != null && !keyword.isEmpty()) sql.append(" AND (MaKhuyenMai LIKE ? OR TenKM LIKE ?)");
        if (trangThai != null && !trangThai.equals("ALL")) sql.append(" AND TrangThai = ?");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (keyword != null && !keyword.isEmpty()) {
                ps.setString(idx++, "%" + keyword + "%");
                ps.setString(idx++, "%" + keyword + "%");
            }
            if (trangThai != null && !trangThai.equals("ALL")) ps.setString(idx, trangThai);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                                    rs.getDate(5), rs.getDate(6), rs.getString(7), rs.getString(8)});
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public boolean isMaKMExists(String maKM) throws RemoteException {
        String sql = "SELECT 1 FROM KhuyenMai WHERE MaKhuyenMai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKM);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    @Override
    public boolean addKhuyenMai(String maKM, String tenKM, String chietKhau, String loaiKM, String ngayBatDau, String ngayKetThuc, String trangThai, String moTa) throws RemoteException {
        String sql = "INSERT INTO KhuyenMai (MaKhuyenMai, TenKM, ChietKhau, LoaiKhuyenMai, NgayBatDau, NgayKetThuc, TrangThai, MoTa) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKM); ps.setString(2, tenKM); ps.setString(3, chietKhau);
            ps.setString(4, loaiKM); ps.setDate(5, java.sql.Date.valueOf(ngayBatDau));
            ps.setDate(6, java.sql.Date.valueOf(ngayKetThuc)); ps.setString(7, trangThai); ps.setString(8, moTa);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean updateKhuyenMai(String maKM, String tenKM, String chietKhau, String loaiKM, String ngayBatDau, String ngayKetThuc, String trangThai, String moTa) throws RemoteException {
        String sql = "UPDATE KhuyenMai SET TenKM=?, ChietKhau=?, LoaiKhuyenMai=?, NgayBatDau=?, NgayKetThuc=?, TrangThai=?, MoTa=? WHERE MaKhuyenMai=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenKM); ps.setString(2, chietKhau); ps.setString(3, loaiKM);
            ps.setDate(4, java.sql.Date.valueOf(ngayBatDau)); ps.setDate(5, java.sql.Date.valueOf(ngayKetThuc));
            ps.setString(6, trangThai); ps.setString(7, moTa); ps.setString(8, maKM);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean deleteKhuyenMai(String maKM) throws RemoteException {
        String sql = "DELETE FROM KhuyenMai WHERE MaKhuyenMai = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKM);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
