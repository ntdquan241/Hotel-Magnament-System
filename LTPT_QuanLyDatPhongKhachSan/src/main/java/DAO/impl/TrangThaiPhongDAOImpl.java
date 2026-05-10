package DAO.impl;

import DAO.TrangThaiPhongDAO;
import Entity.TrangThaiPhong;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;

public class TrangThaiPhongDAOImpl extends UnicastRemoteObject implements TrangThaiPhongDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(TrangThaiPhongDAOImpl.class.getName());

    public TrangThaiPhongDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public List<TrangThaiPhong> getAllTrangThaiPhong() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.createQuery("FROM TrangThaiPhong", TrangThaiPhong.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean resetAllPhongTrangThai() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createNativeQuery("UPDATE Phong SET MaTrangThai = 'TRONG' WHERE MaTrangThai != 'DA_AN'").executeUpdate();
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i reset tr\u1ea1ng th\u00e1i ph\u00f2ng", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public TrangThaiPhong getTrangThaiPhongById(String maTrangThai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.find(TrangThaiPhong.class, maTrangThai);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean addTrangThaiPhong(TrangThaiPhong ttp) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(ttp);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i th\u00eam tr\u1ea1ng th\u00e1i ph\u00f2ng", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateTrangThaiPhong(TrangThaiPhong ttp) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(ttp);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt tr\u1ea1ng th\u00e1i ph\u00f2ng", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean deleteTrangThaiPhong(String maTrangThai) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            TrangThaiPhong ttp = em.find(TrangThaiPhong.class, maTrangThai);
            if (ttp != null) {
                em.remove(ttp);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i x\u00f3a tr\u1ea1ng th\u00e1i ph\u00f2ng: " + maTrangThai, e);
            return false;
        } finally {
            em.close();
        }
    }
}
