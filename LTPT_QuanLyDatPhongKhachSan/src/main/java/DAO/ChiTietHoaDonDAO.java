package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import Entity.ChiTietHoaDon;

public interface ChiTietHoaDonDAO extends Remote {
    public boolean addChiTiet(ChiTietHoaDon cthd) throws RemoteException;
    public String findActiveMaHDByMaPhong(String maPhong) throws RemoteException;
    public List<ChiTietHoaDon> getChiTietByMaHD(String maHD) throws RemoteException;
    public boolean updateChiTietOnCheckout(String maHD, String maPhong, BigDecimal thanhTienMoi, LocalDateTime ngayTraMoi) throws RemoteException;
    public ChiTietHoaDon getChiTietByMaHDAndMaPhong(String maHD, String maPhong) throws RemoteException;
    public boolean updateMaPhong(String maHD, String maPhongCu, String maPhongMoi, BigDecimal donGiaMoi) throws RemoteException;
    public List<ChiTietHoaDon> getChiTietHoaDonGanDay(int topN) throws RemoteException;
}
