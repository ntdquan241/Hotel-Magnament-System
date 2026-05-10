package test;

import Util.EntityManagerFactoryUtil;
import jakarta.persistence.EntityManager;

/**
 * DatabaseTest â€” Công cụ kiểm tra nhanh kết nối CSDL qua Hibernate/JPA.
 * Đ� được di chuyển vào package test.
 */
public class DatabaseTest {
    public static void main(String[] args) {
        try {
            System.out.println("Testing Database Connection...");
            EntityManager em = EntityManagerFactoryUtil.getEntityManagerFactory().createEntityManager();
            System.out.println("Success! Connection established.");
            em.close();
        } catch (Exception e) {
            System.err.println("Database Connection Failed!");
            e.printStackTrace();
        }
    }
}
