package DAO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.*;
import java.math.BigDecimal;
import Entity.*;

public interface LichSuThaoTacDAO extends Remote {
    public boolean log(LichSuThaoTac log) throws RemoteException;
    public boolean logQuick(String maNV, String hanhDong, String moTa) throws RemoteException;
    public List<LichSuThaoTac> getRecentLogs(int limit) throws RemoteException;
}
