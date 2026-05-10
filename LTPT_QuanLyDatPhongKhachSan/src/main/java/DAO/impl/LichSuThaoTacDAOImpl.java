package DAO.impl;

import DAO.LichSuThaoTacDAO;
import Entity.LichSuThaoTac;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class LichSuThaoTacDAOImpl extends UnicastRemoteObject implements LichSuThaoTacDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(LichSuThaoTacDAOImpl.class.getName());

    public LichSuThaoTacDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public boolean log(LichSuThaoTac log) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(log);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i ghi log l\u1ecbch s\u1eed thao t\u00e1c", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean logQuick(String maNV, String hanhDong, String moTa) throws RemoteException {
        return log(new LichSuThaoTac(maNV, hanhDong, moTa));
    }

    @Override
    public List<LichSuThaoTac> getRecentLogs(int limit) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT l FROM LichSuThaoTac l ORDER BY l.thoiGian DESC";
            return em.createQuery(jpql, LichSuThaoTac.class).setMaxResults(limit).getResultList();
        } finally {
            em.close();
        }
    }
}
