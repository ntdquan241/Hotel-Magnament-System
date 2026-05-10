package DAO.impl;

import DAO.LichLamViecDAO;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LichLamViecDAOImpl extends UnicastRemoteObject implements LichLamViecDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(LichLamViecDAOImpl.class.getName());

    public LichLamViecDAOImpl() throws RemoteException {
        super();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> getLichLamViecTuan(LocalDate startOfWeek) throws RemoteException {
        List<Object[]> rows = new ArrayList<>();
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String sqlNV = "SELECT MaNV, HoTen FROM NhanVien WHERE TrangThai = 'DANG_LAM_VIEC'";
            Query qNV = em.createNativeQuery(sqlNV);
            List<Object[]> emps = qNV.getResultList();

            for (Object[] emp : emps) {
                String maNV = (String) emp[0];
                Object[] row = new Object[9];
                row[0] = maNV; row[1] = emp[1];
                for (int i = 2; i < 9; i++) row[i] = "";

                String sqlLich = "SELECT NgayLam, CaLam FROM LichLamViec WHERE MaNV = ?1 AND NgayLam BETWEEN ?2 AND ?3";
                Query qLich = em.createNativeQuery(sqlLich);
                qLich.setParameter(1, maNV);
                qLich.setParameter(2, java.sql.Date.valueOf(startOfWeek));
                qLich.setParameter(3, java.sql.Date.valueOf(startOfWeek.plusDays(6)));
                
                List<Object[]> lichs = qLich.getResultList();
                for (Object[] l : lichs) {
                    LocalDate d = ((java.sql.Date) l[0]).toLocalDate();
                    int ca = (int) l[1];
                    int dayIdx = (int) java.time.temporal.ChronoUnit.DAYS.between(startOfWeek, d);
                    if (dayIdx >= 0 && dayIdx <= 6) row[dayIdx + 2] = "Ca " + ca;
                }
                rows.add(row);
            }
        } catch (Exception e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i getLichLamViecTuan", e);
        } finally {
            em.close();
        }
        return rows;
    }

    @Override
    public boolean saveLichLamViec(List<Object[]> data, LocalDate startOfWeek) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            for (Object[] row : data) {
                String maNV = (String) row[0];
                for (int c = 2; c < 9; c++) {
                    String val = (String) row[c];
                    LocalDate date = startOfWeek.plusDays(c - 2);
                    int ca = (val != null && val.startsWith("Ca ")) ? Integer.parseInt(val.substring(3)) : 0;

                    if (ca > 0) {
                        String sql = "INSERT INTO LichLamViec (MaNV, NgayLam, CaLam) VALUES (?1, ?2, ?3) ON DUPLICATE KEY UPDATE CaLam = ?4";
                        Query q = em.createNativeQuery(sql);
                        q.setParameter(1, maNV); q.setParameter(2, java.sql.Date.valueOf(date));
                        q.setParameter(3, ca); q.setParameter(4, ca);
                        q.executeUpdate();
                    } else {
                        String delSql = "DELETE FROM LichLamViec WHERE MaNV = ?1 AND NgayLam = ?2";
                        Query q = em.createNativeQuery(delSql);
                        q.setParameter(1, maNV); q.setParameter(2, java.sql.Date.valueOf(date));
                        q.executeUpdate();
                    }
                }
            }
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i updateLichLamViecTuan", e);
            return false;
        } finally {
            em.close();
        }
    }
}
