package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import enums.TrangThaiHoaDon;
import Entity.HoaDon;

/**
 * Giao diện DAO phân tán cho hệ thống Hóa Đơn.
 */
public interface HoaDonDAO extends Remote {
    String generateNextMaHD() throws RemoteException;
    boolean addHoaDon(HoaDon hd) throws RemoteException;
    HoaDon getHoaDonById(String maHD) throws RemoteException;
    String getMaHoaDonHienTaiByPhong(String maPhong) throws RemoteException;
    boolean updateTrangThaiHoaDon(String maHD, TrangThaiHoaDon trangThai) throws RemoteException;
    boolean updateTienHoaDon(String maHD, String maKM, BigDecimal tongTien, BigDecimal tienPhong, BigDecimal tienDichVu, BigDecimal tienGiam, BigDecimal thueVAT) throws RemoteException;
    boolean updateKhuyenMai(String maHD, String maKM) throws RemoteException;
    boolean recalculateHoaDonTotals(String maHD) throws RemoteException;
    List<HoaDon> getListHoaDonByMaKH(String maKH) throws RemoteException;
    List<Object[]> timKiemHoaDon(String keyword, String status, LocalDate fromDate, LocalDate toDate) throws RemoteException;
    List<HoaDon> getHoaDonByDate(LocalDate date) throws RemoteException;
    boolean thanhToanHoaDon(String maHD) throws RemoteException;
    double getDoanhThuNgay(LocalDate date) throws RemoteException;
    Map<String, Double> getDoanhThu6ThangGanNhat() throws RemoteException;
    List<Object[]> getAllHoaDonCustom() throws RemoteException;
    boolean checkOutRoom(String maHD, String maPhong) throws RemoteException;
}
