package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import Entity.KhuyenMai;

/**
 * Giao diện DAO phân tán cho quản lý Khuyến Mãi.
 * Hỗ trợ cả thao tác với Entity (Hibernate) v\u00e0 mảng Object (JDBC).
 */
public interface KhuyenMaiDAO extends Remote {
    
    // â”€â”€ Các phương thức Hibernate â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    List<KhuyenMai> getAllKhuyenMaiEntity() throws RemoteException;
    List<KhuyenMai> getFilteredKhuyenMai(String tuKhoa, String loai, String trangThai) throws RemoteException;
    String generateSmartMaKM() throws RemoteException;
    boolean addKhuyenMaiEntity(KhuyenMai km) throws RemoteException;
    boolean updateKhuyenMaiEntity(KhuyenMai km) throws RemoteException;
    boolean anKhuyenMai(String maKhuyenMai) throws RemoteException;
    KhuyenMai getKhuyenMaiById(String maKM) throws RemoteException;
    KhuyenMai getKhuyenMaiTotNhat(java.math.BigDecimal tongTienHoaDon) throws RemoteException;

    // â”€â”€ Các phương thức JDBC (User provided) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    List<Object[]> getAllKhuyenMai() throws RemoteException;
    List<Object[]> searchKhuyenMai(String keyword, String trangThai) throws RemoteException;
    boolean isMaKMExists(String maKM) throws RemoteException;
    boolean addKhuyenMai(String maKM, String tenKM, String chietKhau,
                        String loaiKM, String ngayBatDau,
                        String ngayKetThuc, String trangThai, String moTa) throws RemoteException;
    boolean updateKhuyenMai(String maKM, String tenKM, String chietKhau,
                           String loaiKM, String ngayBatDau,
                           String ngayKetThuc, String trangThai, String moTa) throws RemoteException;
    boolean deleteKhuyenMai(String maKM) throws RemoteException;
}
