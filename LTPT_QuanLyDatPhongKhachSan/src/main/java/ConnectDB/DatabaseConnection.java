package ConnectDB;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Quản lý kết nối cơ sở dữ liệu MariaDB.
 * Cấu hình (host, port, user, password) được đãọc từ file
 * src/main/resources/db.properties.
 */
public class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    private static final String PROPERTIES_FILE = "/db.properties";

    // Các giá trị mặc đãịnh nếu file properties không tồn tại
    private static final String DEFAULT_HOST     = "localhost";
    private static final String DEFAULT_PORT     = "3306";
    private static final String DEFAULT_DB_NAME  = "qldpks";
    private static final String DEFAULT_USER     = "root";
    private static final String DEFAULT_PASSWORD = "sapassword";

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    // Khối static: đãọc cấu hình MỘT LẦN khi lớp được nạp vào bộ nhớ
    static {
        Properties props = loadProperties();

        String host   = props.getProperty("db.host",     DEFAULT_HOST);
        String port   = props.getProperty("db.port",     DEFAULT_PORT);
        String dbName = props.getProperty("db.name",     DEFAULT_DB_NAME);
        USER          = props.getProperty("db.user",     DEFAULT_USER);
        PASSWORD      = props.getProperty("db.password", DEFAULT_PASSWORD);

        URL = "jdbc:mariadb://" + host + ":" + port + "/" + dbName
                + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh"
                + "&user=" + USER + "&password=" + PASSWORD + "&useSsl=false";

        LOGGER.log(Level.INFO, "C\u1ea5u h\u00ecnh DB \u0111\u01b0\u1ee3c n\u1ea1p: jdbc:mariadb://{0}:{1}/{2} | User: {3}",
                new Object[]{host, port, dbName, USER});
    }

    /**
     * Đọc file db.properties từ classpath.
     */
    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            } else {
                LOGGER.log(Level.WARNING,
                        "Kh\u00f4ng t\u00ecm th\u1ea5y file ''{0}''. S\u1eed d\u1ee5ng c\u1ea5u h\u00ecnh m\u1eb7c \u0111\u1ecbnh (localhost:3306).",
                        PROPERTIES_FILE);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "L\u1ed7i khi \u0111\u1ecdc file c\u1ea5u h\u00ecnh database.", e);
        }
        return props;
    }

    /**
     * Tạo v\u00e0 trả về một Connection mới tới cơ sở dữ liệu.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Kh\u00f4ng t\u00ecm th\u1ea5y MariaDB JDBC Driver.", e);
            throw new SQLException("L\u1ed7i c\u1ea5u h\u00ecnh Driver: " + e.getMessage(), e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Đóng Connection an toàn.
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "L\u1ed7i khi \u0111\u00f3ng k\u1ebft n\u1ed1i database.", e);
            }
        }
    }
}
