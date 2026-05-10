package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.time.LocalDate;

public interface LichLamViecDAO extends Remote {
    public List<Object[]> getLichLamViecTuan(LocalDate startOfWeek) throws RemoteException;
    public boolean saveLichLamViec(List<Object[]> data, LocalDate startOfWeek) throws RemoteException;
}
