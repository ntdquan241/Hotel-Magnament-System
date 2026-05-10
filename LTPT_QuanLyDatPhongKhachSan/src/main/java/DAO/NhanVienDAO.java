package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import Entity.NhanVien;

public interface NhanVienDAO extends Remote {
    public NhanVien kiemTraDangNhap(String maNV, String plainPassword) throws RemoteException;
    public List<String[]> getNhanVienCaLam() throws RemoteException;
    public NhanVien getByMaNV(String maNV) throws RemoteException;
    public NhanVien getByCMND(String soCMND) throws RemoteException;
    public boolean add(NhanVien nv) throws RemoteException;
    public boolean update(NhanVien nv) throws RemoteException;
    public boolean delete(String maNV) throws RemoteException;
    public String generateSmartMaNV(String roleCode, String gioiTinh) throws RemoteException;
    public boolean updateStatusInDAO(String maNV, String newStatus) throws RemoteException;
    public boolean promoteAndChangeID(String oldID, String newRole, String gender) throws RemoteException;
    public List<Object[]> getAllNhanVienWithShift() throws RemoteException;
    public String[] getContractData(String maNV) throws RemoteException;
    public NhanVien getByEmail(String email) throws RemoteException;
    public boolean updatePassword(String maNV, String newPassword) throws RemoteException;
    public boolean sendResetOTP(String maNV) throws RemoteException;
    public boolean verifyOTP(String maNV, String otp) throws RemoteException;
}
