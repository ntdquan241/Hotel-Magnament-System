package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import Entity.PhieuDatPhong;

/**
 * Giao diện DAO phân tán cho hệ thống Phiếu Đặt Phong.
 */
public interface PhieuDatPhongDAO extends Remote {
    boolean addPhieuDatPhong(PhieuDatPhong pdp, String strKhachDiCung) throws RemoteException;
    List<String> getDanhSachKhachDiCung(String maPhieu) throws RemoteException;
    PhieuDatPhong getActivePhieuDatPhongByMaPhong(String maPhong) throws RemoteException;
    boolean updateTinhTrang(String maPhieu, String tinhTrangMoi) throws RemoteException;
    boolean updateNgayTraDuKien(String maPhieu, LocalDate ngayTraMoi) throws RemoteException;
    boolean updateMaPhongForPhieu(String maPhieu, String maPhongMoi) throws RemoteException;
    List<Object[]> getOverdueBookings() throws RemoteException;
    List<PhieuDatPhong> getDSPhieuDatTheoTrangThai(enums.TrangThaiPhieuDat tt) throws RemoteException;
    boolean updateTienCoc(String maPhieu, double tienCocMoi) throws RemoteException;
    Map<String, String> getThongTinKhachByMaPhieu(String maPhieu) throws RemoteException;
    int countChoNhan() throws RemoteException;
    List<PhieuDatPhong> getHistoryByCustomer(String maKH) throws RemoteException;
    List<String> getActiveRoomsByCustomerOfRoom(String maPhong) throws RemoteException;
    List<PhieuDatPhong> getAllPhieuDatPhong() throws RemoteException;
}
