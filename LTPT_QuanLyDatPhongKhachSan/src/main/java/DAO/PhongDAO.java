package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import Entity.Phong;

/**
 * Giao diện DAO phân tán cho hệ thống Phong.
 */
public interface PhongDAO extends Remote {
    List<Object[]> getDanhSachPhongFull() throws RemoteException;
    Object[] getPhongByIdSimple(String maPhong) throws RemoteException;
    boolean updatePhongTrangThai(String maPhong, String maTrangThaiMoi) throws RemoteException;
    boolean addPhong(Phong phong) throws RemoteException;
    List<Object[]> filterPhong(String tenTrangThai, String tenLoai, String khoangGia, String sucChuaStr) throws RemoteException;
    List<Object[]> getDanhSachPhongTheoTrangThai(String maTrangThai) throws RemoteException;
    boolean swapRoomData(String sourceRoomId, String targetRoomId) throws RemoteException;
    boolean checkInPhong(String maPhong) throws RemoteException;
    boolean checkOutPhong(String maPhong) throws RemoteException;
    boolean donDepXong(String maPhong) throws RemoteException;
    int donDepTatCaPhong() throws RemoteException;
    int anNhieuPhong(List<String> maPhongList) throws RemoteException;
    int khoiPhucNhieuPhong(List<String> maPhongList) throws RemoteException;
    List<String> getDanhSachTenLoaiPhong() throws RemoteException;
    String getMaLoaiPhongByTen(String tenLoai) throws RemoteException;
    BigDecimal getDonGiaApDung(String maPhong, LocalDate ngayCheckin) throws RemoteException;
    boolean updatePhong(String maPhong, String maLoaiPhong, BigDecimal giaTien, int sucChua, String moTa, int tang) throws RemoteException;
    boolean deletePhongPermanently(String maPhong) throws RemoteException;
    int xoaTatCaPhongAn() throws RemoteException;
    Map<String, Integer> getTinhTrangPhong() throws RemoteException;
    int countByStatus(String status) throws RemoteException;
    Map<String, Integer> getTanSuatDatPhong() throws RemoteException;
    boolean checkOutMultiple(List<String> maPhongList) throws RemoteException;
    List<Phong> getAllPhong() throws RemoteException;
    boolean deletePhong(String maPhong) throws RemoteException;
    Phong getPhongById(String maPhong) throws RemoteException;
}
