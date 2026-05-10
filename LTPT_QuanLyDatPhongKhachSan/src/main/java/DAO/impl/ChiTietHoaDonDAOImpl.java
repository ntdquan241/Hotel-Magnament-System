package DAO.impl;

import DAO.ChiTietHoaDonDAO;
import Entity.ChiTietHoaDon;
import Entity.ChiTietHoaDonId;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.List;

public class ChiTietHoaDonDAOImpl extends UnicastRemoteObject implements ChiTietHoaDonDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(ChiTietHoaDonDAOImpl.class.getName());

    public ChiTietHoaDonDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public boolean addChiTiet(ChiTietHoaDon cthd) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(cthd);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i th\u00eam chi ti\u1ebft h\u00f3a \u0111\u01a1n", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public String findActiveMaHDByMaPhong(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String sql = "SELECT hd.MaHD FROM HoaDon hd JOIN ChiTietHoaDon cthd ON hd.MaHD = cthd.MaHD " +
                         "WHERE cthd.MaPhong = :maPhong AND hd.TrangThai = 'CHUA_THANH_TOAN' " +
                         "ORDER BY hd.NgayLap DESC";
            List<String> results = em.createNativeQuery(sql)
                                     .setParameter("maPhong", maPhong)
                                     .getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally {
            em.close();
        }
    }

    @Override
    public List<ChiTietHoaDon> getChiTietByMaHD(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.createQuery("SELECT c FROM ChiTietHoaDon c WHERE c.maHD = :maHD", ChiTietHoaDon.class)
                     .setParameter("maHD", maHD)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateChiTietOnCheckout(String maHD, String maPhong, BigDecimal thanhTienMoi, LocalDateTime ngayTraMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            String jpql = "SELECT c FROM ChiTietHoaDon c WHERE c.maHD = :maHD AND c.maPhong = :maPhong ORDER BY c.ngayNhanPhong DESC";
            List<ChiTietHoaDon> results = em.createQuery(jpql, ChiTietHoaDon.class)
                                            .setParameter("maHD", maHD)
                                            .setParameter("maPhong", maPhong)
                                            .setMaxResults(1)
                                            .getResultList();
            
            if (!results.isEmpty()) {
                ChiTietHoaDon cthd = results.get(0);
                cthd.setThanhTien(thanhTienMoi);
                cthd.setNgayTraPhong(ngayTraMoi);
                em.merge(cthd);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt chi ti\u1ebft h\u00f3a \u0111\u01a1n khi checkout", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public ChiTietHoaDon getChiTietByMaHDAndMaPhong(String maHD, String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT c FROM ChiTietHoaDon c WHERE c.maHD = :maHD AND c.maPhong = :maPhong ORDER BY c.ngayNhanPhong DESC";
            List<ChiTietHoaDon> results = em.createQuery(jpql, ChiTietHoaDon.class)
                                            .setParameter("maHD", maHD)
                                            .setParameter("maPhong", maPhong)
                                            .setMaxResults(1)
                                            .getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateMaPhong(String maHD, String maPhongCu, String maPhongMoi, BigDecimal donGiaMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            String jpql = "SELECT c FROM ChiTietHoaDon c WHERE c.maHD = :maHD AND c.maPhong = :maPhongCu ORDER BY c.ngayNhanPhong DESC";
            List<ChiTietHoaDon> results = em.createQuery(jpql, ChiTietHoaDon.class)
                                            .setParameter("maHD", maHD)
                                            .setParameter("maPhongCu", maPhongCu)
                                            .setMaxResults(1)
                                            .getResultList();
            
            if (!results.isEmpty()) {
                ChiTietHoaDon cthd = results.get(0);
                // JPA doesn't support changing primary key easily, so we delete and recreate
                em.remove(cthd);
                em.flush();
                
                ChiTietHoaDon newCthd = new ChiTietHoaDon();
                newCthd.setMaHD(maHD);
                newCthd.setMaPhong(maPhongMoi);
                newCthd.setNgayNhanPhong(cthd.getNgayNhanPhong());
                newCthd.setNgayTraPhong(cthd.getNgayTraPhong());
                newCthd.setDonGiaPhong(donGiaMoi);
                newCthd.setThanhTien(cthd.getThanhTien());
                
                em.persist(newCthd);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt m\u00e3 ph\u00f2ng trong chi ti\u1ebft h\u00f3a \u0111\u01a1n", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<ChiTietHoaDon> getChiTietHoaDonGanDay(int topN) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.createQuery("SELECT c FROM ChiTietHoaDon c ORDER BY c.ngayNhanPhong DESC", ChiTietHoaDon.class)
                     .setMaxResults(topN)
                     .getResultList();
        } finally {
            em.close();
        }
    }
}
