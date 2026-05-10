package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import Entity.ChiTietDichVu;

public interface ChiTietDichVuDAO extends Remote {
    public boolean add(ChiTietDichVu ctdv) throws RemoteException;
    public List<ChiTietDichVu> getChiTietByMaHD(String maHD) throws RemoteException;
    public BigDecimal calculateTotal(String maHD) throws RemoteException;
    public ChiTietDichVu getByMaHDAndMaDV(String maHD, String maDV) throws RemoteException;
    public boolean updateSoLuong(String maHD, String maDV, int newSoLuong, LocalDateTime thoiGian) throws RemoteException;
    public boolean addOrStackService(String maHD, String maDV, int soLuongThem, BigDecimal donGia) throws RemoteException;
}
