package DAO.impl;

import DAO.PhieuDatPhongDAO;
import Entity.KhachHang;
import Entity.PhieuDatPhong;
import enums.TrangThaiPhieuDat;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhieuDatPhongDAOImpl extends UnicastRemoteObject implements PhieuDatPhongDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(PhieuDatPhongDAOImpl.class.getName());
    private final PhongDAOImpl phongDAO;
    private final ThongBaoDAOImpl thongBaoDAO;

    public PhieuDatPhongDAOImpl() throws RemoteException {
        super();
        this.phongDAO = new PhongDAOImpl();
        this.thongBaoDAO = new ThongBaoDAOImpl();
    }

    @Override
    public boolean addPhieuDatPhong(PhieuDatPhong pdp, String strKhachDiCung) throws RemoteException {
        pdp.setKhachDiCung(strKhachDiCung);
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(pdp);
            
            // Xác định trạng thái phòng dựa trên tình trạng phiếu đặt
            String roomStatus = "DA_DAT_TRUOC"; // Mặc định cho CHO_NHAN
            if (pdp.getTinhTrang() == TrangThaiPhieuDat.DA_NHAN) {
                roomStatus = "DANG_SU_DUNG";
            }
            
            // Cập nhật trạng thái phòng nguyên tử trong cùng transaction
            em.createNativeQuery("UPDATE Phong SET MaTrangThai = :st WHERE MaPhong = :mp")
              .setParameter("st", roomStatus)
              .setParameter("mp", pdp.getMaPhong())
              .executeUpdate();
              
            tx.commit();
            thongBaoDAO.logAction("AUTO", "Phong " + pdp.getMaPhong() + " vừa được cập nhật trạng thái (" + roomStatus + ")", "Bình thường");
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "Lỗi thêm phiếu đặt phòng", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<String> getDanhSachKhachDiCung(String maPhieu) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null && pdp.getKhachDiCung() != null && !pdp.getKhachDiCung().isEmpty()) {
                return List.of(pdp.getKhachDiCung().split(","));
            }
            return java.util.Collections.emptyList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<PhieuDatPhong> getDSPhieuDatTheoTrangThai(TrangThaiPhieuDat tt) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.createQuery("SELECT p FROM PhieuDatPhong p WHERE p.tinhTrang = :tt", PhieuDatPhong.class)
                     .setParameter("tt", tt).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateTinhTrang(String maPhieu, String tinhTrangMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null) {
                pdp.setTinhTrang(enums.TrangThaiPhieuDat.valueOf(tinhTrangMoi));
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "Lỗi cập nhật trạng thái phiếu: " + maPhieu, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public PhieuDatPhong getActivePhieuDatPhongByMaPhong(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT p FROM PhieuDatPhong p WHERE p.maPhong = :mp AND p.tinhTrang = :tt";
            List<PhieuDatPhong> list = em.createQuery(jpql, PhieuDatPhong.class)
                                         .setParameter("mp", maPhong)
                                         .setParameter("tt", enums.TrangThaiPhieuDat.DA_NHAN).getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateNgayTraDuKien(String maPhieu, LocalDate ngayTraMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null && pdp.getTinhTrang() == TrangThaiPhieuDat.DA_NHAN) {
                pdp.setNgayTraDuKien(ngayTraMoi);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "Lỗi cập nhật ngày trả dữ kiến: " + maPhieu, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateMaPhongForPhieu(String maPhieu, String maPhongMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null && pdp.getTinhTrang() == TrangThaiPhieuDat.DA_NHAN) {
                pdp.setMaPhong(maPhongMoi);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "Lỗi cập nhật mã phòng cho phiếu: " + maPhieu, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Object[]> getOverdueBookings() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT p, k, r FROM PhieuDatPhong p JOIN KhachHang k ON p.maKhachHang = k.maKH JOIN Phong r ON p.maPhong = r.maPhong WHERE p.tinhTrang = :tt AND p.ngayTraDuKien < :today";
            return em.createQuery(jpql, Object[].class).setParameter("tt", TrangThaiPhieuDat.DA_NHAN)
                     .setParameter("today", LocalDate.now()).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateTienCoc(String maPhieu, double tienCocMoi) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null) {
                pdp.setTienCoc(java.math.BigDecimal.valueOf(tienCocMoi));
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "Lỗi cập nhật tiền cọc cho phiếu: " + maPhieu, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public Map<String, String> getThongTinKhachByMaPhieu(String maPhieu) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            Map<String, String> result = new java.util.HashMap<>();
            PhieuDatPhong pdp = em.find(PhieuDatPhong.class, maPhieu);
            if (pdp != null) {
                KhachHang kh = em.find(KhachHang.class, pdp.getMaKhachHang());
                if (kh != null) {
                    result.put("HoTen", kh.getHoTen());
                    result.put("SoDienThoai", kh.getSoDienThoai());
                }
                result.put("KhachDiCung", pdp.getKhachDiCung() != null ? pdp.getKhachDiCung() : "");
            }
            return result;
        } finally {
            em.close();
        }
    }
    @Override
    public int countChoNhan() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(p) FROM PhieuDatPhong p WHERE p.tinhTrang = :tt", Long.class)
                           .setParameter("tt", enums.TrangThaiPhieuDat.CHO_NHAN)
                           .getSingleResult();
            return count.intValue();
        } catch (Exception e) {
            return 0;
        } finally {
            em.close();
        }
    }

    @Override
    public List<PhieuDatPhong> getHistoryByCustomer(String maKH) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.createQuery("SELECT p FROM PhieuDatPhong p WHERE p.maKhachHang = :maKH ORDER BY p.ngayDangKi DESC", PhieuDatPhong.class)
                     .setParameter("maKH", maKH)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<String> getActiveRoomsByCustomerOfRoom(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            PhieuDatPhong current = getActivePhieuDatPhongByMaPhong(maPhong);
            if (current == null) return java.util.Collections.singletonList(maPhong);
            
            String jpql = "SELECT p.maPhong FROM PhieuDatPhong p WHERE p.maKhachHang = :mkh AND p.tinhTrang = :tt";
            return em.createQuery(jpql, String.class)
                     .setParameter("mkh", current.getMaKhachHang())
                     .setParameter("tt", TrangThaiPhieuDat.DA_NHAN)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<PhieuDatPhong> getAllPhieuDatPhong() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.createQuery("SELECT p FROM PhieuDatPhong p", PhieuDatPhong.class).getResultList();
        } finally {
            em.close();
        }
    }
}
