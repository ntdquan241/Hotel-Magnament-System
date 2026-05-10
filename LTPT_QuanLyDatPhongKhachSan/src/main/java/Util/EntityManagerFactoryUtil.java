package Util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class EntityManagerFactoryUtil {

    private static final String PERSISTENCE_UNIT = "HotelManagementPU";
    private final EntityManagerFactory emf;

    // Hàm tạo (constructor) đãặt private để chặn việc dùng từ khóa 'new' tạo instance lộn xộn
    private EntityManagerFactoryUtil() {
        EntityManagerFactory factory = null;
        try {
            // Khởi tạo pool kết nối CSDL dữa vào file cấu hình persistence.xml
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.emf = factory;
    }

    // Lớp tĩnh bên trong giữ vai trò lưu trử instance duy nhất (Mẫu thiết kế Singleton chuẩn thread-safe)
    private static final class Holder {
        static final EntityManagerFactoryUtil INSTANCE = new EntityManagerFactoryUtil();
    }

    // Cổng giao tiếp để lấy Singleton instance
    public static EntityManagerFactoryUtil getInstance() {
        return Holder.INSTANCE;
    }

    // Lấy Factory tổng quản lý các kết nối
    public static EntityManagerFactory getEntityManagerFactory() {
        return Holder.INSTANCE.emf;
    }

    // Gọi hàm này để cấp phát một phiên làm việc (EntityManager) mới khi DAO cần truy vấn DB
    public EntityManager getEntityManager() {
        if (emf == null || !emf.isOpen()) {
            throw new IllegalStateException("EntityManagerFactory error");
        }
        return emf.createEntityManager();
    }

    // Hàm đãóng toàn bộ kết nối, gọi khi tắt chương trình (tại Main) để giải phóng RAM
    public void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
