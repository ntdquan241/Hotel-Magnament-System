package DAO.impl;

import DAO.TraCuuDAO;
import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Triển khai DAO phân tán cho chức năng Tra Cứu.
 */
public class TraCuuDAOImpl extends UnicastRemoteObject implements TraCuuDAO {
    

    public TraCuuDAOImpl() throws RemoteException {
        super();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> traCuuPhieuDatPhong(String tuKhoa, String trangThai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String baseSql = "SELECT p.MaPhieu, kh.HoTen AS TenKH, p.MaPhong, p.NgayDangKi, p.NgayNhan, p.TienCoc, p.TinhTrang " + 
                             "FROM PhieuDatPhong p JOIN KhachHang kh ON p.MaKhachHang = kh.MaKH WHERE 1=1";
            StringBuilder where = new StringBuilder();
            List<Object> params = new ArrayList<>();
            if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
                where.append(" AND (p.MaPhieu LIKE ?1 OR p.MaPhong LIKE ?2 OR kh.HoTen LIKE ?3 OR kh.SoDienThoai LIKE ?4)");
                String pattern = "%" + tuKhoa.trim() + "%";
                for (int i = 0; i < 4; i++) params.add(pattern);
            }
            if (trangThai != null && !trangThai.equals("T\u1ea5t c\u1ea3")) {
                where.append(" AND p.TinhTrang = ?" + (params.size() + 1));
                if (trangThai.equals("Ch\u1edd nh\u1eadn ph\u00f2ng")) params.add("CHO_NHAN");
                else if (trangThai.equals("\u0110\u00e3 nh\u1eadn ph\u00f2ng")) params.add("DA_NHAN");
                else if (trangThai.equals("\u0110\u00e3 tr\u1ea3 ph\u00f2ng")) params.add("DA_TRA");
                else if (trangThai.equals("\u0110\u00e3 h\u1ee7y")) params.add("HUY");
                else params.add(trangThai);
            }
            Query query = em.createNativeQuery(baseSql + where.toString() + " ORDER BY p.NgayDangKi DESC");
            for (int i = 0; i < params.size(); i++) query.setParameter(i + 1, params.get(i));
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> traCuuHoaDon(String tuKhoa, String trangThai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String baseSql = "SELECT hd.MaHD, kh.HoTen AS TenKH, nv.HoTen AS TenNV, hd.NgayLap, hd.TongTien, hd.TrangThai " + 
                             "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH JOIN NhanVien nv ON hd.MaNV = nv.MaNV WHERE 1=1";
            StringBuilder where = new StringBuilder();
            List<Object> params = new ArrayList<>();
            if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
                where.append(" AND (hd.MaHD LIKE ?1 OR kh.HoTen LIKE ?2 OR nv.HoTen LIKE ?3)");
                String pattern = "%" + tuKhoa.trim() + "%";
                for (int i = 0; i < 3; i++) params.add(pattern);
            }
            if (trangThai != null && !trangThai.equals("T\u1ea5t c\u1ea3")) {
                where.append(" AND hd.TrangThai = ?" + (params.size() + 1));
                if (trangThai.equals("\u0110\u00e3 thanh to\u00e1n")) params.add("DA_THANH_TOAN");
                else if (trangThai.equals("Ch\u01b0a thanh to\u00e1n")) params.add("CHUA_THANH_TOAN");
                else params.add(trangThai);
            }
            Query query = em.createNativeQuery(baseSql + where.toString() + " ORDER BY hd.NgayLap DESC");
            for (int i = 0; i < params.size(); i++) query.setParameter(i + 1, params.get(i));
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> traCuuPhong(String tuKhoa, String trangThai) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String baseSql = "SELECT p.MaPhong, lp.TenLoai, ttp.TenTrangThai, lp.DonGia, lp.SucChua FROM Phong p " +
                             "JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                             "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai WHERE 1=1";
            StringBuilder where = new StringBuilder();
            List<Object> params = new ArrayList<>();
            if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
                where.append(" AND (p.MaPhong LIKE ?1 OR lp.TenLoai LIKE ?2)");
                String pattern = "%" + tuKhoa.trim() + "%";
                params.add(pattern); params.add(pattern);
            }
            if (trangThai != null && !trangThai.equals("T\u1ea5t c\u1ea3")) {
                where.append(" AND ttp.TenTrangThai = ?" + (params.size() + 1));
                params.add(trangThai);
            }
            Query query = em.createNativeQuery(baseSql + where.toString() + " ORDER BY p.MaPhong");
            for (int i = 0; i < params.size(); i++) query.setParameter(i + 1, params.get(i));
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Object[] loadChiTietPhieuDatPhong(String maPhieu) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String sql = "SELECT p.MaPhieu, p.MaKhachHang, kh.HoTen AS TenKH, kh.SoDienThoai AS SdtKH, kh.SoCMND AS CCCDKH, p.MaPhong, " +
                         "p.NgayDangKi, p.NgayNhan, p.NgayTraDuKien, p.TienCoc, p.TinhTrang, p.MaNhanVien, nv.HoTen AS TenNV " +
                         "FROM PhieuDatPhong p JOIN KhachHang kh ON p.MaKhachHang = kh.MaKH LEFT JOIN NhanVien nv ON p.MaNhanVien = nv.MaNV WHERE p.MaPhieu = ?1";
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, maPhieu);
            return (Object[]) query.getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public Object[] loadChiTietHoaDon(String maHD) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String sql = "SELECT hd.MaHD, hd.MaKH, kh.HoTen AS TenKH, kh.SoDienThoai AS SdtKH, " +
                         "hd.MaNV, nv.HoTen AS TenNV, hd.NgayLap, hd.TongTien, hd.TrangThai, " +
                         "hd.MaKhuyenMai, hd.MaPhieuDat, hd.TienPhong, hd.TienDichVu, hd.TienGiam, hd.ThueVAT " +
                         "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH JOIN NhanVien nv ON hd.MaNV = nv.MaNV WHERE hd.MaHD = ?1";
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, maHD);
            return (Object[]) query.getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public Object[] loadChiTietPhong(String maPhong) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String sql = "SELECT p.MaPhong, p.MaLoaiPhong, lp.TenLoai, lp.DonGia, lp.SucChua, p.MaTrangThai, ttp.TenTrangThai, lp.MoTa AS MoTaLoai " +
                         "FROM Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai WHERE p.MaPhong = ?1";
            Query query = em.createNativeQuery(sql);
            query.setParameter(1, maPhong);
            return (Object[]) query.getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Object[]> globalSearch(String keyword) throws RemoteException {
        EntityManager em = EntityManagerFactoryUtil.getInstance().getEntityManager();
        try {
            String pattern = "%" + (keyword != null ? keyword.trim() : "") + "%";
            
            String sql = 
                "SELECT 'Phong' AS Loai, p.MaPhong AS ID, lp.TenLoai AS Main, " +
                "CONCAT(FORMAT(lp.DonGia, 0), ' VN\u0110') AS Ngay, ttp.TenTrangThai AS Detail " +
                "FROM Phong p JOIN LoaiPhong lp ON p.MaLoaiPhong = lp.MaLoaiPhong " +
                "JOIN TrangThaiPhong ttp ON p.MaTrangThai = ttp.MaTrangThai " +
                "WHERE p.MaPhong LIKE ?1 OR lp.TenLoai LIKE ?1 " +
                "UNION ALL " +
                "SELECT 'Kh\u00e1ch H\u00e0ng' AS Loai, kh.MaKH AS ID, kh.HoTen AS Main, kh.SoCMND AS Ngay, kh.SoDienThoai AS Detail " +
                "FROM KhachHang kh " +
                "WHERE kh.HoTen LIKE ?1 OR kh.SoDienThoai LIKE ?1 OR kh.SoCMND LIKE ?1 " +
                "UNION ALL " +
                "SELECT 'H\u00f3a \u0110\u01a1n' AS Loai, hd.MaHD AS ID, kh.HoTen AS Main, " +
                "DATE_FORMAT(hd.NgayLap, '%H:%i %d/%m/%Y') AS Ngay, hd.TrangThai AS Detail " +
                "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH " +
                "WHERE hd.MaHD LIKE ?1 OR kh.HoTen LIKE ?1 " +
                "UNION ALL " +
                "SELECT 'Phi\u1ebfu \u0110\u1eb7t' AS Loai, pdp.MaPhieu AS ID, kh.HoTen AS Main, " +
                "DATE_FORMAT(pdp.NgayDangKi, '%d/%m/%Y') AS Ngay, pdp.TinhTrang AS Detail " +
                "FROM PhieuDatPhong pdp JOIN KhachHang kh ON pdp.MaKhachHang = kh.MaKH " +
                "WHERE pdp.MaPhieu LIKE ?1 OR kh.HoTen LIKE ?1";

            Query query = em.createNativeQuery(sql);
            query.setParameter(1, pattern);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
