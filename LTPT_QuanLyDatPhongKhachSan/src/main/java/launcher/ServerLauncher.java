package launcher;

import DAO.*;
import DAO.impl.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * ServerLauncher â€” Diem khoi chay RMI Server cua he thong.
 * Chua logic khoi tao Registry va dang ky tat ca cac dich vu DAO.
 */
public class ServerLauncher {
    public static void main(String[] args) {
        try {
            int port = 1099;
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(port);
                System.out.println("Dang khoi tao RMI Registry moi tai cong " + port + "...");
            } catch (Exception e) {
                System.out.println("RMI Registry dang chay. Dang ket noi den Registry hien co tai cong " + port + "...");
                registry = LocateRegistry.getRegistry(port);
            }
            
            System.out.println("Dang dang ky cac dich vu DAO...");
            registry.rebind("PhongDAO",           new PhongDAOImpl());
            registry.rebind("KhachHangDAO",       new KhachHangDAOImpl());
            registry.rebind("NhanVienDAO",        new NhanVienDAOImpl());
            registry.rebind("DichVuDAO",          new DichVuDAOImpl());
            registry.rebind("HoaDonDAO",          new HoaDonDAOImpl());
            registry.rebind("PhieuDatPhongDAO",    new PhieuDatPhongDAOImpl());
            registry.rebind("KhuyenMaiDAO",       new KhuyenMaiDAOImpl());
            registry.rebind("LichSuThaoTacDAO",   new LichSuThaoTacDAOImpl());
            registry.rebind("DiaChiDAO",          new DiaChiDAOImpl());
            
            // Dang ky cac dich vu bo tro va thong ke
            registry.rebind("ThongKeDAO",         new ThongKeDAOImpl());
            registry.rebind("TraCuuDAO",          new TraCuuDAOImpl());
            registry.rebind("LichLamViecDAO",     new LichLamViecDAOImpl());
            registry.rebind("TrangThaiPhongDAO",  new TrangThaiPhongDAOImpl());
            registry.rebind("ChiTietDichVuDAO",   new ChiTietDichVuDAOImpl());
            registry.rebind("ChiTietHoaDonDAO",   new ChiTietHoaDonDAOImpl());
            registry.rebind("LoaiPhongDAO",       new LoaiPhongDAOImpl());
            registry.rebind("LoaiDichVuDAO",      new LoaiDichVuDAOImpl());
            registry.rebind("ThongBaoDAO",        new ThongBaoDAOImpl());
            
            System.out.println("============================================");
            System.out.println("  SERVER DA SAN SANG (RMI READY)");
            System.out.println("  Cong: 1099");
            System.out.println("  Nhan Ctrl+C de dung server.");
            System.out.println("============================================");
            
            // Giữ server chạy vô hạn
            synchronized (ServerLauncher.class) {
                while (true) {
                    ServerLauncher.class.wait();
                }
            }
            
        } catch (Exception e) {
            System.err.println("LOI KHOI DONG RMI SERVER!");
            e.printStackTrace();
        }
    }
}
