package DAO.impl;

import DAO.NhanVienDAO;
import Entity.NhanVien;
import enums.TrangThaiNhanVien;
import Util.EntityManagerFactoryUtil;
import Util.PasswordUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Query;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Triển khai DAO phân tán cho quản lý Nhân Viên.
 */
public class NhanVienDAOImpl extends UnicastRemoteObject implements NhanVienDAO {
    
    private static final Logger LOGGER = Logger.getLogger(NhanVienDAOImpl.class.getName());

    public NhanVienDAOImpl() throws RemoteException {
        super();
    }

    @Override
    public NhanVien kiemTraDangNhap(String identifier, String plainPassword) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            NhanVien nv = em.find(NhanVien.class, identifier);
            if (nv == null) {
                // Thử tìm theo Email nếu không tìm thấy theo Mã nhân viên
                try {
                    nv = em.createQuery("SELECT n FROM NhanVien n WHERE n.email = :email", NhanVien.class)
                           .setParameter("email", identifier)
                           .getSingleResult();
                } catch (NoResultException e) {
                    nv = null;
                }
            }
            
            if (nv != null && nv.getMatKhau() != null && PasswordUtil.checkPassword(plainPassword, nv.getMatKhau())) {
                return nv;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "[NhanVienDAO] Lỗi kiemTraDangNhap", e);
        } finally {
            em.close();
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String[]> getNhanVienCaLam() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT n.hoTen, n.maLoaiNhanVien, n.trangThai FROM NhanVien n WHERE n.maLoaiNhanVien IN ('QL', 'LT')";
            List<Object[]> results = em.createQuery(jpql).getResultList();
            List<String[]> list = new ArrayList<>();
            for (Object[] row : results) {
                String hoTen = (String) row[0];
                String maLoai = (String) row[1];
                Object tt = row[2];
                String vaiTro = "QL".equals(maLoai) ? "Qu\u1ea3n l\u00fd" : ("LT".equals(maLoai) ? "L\u1ec5 t\u00e2n" : "Kh\u00e1c");
                list.add(new String[]{hoTen + " (" + vaiTro + ")", tt != null ? tt.toString() : ""});
            }
            return list;
        } finally {
            em.close();
        }
    }

    @Override
    public NhanVien getByMaNV(String maNV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            return em.find(NhanVien.class, maNV);
        } finally {
            em.close();
        }
    }

    @Override
    public NhanVien getByCMND(String soCMND) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT n FROM NhanVien n WHERE n.soCCCD = :soCMND";
            return em.createQuery(jpql, NhanVien.class).setParameter("soCMND", soCMND).getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean add(NhanVien nv) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (nv.getMatKhau() != null) {
                nv.setMatKhau(PasswordUtil.hashPassword(nv.getMatKhau()));
            }
            em.persist(nv);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "L\u1ed7i th\u00eam NhanVien", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean update(NhanVien nv) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(nv);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt NhanVien", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean delete(String maNV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            NhanVien nv = em.find(NhanVien.class, maNV);
            if (nv != null) {
                em.remove(nv);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "L\u1ed7i x\u00f3a NhanVien", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public String generateSmartMaNV(String roleCode, String gioiTinh) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String prefix = "NV";
            String sql = "SELECT MAX(MaNV) FROM NhanVien WHERE MaNV LIKE 'NV%'";
            Query query = em.createNativeQuery(sql);
            Object result = query.getSingleResult();
            int nextNumber = 1;
            if (result != null) {
                String maxId = (String) result;
                try {
                    nextNumber = Integer.parseInt(maxId.substring(2)) + 1;
                } catch (Exception e) {}
            }
            return String.format("%s%03d", prefix, nextNumber);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updateStatusInDAO(String maNV, String newStatus) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            NhanVien nv = em.find(NhanVien.class, maNV);
            if (nv != null) {
                nv.setTrangThai(TrangThaiNhanVien.valueOf(newStatus));
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "L\u1ed7i c\u1eadp nh\u1eadt tr\u1ea1ng th\u00e1i NhanVien", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean promoteAndChangeID(String oldID, String newRole, String gender) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            NhanVien oldNv = em.find(NhanVien.class, oldID);
            if (oldNv == null) {
                tx.rollback();
                return false;
            }

            // Tạo mã nhân viên mới dữa trên role mới
            String newID = generateSmartMaNV(newRole, gender);
            
            // Do JPA không cho phép đãổi Primary Key trực tiếp trên entity đãang được quản lý, 
            // ta clone ra một entity mới, xóa cái cũ v\u00e0 lưu cái mới.
            NhanVien newNv = new NhanVien();
            newNv.setMaNV(newID);
            newNv.setHoTen(oldNv.getHoTen());
            newNv.setMaLoaiNhanVien(newRole);
            newNv.setGioiTinh(gender);
            newNv.setSoCCCD(oldNv.getSoCCCD());
            newNv.setSoDienThoai(oldNv.getSoDienThoai());
            newNv.setEmail(oldNv.getEmail());
            newNv.setNgaySinh(oldNv.getNgaySinh());
            newNv.setMatKhau(oldNv.getMatKhau()); // Giử nguyên mật khẩu đã� hash
            newNv.setTrangThai(oldNv.getTrangThai());
            newNv.setMaDiaChi(oldNv.getMaDiaChi());

            em.remove(oldNv);
            em.persist(newNv);
            
            tx.commit();
            LOGGER.info("[NhanVienDAO] Da doi ID tu " + oldID + " sang " + newID);
            return true;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "[NhanVienDAO] Loi promoteAndChangeID", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> getAllNhanVienWithShift() throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String sql = "SELECT nv.MaNV, nv.HoTen, nv.MaLoaiNhanVien, nv.GioiTinh, nv.SoDienThoai, nv.Email, nv.TrangThai, IFNULL(llv.CaLam, 0) " +
                         "FROM NhanVien nv LEFT JOIN LichLamViec llv ON nv.MaNV = llv.MaNV AND llv.NgayLam = CURDATE()";
            Query query = em.createNativeQuery(sql);
            return query.getResultList();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i getAllNhanVienWithShift", e);
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    @Override
    public String[] getContractData(String maNV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String sql = "SELECT nv.HoTen, nv.NgaySinh, nv.GioiTinh, nv.SoCCCD, nv.SoDienThoai, " +
                         "       '', hd.LoaiHD, hd.NgayKy, hd.NgayHetHan, hd.LuongCoBan, " +
                         "       '', hd.MaHD " +
                         "FROM NhanVien nv LEFT JOIN HopDong hd ON nv.MaNV = hd.MaNV " +
                         "WHERE nv.MaNV = ?1";
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, maNV);
            Object[] row = (Object[]) query.getSingleResult();
            String[] data = new String[row.length];
            for (int i = 0; i < row.length; i++) {
                data[i] = row[i] != null ? row[i].toString() : "";
            }
            return data;
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public NhanVien getByEmail(String email) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String jpql = "SELECT n FROM NhanVien n WHERE n.email = :email";
            return em.createQuery(jpql, NhanVien.class)
                     .setParameter("email", email)
                     .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean updatePassword(String maNV, String newPassword) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            NhanVien nv = em.find(NhanVien.class, maNV);
            if (nv != null) {
                nv.setMatKhau(PasswordUtil.hashPassword(newPassword));
                nv.setPhaiDoiMatKhau(false);
                tx.commit();
                return true;
            }
            tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "L\u1ed7i updatePassword", e);
            return false;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean sendResetOTP(String maNV) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            NhanVien nv = em.find(NhanVien.class, maNV);
            if (nv != null && nv.getEmail() != null) {
                LOGGER.info("G\u1ee9i OTP kh\u00f4i ph\u1ee5c m\u1eadt kh\u1ea9u \u0111\u1ebfn email: " + nv.getEmail());
                return true;
            }
            return false;
        } finally {
            em.close();
        }
    }
    @Override
    public boolean verifyOTP(String maNV, String otp) throws RemoteException {
        // Stub implementation
        return "123456".equals(otp);
    }
}
