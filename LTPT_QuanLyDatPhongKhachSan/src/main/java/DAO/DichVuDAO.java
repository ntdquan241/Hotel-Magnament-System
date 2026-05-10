package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import Entity.DichVu;

/**
 * Giao diện DAO phân tán cho hệ thống Dịch Vụ.
 */
public interface DichVuDAO extends Remote {
    List<DichVu> getAllActiveDichVu() throws RemoteException, SQLException;
    List<DichVu> getAllNonHiddenDichVu() throws RemoteException, SQLException;
    List<DichVu> getAllHiddenDichVu() throws RemoteException, SQLException;
    DichVu getDichVuById(String maDV) throws RemoteException, SQLException;
    List<DichVu> searchDichVu(String keyword) throws RemoteException, SQLException;
    boolean addDichVu(DichVu dichVu) throws RemoteException, SQLException;
    boolean updateDichVu(DichVu dichVu) throws RemoteException, SQLException;
    boolean updateTrangThaiDichVu(String maDV, String trangThaiMoi) throws RemoteException;
    boolean deleteDichVu(String maDV) throws RemoteException, SQLException;
    List<Object[]> getTopDichVuSuDungNhieuNhat(int limit) throws RemoteException;

    // Các phương thức mới theo yêu cầu User
    List<Object[]> getAllDichVu() throws RemoteException;
    List<Object[]> searchDichVu(String keyword, String maLoaiDV) throws RemoteException;
    boolean isMaDVExists(String maDV) throws RemoteException;
    boolean addDichVu(String maDV, String tenDV, BigDecimal donGia, String maLoaiDV, String trangThai, String moTa) throws RemoteException;
    boolean updateDichVu(String maDV, String tenDV, BigDecimal donGia, String maLoaiDV, String trangThai, String moTa) throws RemoteException;
    List<String[]> getAllLoaiDichVu() throws RemoteException;
    int countActive() throws RemoteException;
}
