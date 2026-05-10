package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.math.BigDecimal;
import Entity.*;

public interface LoaiPhongDAO extends Remote {
    List<LoaiPhong> getAllLoaiPhong() throws RemoteException;
    boolean addLoaiPhong(LoaiPhong lp) throws RemoteException;
    boolean updateLoaiPhong(LoaiPhong lp) throws RemoteException;
    boolean deleteLoaiPhong(String maLoaiPhong) throws RemoteException;
}
