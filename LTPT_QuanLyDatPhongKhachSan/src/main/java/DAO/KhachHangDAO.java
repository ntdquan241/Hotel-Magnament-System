package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.sql.SQLException;
import Entity.KhachHang;

public interface KhachHangDAO extends Remote {
    public List<String> getDanhSachCMNDGoiY(String prefix) throws RemoteException, SQLException;
    public List<KhachHang> getAllKhachHang() throws RemoteException, SQLException;
    public String generateSmartMaKH() throws RemoteException, SQLException;
    public boolean addKhachHang(KhachHang kh) throws RemoteException, SQLException;
    public boolean updateKhachHang(KhachHang kh) throws RemoteException, SQLException;
    public boolean deleteKhachHang(String maKH) throws RemoteException, SQLException;
    public KhachHang getKhachHang(String maKH) throws RemoteException, SQLException;
    public KhachHang getBySoCMND(String soCMND) throws RemoteException, SQLException;
}
