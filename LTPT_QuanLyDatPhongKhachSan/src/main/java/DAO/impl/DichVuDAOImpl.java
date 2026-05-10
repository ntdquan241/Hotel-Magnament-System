package DAO.impl;

import DAO.DichVuDAO;
import Entity.DichVu;
import Util.EntityManagerFactoryUtil;
import ConnectDB.DatabaseConnection;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Triển khai DAO phân tán cho quản lý Dịch Vụ.
 * Hỗ trợ cả Hibernate (Entity) v\u00e0 JDBC (truy vấn linh hoạt).
 */
public class DichVuDAOImpl extends UnicastRemoteObject implements DichVuDAO {
    
    private static final Logger LOGGER = Logger.getLogger(DichVuDAOImpl.class.getName());

    public DichVuDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<DichVu> getAllActiveDichVu() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            TypedQuery<DichVu> query = em.createQuery("FROM DichVu d WHERE d.trangThai = enums.TrangThaiDichVu.HOAT_DONG", DichVu.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<DichVu> getAllNonHiddenDichVu() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            TypedQuery<DichVu> query = em.createQuery("FROM DichVu d", DichVu.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<DichVu> getAllHiddenDichVu() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            TypedQuery<DichVu> query = em.createQuery("FROM DichVu d WHERE d.trangThai = enums.TrangThaiDichVu.NGUNG", DichVu.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public DichVu getDichVuById(String maDV) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.find(DichVu.class, maDV);
        } finally {
            em.close();
        }
    }

    @Override
    public List<DichVu> searchDichVu(String keyword) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            TypedQuery<DichVu> query = em.createQuery("FROM DichVu d WHERE (LOWER(d.tenDV) LIKE :kw OR LOWER(d.maDV) LIKE :kw)", DichVu.class);
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean addDichVu(DichVu dichVu) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(dichVu);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "L\u1ed7i th\u00eam DichVu", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateDichVu(DichVu dichVu) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(dichVu);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt DichVu", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateTrangThaiDichVu(String maDV, String trangThaiMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            DichVu dv = em.find(DichVu.class, maDV);
            if (dv != null) {
                enums.TrangThaiDichVu stt = "Ho\u1ea1t \u0111\u1ed9ng".equalsIgnoreCase(trangThaiMoi) || "HOAT_DONG".equalsIgnoreCase(trangThaiMoi) 
                                            ? enums.TrangThaiDichVu.HOAT_DONG : enums.TrangThaiDichVu.NGUNG;
                dv.setTrangThai(stt);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt tr\u1ea1ng th\u00e1i DichVu", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean deleteDichVu(String maDV) throws RemoteException, SQLException {
        return updateTrangThaiDichVu(maDV, "NGUNG");
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> getTopDichVuSuDungNhieuNhat(int limit) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String sql = "SELECT dv.TenDV, SUM(ct.SoLuong) as TongSoLuong FROM ChiTietDichVu ct " +
                         "JOIN DichVu dv ON ct.MaDV = dv.MaDV GROUP BY dv.MaDV, dv.TenDV ORDER BY TongSoLuong DESC";
            Query query = em.createNativeQuery(sql).setMaxResults(limit);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    // CÁC PHƯƠNG THỨC MỚI (JDBC logic)
    // â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    @Override
    public List<Object[]> getAllDichVu() throws RemoteException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT dv.MaDV, dv.TenDV, dv.DonGia, ldv.MaLoaiDV, ldv.TenLoaiDV, dv.TrangThai, dv.MoTa " +
                     "FROM DichVu dv JOIN LoaiDichVu ldv ON dv.MaLoaiDV = ldv.MaLoaiDV ORDER BY dv.MaDV";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString("MaDV"), rs.getString("TenDV"), rs.getBigDecimal("DonGia"),
                                    rs.getString("MaLoaiDV"), rs.getString("TenLoaiDV"), rs.getString("TrangThai"), rs.getString("MoTa")});
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i JDBC getAllDichVu", e);
        }
        return list;
    }

    @Override
    public List<Object[]> searchDichVu(String keyword, String maLoaiDV) throws RemoteException {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT dv.MaDV, dv.TenDV, dv.DonGia, ldv.MaLoaiDV, ldv.TenLoaiDV, dv.TrangThai, dv.MoTa " +
                                             "FROM DichVu dv JOIN LoaiDichVu ldv ON dv.MaLoaiDV = ldv.MaLoaiDV WHERE 1=1");
        if (keyword != null && !keyword.isEmpty()) sql.append(" AND (dv.MaDV LIKE ? OR dv.TenDV LIKE ?)");
        if (maLoaiDV != null && !maLoaiDV.equals("ALL")) sql.append(" AND dv.MaLoaiDV = ?");
        sql.append(" ORDER BY dv.MaDV");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (keyword != null && !keyword.isEmpty()) {
                ps.setString(idx++, "%" + keyword + "%");
                ps.setString(idx++, "%" + keyword + "%");
            }
            if (maLoaiDV != null && !maLoaiDV.equals("ALL")) ps.setString(idx, maLoaiDV);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{rs.getString("MaDV"), rs.getString("TenDV"), rs.getBigDecimal("DonGia"),
                                    rs.getString("MaLoaiDV"), rs.getString("TenLoaiDV"), rs.getString("TrangThai"), rs.getString("MoTa")});
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i JDBC searchDichVu", e);
        }
        return list;
    }

    @Override
    public boolean isMaDVExists(String maDV) throws RemoteException {
        String sql = "SELECT 1 FROM DichVu WHERE MaDV = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDV);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i JDBC isMaDVExists", e);
        }
        return false;
    }

    @Override
    public boolean addDichVu(String maDV, String tenDV, BigDecimal donGia, String maLoaiDV, String trangThai, String moTa) throws RemoteException {
        String sql = "INSERT INTO DichVu (MaDV, TenDV, DonGia, MaLoaiDV, TrangThai, MoTa) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDV); ps.setString(2, tenDV); ps.setBigDecimal(3, donGia);
            ps.setString(4, maLoaiDV); ps.setString(5, trangThai); ps.setString(6, moTa);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i JDBC addDichVu", e);
        }
        return false;
    }

    @Override
    public boolean updateDichVu(String maDV, String tenDV, BigDecimal donGia, String maLoaiDV, String trangThai, String moTa) throws RemoteException {
        String sql = "UPDATE DichVu SET TenDV=?, DonGia=?, MaLoaiDV=?, TrangThai=?, MoTa=? WHERE MaDV=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDV); ps.setBigDecimal(2, donGia); ps.setString(3, maLoaiDV);
            ps.setString(4, trangThai); ps.setString(5, moTa); ps.setString(6, maDV);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i JDBC updateDichVu", e);
        }
        return false;
    }

    @Override
    public List<String[]> getAllLoaiDichVu() throws RemoteException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT MaLoaiDV, TenLoaiDV FROM LoaiDichVu ORDER BY MaLoaiDV";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("MaLoaiDV"), rs.getString("TenLoaiDV")});
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i JDBC getAllLoaiDichVu", e);
        }
        return list;
    }
    @Override
    public int countActive() throws RemoteException {
        String sql = "SELECT COUNT(*) FROM DichVu WHERE TrangThai = 'Ho\u1ea1t \u0111\u1ed9ng' OR TrangThai = 'HOAT_DONG'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i countActive", e);
        }
        return 0;
    }
}
