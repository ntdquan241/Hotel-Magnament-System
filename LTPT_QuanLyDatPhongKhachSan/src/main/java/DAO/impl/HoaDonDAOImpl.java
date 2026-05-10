package DAO.impl;

import DAO.HoaDonDAO;
import Entity.HoaDon;
import enums.TrangThaiHoaDon;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Triển khai DAO phân tán cho quản lý Hóa Đơn.
 */
public class HoaDonDAOImpl extends UnicastRemoteObject implements HoaDonDAO {
    
    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(HoaDonDAOImpl.class.getName());
    private final ChiTietHoaDonDAOImpl cthdDAO;

    public HoaDonDAOImpl() throws RemoteException {
        super();
        this.cthdDAO = new ChiTietHoaDonDAOImpl();
    }

    @Override
    public String generateNextMaHD() throws RemoteException {
        LocalDateTime now = LocalDateTime.now();
        return "HD" + now.format(DateTimeFormatter.ofPattern("ddMMyyHHmmss"));
    }

    @Override
    public boolean addHoaDon(HoaDon hd) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(hd);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i th\u00eam h\u00f3a \u0111\u01a1n", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public HoaDon getHoaDonById(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.find(HoaDon.class, maHD);
        } finally {
            em.close();
        }
    }

    @Override
    public String getMaHoaDonHienTaiByPhong(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        String sql = "SELECT hd.MaHD FROM HoaDon hd JOIN ChiTietHoaDon cthd ON hd.MaHD = cthd.MaHD " +
                     "WHERE cthd.MaPhong = ?1 AND hd.TrangThai = 'CHUA_THANH_TOAN' ORDER BY hd.NgayLap DESC";
        try {
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, maPhong);
            List<?> results = query.getResultList();
            if (!results.isEmpty()) return (String) results.get(0);
        } catch (Exception e) {
            LOGGER.log(java.util.logging.Level.WARNING, "L\u1ed7i l\u1ea5y m\u00e3 h\u00f3a \u0111\u01a1n hi\u1ec7n t\u1ea1i c\u1ee7a ph\u00f2ng: " + maPhong, e);
        } finally {
            em.close();
        }
        return null;
    }

    @Override
    public boolean updateTrangThaiHoaDon(String maHD, TrangThaiHoaDon trangThai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HoaDon hd = em.find(HoaDon.class, maHD);
            if (hd != null) {
                hd.setTrangThai(trangThai);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt tr\u1ea1ng th\u00e1i h\u00f3a \u0111\u01a1n: " + maHD, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateTienHoaDon(String maHD, String maKM, BigDecimal tongTien, BigDecimal tienPhong, BigDecimal tienDichVu, BigDecimal tienGiam, BigDecimal thueVAT) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HoaDon hd = em.find(HoaDon.class, maHD);
            if (hd != null) {
                hd.setMaKM(maKM);
                hd.setTongTien(tongTien);
                hd.setTienPhong(tienPhong);
                hd.setTienDichVu(tienDichVu);
                hd.setTienGiam(tienGiam);
                hd.setThueVAT(thueVAT);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt ti\u1ec1n h\u00f3a \u0111\u01a1n: " + maHD, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateKhuyenMai(String maHD, String maKM) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HoaDon hd = em.find(HoaDon.class, maHD);
            if (hd != null) {
                hd.setMaKM(maKM);
                tx.commit();
                return recalculateHoaDonTotals(maHD);
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt khuy\u1ebfn m\u00e3i cho h\u00f3a \u0111\u01a1n: " + maHD, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<HoaDon> getListHoaDonByMaKH(String maKH) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT h FROM HoaDon h WHERE h.maKH = :maKH ORDER BY h.ngayLap DESC";
            return em.createQuery(jpql, HoaDon.class).setParameter("maKH", maKH).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> timKiemHoaDon(String keyword, String status, LocalDate fromDate, LocalDate toDate) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            StringBuilder sql = new StringBuilder("SELECT hd.MaHD, kh.HoTen, hd.MaPhieuDat, hd.TongTien, hd.TrangThai " +
                                                 "FROM HoaDon hd LEFT JOIN KhachHang kh ON hd.MaKH = kh.MaKH WHERE 1=1 ");
            int index = 1;
            if (keyword != null && !keyword.trim().isEmpty()) sql.append("AND (hd.MaHD LIKE ?").append(index++).append(" OR kh.HoTen LIKE ?").append(index++).append(") ");
            if (status != null && !status.equals("T\u1ea5t c\u1ea3")) sql.append("AND hd.TrangThai = ?").append(index++).append(" ");
            if (fromDate != null) sql.append("AND hd.NgayLap >= ?").append(index++).append(" ");
            if (toDate != null) sql.append("AND hd.NgayLap <= ?").append(index++).append(" ");
            sql.append("ORDER BY hd.NgayLap DESC");

            Query query = em.createNativeQuery(sql.toString());
            int paramIndex = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                query.setParameter(paramIndex++, "%" + keyword + "%");
                query.setParameter(paramIndex++, "%" + keyword + "%");
            }
            if (status != null && !status.equals("T\u1ea5t c\u1ea3")) {
                query.setParameter(paramIndex++, status);
            }
            if (fromDate != null) {
                query.setParameter(paramIndex++, fromDate.atStartOfDay());
            }
            if (toDate != null) {
                query.setParameter(paramIndex++, toDate.atTime(LocalTime.MAX));
            }

            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean recalculateHoaDonTotals(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HoaDon hd = em.find(HoaDon.class, maHD);
            if (hd == null) return false;

            // 1. Tính tiền phòng từ ChiTietHoaDon
            List<Entity.ChiTietHoaDon> roomDetails = em.createQuery("SELECT d FROM ChiTietHoaDon d WHERE d.maHD = :maHD", Entity.ChiTietHoaDon.class)
                                                       .setParameter("maHD", maHD).getResultList();
            BigDecimal totalRoom = BigDecimal.ZERO;
            for (Entity.ChiTietHoaDon d : roomDetails) {
                if (d.getThanhTien() != null && d.getThanhTien().compareTo(BigDecimal.ZERO) > 0) {
                    totalRoom = totalRoom.add(d.getThanhTien());
                } else {
                    // Nếu chưa trả phòng, tính tiền tạm tính đến thời điểm hiện tại
                    LocalDateTime checkIn = d.getNgayNhanPhong();
                    LocalDateTime now = LocalDateTime.now();
                    if (checkIn != null) {
                        BigDecimal roomPrice = Util.FinancialCalculator.calculateRoomTotal(d.getDonGiaPhong(), checkIn, now, 0.5, 12);
                        totalRoom = totalRoom.add(roomPrice);
                    }
                }
            }
            hd.setTienPhong(totalRoom);

            // 2. Tính tiền dịch vụ từ ChiTietDichVu
            List<Entity.ChiTietDichVu> serviceDetails = em.createQuery("SELECT d FROM ChiTietDichVu d WHERE d.maHD = :maHD", Entity.ChiTietDichVu.class)
                                                          .setParameter("maHD", maHD).getResultList();
            BigDecimal totalSvc = BigDecimal.ZERO;
            for (Entity.ChiTietDichVu d : serviceDetails) {
                BigDecimal itemTotal = d.getDonGia().multiply(new BigDecimal(d.getSoLuong()));
                totalSvc = totalSvc.add(itemTotal);
            }
            hd.setTienDichVu(totalSvc);

            // 3. Tính tiền giảm từ KhuyenMai
            BigDecimal tienGiam = BigDecimal.ZERO;
            if (hd.getMaKM() != null && !hd.getMaKM().isEmpty()) {
                Entity.KhuyenMai km = em.find(Entity.KhuyenMai.class, hd.getMaKM());
                if (km != null) {
                    String ckStr = km.getChietKhau().trim();
                    BigDecimal baseForDiscount = totalRoom.add(totalSvc); // Mặc định áp dụng trên tổng
                    
                    if (ckStr.contains("%")) {
                        double ratio = Double.parseDouble(ckStr.replace("%", "").trim()) / 100.0;
                        tienGiam = baseForDiscount.multiply(BigDecimal.valueOf(ratio));
                    } else {
                        tienGiam = new BigDecimal(ckStr);
                    }
                }
            }
            hd.setTienGiam(tienGiam);

            // 4. Tính Thuế và Tổng cộng (VAT 10%)
            BigDecimal vat = Util.FinancialCalculator.calculateVAT(totalRoom.add(totalSvc), 0.1);
            hd.setThueVAT(vat);
            hd.setTongTien(totalRoom.add(totalSvc).add(vat).subtract(tienGiam));

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i t\u00ednh l\u1ea1i h\u00f3a \u0111\u01a1n: " + maHD, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public List<HoaDon> getHoaDonByDate(LocalDate date) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT h FROM HoaDon h WHERE CAST(h.ngayLap as date) = :date";
            return em.createQuery(jpql, HoaDon.class).setParameter("date", date).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean thanhToanHoaDon(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HoaDon hd = em.find(HoaDon.class, maHD);
            if (hd == null) return false;
            
            // 1. Chốt tiền phòng và giải phóng phòng
            List<Entity.ChiTietHoaDon> details = em.createQuery("SELECT d FROM ChiTietHoaDon d WHERE d.maHD = :maHD", Entity.ChiTietHoaDon.class)
                                                  .setParameter("maHD", maHD).getResultList();
            
            LocalDateTime actualCheckOut = LocalDateTime.now();
            for (Entity.ChiTietHoaDon detail : details) {
                // Chỉ xử lý các phòng chưa trả (ngayTraPhong là null)
                if (detail.getNgayTraPhong() == null) {
                    LocalDateTime checkIn = detail.getNgayNhanPhong();
                    if (checkIn == null) checkIn = hd.getNgayLap();
                    
                    BigDecimal roomPrice = Util.FinancialCalculator.calculateRoomTotal(detail.getDonGiaPhong(), checkIn, actualCheckOut, 0.5, 12);
                    detail.setNgayTraPhong(actualCheckOut);
                    detail.setThanhTien(roomPrice);
                    em.merge(detail);
                    
                    Entity.Phong p = em.find(Entity.Phong.class, detail.getMaPhong());
                    if (p != null) {
                        p.setMaTrangThai("TRONG"); // Thanh toán xong thì chuyển hẳn sang TRỐNG (đã dọn dẹp)
                        em.merge(p);
                    }
                } else {
                    // Với các phòng đã trả trước (DANG_DON_DEP), chuyển sang TRONG
                    Entity.Phong p = em.find(Entity.Phong.class, detail.getMaPhong());
                    if (p != null && "DANG_DON_DEP".equals(p.getMaTrangThai())) {
                        p.setMaTrangThai("TRONG");
                        em.merge(p);
                    }
                }
            }
            tx.commit();
            
            // 2. Gọi hàm tính lại tổng thể để cập nhật HoaDon
            recalculateHoaDonTotals(maHD);
            
            // 3. Cập nhật trạng thái và tích điểm (mở transaction mới)
            tx.begin();
            hd = em.find(HoaDon.class, maHD);
            if (hd.getMaKH() != null && !hd.getMaKH().isEmpty()) {
                Entity.KhachHang kh = em.find(Entity.KhachHang.class, hd.getMaKH());
                if (kh != null && hd.getTongTien() != null) {
                    int points = hd.getTongTien().divide(new java.math.BigDecimal(100000), java.math.RoundingMode.DOWN).intValue();
                    if (points > 0) {
                        kh.setDiemTichLuy(kh.getDiemTichLuy() + points);
                        em.merge(kh);
                    }
                }
            }
            hd.setTrangThai(TrangThaiHoaDon.DA_THANH_TOAN);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i thanh to\u00e1n h\u00f3a \u0111\u01a1n: " + maHD, e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public double getDoanhThuNgay(LocalDate date) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String sql = "SELECT SUM(TongTien) FROM HoaDon WHERE DATE(NgayLap) = :date AND TrangThai = 'DA_THANH_TOAN'";
            Query query = em.createNativeQuery(sql);
            query.setParameter("date", date);
            Object result = query.getSingleResult();
            return result != null ? ((Number) result).doubleValue() : 0.0;
        } finally {
            em.close();
        }
    }

    @Override
    public Map<String, Double> getDoanhThu6ThangGanNhat() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            Map<String, Double> results = new LinkedHashMap<>();
            LocalDate now = LocalDate.now();
            for (int i = 5; i >= 0; i--) {
                LocalDate target = now.minusMonths(i);
                int month = target.getMonthValue();
                int year = target.getYear();
                String sql = "SELECT SUM(TongTien) FROM HoaDon WHERE MONTH(NgayLap) = :m AND YEAR(NgayLap) = :y AND TrangThai = 'DA_THANH_TOAN'";
                Query query = em.createNativeQuery(sql).setParameter("m", month).setParameter("y", year);
                Object res = query.getSingleResult();
                results.put(month + "/" + year, res != null ? ((Number) res).doubleValue() : 0.0);
            }
            return results;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> getAllHoaDonCustom() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        String sql = "SELECT hd.MaHD, hd.NgayLap, nv.HoTen as TenNV, kh.HoTen as TenKH, hd.TongTien, hd.TrangThai " +
                     "FROM HoaDon hd " +
                     "LEFT JOIN NhanVien nv ON hd.MaNV = nv.MaNV " +
                     "LEFT JOIN KhachHang kh ON hd.MaKH = kh.MaKH " +
                     "ORDER BY hd.NgayLap DESC";
        try {
            return em.createNativeQuery(sql).getResultList();
        } catch (Exception e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "L\u1ed7i l\u1ea5y danh s\u00e1ch h\u00f3a \u0111\u01a1n custom", e);
            return List.of();
        } finally {
            em.close();
        }
    }

    @Override
    public boolean checkOutRoom(String maHD, String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // 1. Tìm ChiTietHoaDon tương ứng chưa có ngày trả
            String jpql = "SELECT c FROM ChiTietHoaDon c WHERE c.maHD = :maHD AND c.maPhong = :mp AND c.ngayTraPhong IS NULL";
            List<Entity.ChiTietHoaDon> results = em.createQuery(jpql, Entity.ChiTietHoaDon.class)
                                                   .setParameter("maHD", maHD)
                                                   .setParameter("mp", maPhong)
                                                   .getResultList();
            
            if (results.isEmpty()) {
                tx.rollback();
                return false;
            }

            LocalDateTime now = LocalDateTime.now();
            for (Entity.ChiTietHoaDon cthd : results) {
                cthd.setNgayTraPhong(now);
                // Tính tiền phòng thực tế
                BigDecimal total = Util.FinancialCalculator.calculateRoomTotal(cthd.getDonGiaPhong(), cthd.getNgayNhanPhong(), now, 0.5, 12);
                cthd.setThanhTien(total);
                em.merge(cthd);
            }

            // 2. Cập nhật trạng thái phòng sang Đang dọn dẹp
            em.createNativeQuery("UPDATE Phong SET MaTrangThai = 'DANG_DON_DEP' WHERE MaPhong = ?1")
              .setParameter(1, maPhong)
              .executeUpdate();

            tx.commit();
            
            // 3. Tính toán lại tổng tiền hóa đơn
            recalculateHoaDonTotals(maHD);
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(java.util.logging.Level.SEVERE, "Lỗi checkOutRoom: " + maHD + ", " + maPhong, e);
            return false;
        } finally {
            em.close();
        }
    }
}
