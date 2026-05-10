package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;
import Entity.DiaChi;

public interface DiaChiDAO extends Remote {
    public String addDiaChi(DiaChi dc) throws RemoteException, SQLException;
    public DiaChi getDiaChiById(String maDiaChi) throws RemoteException, SQLException;
    public String createAndGetId(String soNha, String duong, String quan, String tinh) throws RemoteException, SQLException;
    public DiaChi findExistingDiaChi(String soNha, String duong, String quan, String tinh) throws RemoteException;
}
