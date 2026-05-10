package DAO.impl;

import DAO.ChiTietDichVuDAO;
import Entity.ChiTietDichVu;
import Entity.ChiTietDichVuId;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Triển khai DAO phân tán cho quản lý Chi Tiết Dịch Vụ.
 */
public class ChiTietDichVuDAOImpl extends UnicastRemoteObject implements ChiTietDichVuDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(ChiTietDichVuDAOImpl.class.getName());

    public ChiTietDichVuDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public boolean add(ChiTietDichVu ctdv) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(ctdv);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i th\u00eam chi ti\u1ebft d\u1ecbch v\u1ee5", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<ChiTietDichVu> getChiTietByMaHD(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT c FROM ChiTietDichVu c WHERE c.maHD = :maHD";
            return em.createQuery(jpql, ChiTietDichVu.class).setParameter("maHD", maHD).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public BigDecimal calculateTotal(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT SUM(c.soLuong * c.donGia) FROM ChiTietDichVu c WHERE c.maHD = :maHD";
            Object result = em.createQuery(jpql).setParameter("maHD", maHD).getSingleResult();
            if (result == null) return BigDecimal.ZERO;
            if (result instanceof BigDecimal) return (BigDecimal) result;
            return new BigDecimal(((Number) result).doubleValue());
        } finally {
            em.close();
        }
    }

    @Override
    public ChiTietDichVu getByMaHDAndMaDV(String maHD, String maDV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT c FROM ChiTietDichVu c WHERE c.maHD = :maHD AND c.maDV = :maDV ORDER BY c.thoiGianSuDung DESC";
            List<ChiTietDichVu> results = em.createQuery(jpql, ChiTietDichVu.class)
                                            .setParameter("maHD", maHD)
                                            .setParameter("maDV", maDV)
                                            .setMaxResults(1)
                                            .getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateSoLuong(String maHD, String maDV, int newSoLuong, LocalDateTime thoiGian) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Tìm bản ghi mới nhất để cập nhật (Stacking)
            String jpql = "SELECT c FROM ChiTietDichVu c WHERE c.maHD = :maHD AND c.maDV = :maDV ORDER BY c.thoiGianSuDung DESC";
            List<ChiTietDichVu> results = em.createQuery(jpql, ChiTietDichVu.class)
                                            .setParameter("maHD", maHD)
                                            .setParameter("maDV", maDV)
                                            .setMaxResults(1)
                                            .getResultList();
            
            if (!results.isEmpty()) {
                ChiTietDichVu ctdv = results.get(0);
                ctdv.setSoLuong(newSoLuong);
                ctdv.setThoiGianSuDung(thoiGian);
                em.merge(ctdv);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt s\u1ed1 l\u01b0\u1ee3ng d\u1ecbch v\u1ee5: " + maHD + ", " + maDV, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean addOrStackService(String maHD, String maDV, int soLuongThem, BigDecimal donGia) throws RemoteException {
        ChiTietDichVu existing = getByMaHDAndMaDV(maHD, maDV);
        if (existing != null) {
            return updateSoLuong(maHD, maDV, existing.getSoLuong() + soLuongThem, LocalDateTime.now());
        } else {
            ChiTietDichVu ctdv = new ChiTietDichVu();
            ctdv.setMaHD(maHD);
            ctdv.setMaDV(maDV);
            ctdv.setSoLuong(soLuongThem);
            ctdv.setDonGia(donGia);
            ctdv.setThoiGianSuDung(LocalDateTime.now());
            return add(ctdv);
        }
    }
}
