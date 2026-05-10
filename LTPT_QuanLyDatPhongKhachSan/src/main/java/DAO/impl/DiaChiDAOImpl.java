package DAO.impl;

import DAO.DiaChiDAO;
import Entity.DiaChi;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;

public class DiaChiDAOImpl extends UnicastRemoteObject implements DiaChiDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(DiaChiDAOImpl.class.getName());

    public DiaChiDAOImpl() throws RemoteException {
        super();
    }

    private String generateNewMaDiaChi(EntityManager em) {
        String prefix = "DC";
        String sql = "SELECT MAX(MaDiaChi) FROM DiaChi WHERE MaDiaChi LIKE 'DC%'";
        Query query = em.createNativeQuery(sql);
        Object result = query.getSingleResult();
        int nextNumber = 1;
        if (result != null) {
            try {
                nextNumber = Integer.parseInt(((String) result).substring(2)) + 1;
            } catch (Exception e) {}
        }
        return String.format("%s%03d", prefix, nextNumber);
    }

    @Override
    public String addDiaChi(DiaChi dc) throws RemoteException, SQLException {
        if (dc == null) return null;
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            String newMaDC = generateNewMaDiaChi(em);
            dc.setMaDiaChi(newMaDC);
            em.persist(dc);
            tx.commit();
            return newMaDC;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i th\u00eam \u0111\u1ecba ch\u1ec9", e);
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public DiaChi getDiaChiById(String maDiaChi) throws RemoteException, SQLException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.find(DiaChi.class, maDiaChi);
        } finally {
            em.close();
        }
    }

    @Override
    public String createAndGetId(String soNha, String duong, String quan, String tinh) throws RemoteException, SQLException {
        DiaChi dc = new DiaChi();
        dc.setSoNha(soNha);
        dc.setDuong(duong);
        dc.setQuanHuyen(quan);
        dc.setTinhThanh(tinh);
        return addDiaChi(dc);
    }

    @Override
    public DiaChi findExistingDiaChi(String soNha, String duong, String quan, String tinh) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT d FROM DiaChi d WHERE d.soNha = :sn AND d.duong = :du AND d.quanHuyen = :qu AND d.tinhThanh = :ti";
            java.util.List<DiaChi> list = em.createQuery(jpql, DiaChi.class)
                .setParameter("sn", soNha)
                .setParameter("du", duong)
                .setParameter("qu", quan)
                .setParameter("ti", tinh)
                .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }
}
