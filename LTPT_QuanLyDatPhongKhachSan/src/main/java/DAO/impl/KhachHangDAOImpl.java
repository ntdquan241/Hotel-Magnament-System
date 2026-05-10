package DAO.impl;

import DAO.KhachHangDAO;
import Entity.KhachHang;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;

public class KhachHangDAOImpl extends UnicastRemoteObject implements KhachHangDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(KhachHangDAOImpl.class.getName());

    public KhachHangDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<KhachHang> getAllKhachHang() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.createQuery("FROM KhachHang", KhachHang.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public String generateSmartMaKH() throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String lastMaKH = em.createQuery("SELECT k.maKH FROM KhachHang k ORDER BY k.maKH DESC", String.class)
                                .setMaxResults(1)
                                .getSingleResult();
            int nextId = Integer.parseInt(lastMaKH.substring(2)) + 1;
            return String.format("KH%03d", nextId);
        } catch (Exception e) {
            return "KH001";
        } finally {
            em.close();
        }
    }

    @Override
    public boolean addKhachHang(KhachHang kh) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            if (kh.getMaKH() == null || kh.getMaKH().isEmpty()) {
                kh.setMaKH(generateSmartMaKH());
            }
            tx.begin();
            em.persist(kh);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "Loi khi addKhachHang", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateKhachHang(KhachHang kh) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(kh);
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
    public boolean deleteKhachHang(String maKH) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            KhachHang kh = em.find(KhachHang.class, maKH);
            if (kh != null) {
                em.remove(kh);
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
    public KhachHang getKhachHang(String maKH) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.find(KhachHang.class, maKH);
        } finally {
            em.close();
        }
    }

    @Override
    public KhachHang getBySoCMND(String soCMND) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            TypedQuery<KhachHang> query = em.createQuery("FROM KhachHang k WHERE k.soCCCD = :soCCCD", KhachHang.class);
            query.setParameter("soCCCD", soCMND);
            return query.getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<String> getDanhSachCMNDGoiY(String prefix) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.createQuery("SELECT k.soCCCD FROM KhachHang k WHERE k.soCCCD LIKE :prefix", String.class)
                     .setParameter("prefix", prefix + "%")
                     .setMaxResults(10)
                     .getResultList();
        } finally {
            em.close();
        }
    }
}
