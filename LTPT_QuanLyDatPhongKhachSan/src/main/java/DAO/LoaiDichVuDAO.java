package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import Entity.LoaiDichVu;

public interface LoaiDichVuDAO extends Remote {
    List<LoaiDichVu> getAllLoaiDichVu() throws RemoteException;
    boolean addLoaiDichVu(LoaiDichVu ldv) throws RemoteException;
    boolean updateLoaiDichVu(LoaiDichVu ldv) throws RemoteException;
    boolean deleteLoaiDichVu(String maLoaiDV) throws RemoteException;
}
