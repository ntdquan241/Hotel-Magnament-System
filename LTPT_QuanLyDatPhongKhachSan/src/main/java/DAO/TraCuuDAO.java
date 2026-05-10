package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.math.BigDecimal;
import Entity.*;

public interface TraCuuDAO extends Remote {
    public List<Object[]> traCuuPhieuDatPhong(String tuKhoa, String trangThai) throws RemoteException;
    public List<Object[]> traCuuHoaDon(String tuKhoa, String trangThai) throws RemoteException;
    public List<Object[]> traCuuPhong(String tuKhoa, String trangThai) throws RemoteException;
    public Object[] loadChiTietPhieuDatPhong(String maPhieu) throws RemoteException;
    public Object[] loadChiTietHoaDon(String maHD) throws RemoteException;
    public Object[] loadChiTietPhong(String maPhong) throws RemoteException;
    public List<Object[]> globalSearch(String keyword) throws RemoteException;
}
