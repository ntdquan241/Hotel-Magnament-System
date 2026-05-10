
import java.sql.Connection;
import java.sql.DriverManager;

public class TestDB {
    public static void main(String[] args) {
        String[] passwords = {"12345678", "sapassword", ""};
        for (String pwd : passwords) {
            try {
                String url = "jdbc:mariadb://127.0.0.1:3306/QLDPKS?useSsl=false";
                Connection conn = DriverManager.getConnection(url, "root", pwd);
                System.out.println("Success with password: '" + pwd + "'");
                conn.close();
                return;
            } catch (Exception e) {
                System.out.println("Failed with password: '" + pwd + "' - " + e.getMessage());
            }
        }
    }
}
