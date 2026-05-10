package test;

import DAO.*;
import Util.ClientContext;
import ConnectDB.DatabaseConnection;
import java.sql.Connection;
import java.util.List;

/**
 * DatabaseSanityTest â€” Kiem tra toan dien su on dinh cua CSDL va DAO.
 * Kiem tra ca ket noi JDBC va dich vu RMI DAO.
 */
public class DatabaseSanityTest {

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("  KIEM TRA TINH ON DINH HE THONG (DAO TEST)");
        System.out.println("============================================");

        // 1. Kiem tra ket noi JDBC
        System.out.print("[1] Ket noi JDBC: ");
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("OK");
            } else {
                System.out.println("THAT BAI (Connection is null or closed)");
            }
        } catch (Exception e) {
            System.out.println("LOI! " + e.getMessage());
        }

        // 2. Kiem tra KhuyenMaiDAO
        System.out.print("[2] KhuyenMaiDAO (RMI): ");
        try {
            KhuyenMaiDAO dao = ClientContext.getKhuyenMaiDAO();
            List<Object[]> list = dao.getAllKhuyenMai();
            System.out.println("OK (Lay duoc " + list.size() + " ban ghi)");
        } catch (Exception e) {
            System.out.println("LOI! " + e.getMessage());
            System.err.println("-> Chi tiet: Hay chac chan RMI Server (ServerLauncher) dang chay.");
        }

        // 3. Kiem tra DichVuDAO
        System.out.print("[3] DichVuDAO (RMI): ");
        try {
            DichVuDAO dao = ClientContext.getDichVuDAO();
            List<Object[]> list = dao.getAllDichVu();
            System.out.println("OK (Lay duoc " + list.size() + " ban ghi)");
        } catch (Exception e) {
            System.out.println("LOI! " + e.getMessage());
        }

        // 4. Kiem tra NhanVienDAO
        System.out.print("[4] NhanVienDAO (RMI): ");
        try {
            NhanVienDAO dao = ClientContext.getNhanVienDAO();
            List<Object[]> list = dao.getAllNhanVienWithShift();
            System.out.println("OK (Lay duoc " + list.size() + " ban ghi)");
        } catch (Exception e) {
            System.out.println("LOI! " + e.getMessage());
        }

        System.out.println("============================================");
        System.out.println("  HOAN TAT KIEM TRA.");
        System.out.println("============================================");
    }
}
