package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.List;

/**
 * Giao diện DAO phân tán cho hệ thống Thống Kê.
 */
public interface ThongKeDAO extends Remote {
    Map<String, BigDecimal> getDoanhThuTheoThang(int nam) throws RemoteException;
    Map<String, BigDecimal> getDoanhThuTheoNam(int soNamGanNhat) throws RemoteException;
    Map<String, BigDecimal> getDoanhThuTheoNam() throws RemoteException;
    Map<String, Integer> getTopPhongDuocThue(int limit) throws RemoteException;
    Map<String, Integer> getTopDichVuSuDung(int limit) throws RemoteException;
    Map<String, BigDecimal> getDoanhThuTheoLoaiPhong(int thang, int nam) throws RemoteException;
    Map<String, Object> getTongQuanThongKe() throws RemoteException;
    List<Object[]> getTopLoaiPhong(int limit) throws RemoteException;
    Object[] getTongQuanThang(int thang, int nam) throws RemoteException;
    List<Integer> getAvailableYears() throws RemoteException;
}
