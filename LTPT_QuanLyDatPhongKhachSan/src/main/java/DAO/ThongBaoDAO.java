package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Giao diện DAO phân tán cho hệ thống Thông Báo.
 */
public interface ThongBaoDAO extends Remote {
    boolean logAction(String maNV, String noiDung, String mucDo) throws RemoteException;
    List<String[]> getDanhSachThongBao() throws RemoteException;
}
